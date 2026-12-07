package com.luxeperfume.web;

import com.luxeperfume.application.settings.StoreSettings;
import com.luxeperfume.application.settings.StoreSettingsService;
import com.luxeperfume.auth.entity.Role;
import com.luxeperfume.auth.entity.UserAccount;
import com.luxeperfume.auth.repository.RoleRepository;
import com.luxeperfume.auth.repository.UserAccountRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
@Validated
public class AdminOperationsController {
    private static final String CUSTOMER_ROWS = """
            SELECT u.id, u.email, u.first_name, u.last_name, u.phone,
                   (SELECT COUNT(*) FROM orders o WHERE o.customer_id=u.id) AS order_count,
                   (SELECT MAX(o.created_at) FROM orders o WHERE o.customer_id=u.id) AS last_order_at
            FROM users u
            JOIN user_roles ur ON ur.user_id=u.id
            JOIN roles r ON r.id=ur.role_id
            WHERE r.name='CUSTOMER'
            """;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final JdbcTemplate jdbc;
    private final UserAccountRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final StoreSettingsService settings;

    public AdminOperationsController(JdbcTemplate jdbc, UserAccountRepository users, RoleRepository roles,
                                     PasswordEncoder passwordEncoder, StoreSettingsService settings) {
        this.jdbc = jdbc;
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.settings = settings;
    }

    @GetMapping("/admin/customers")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<CustomerPage> customers(@RequestParam(defaultValue = "1") @Min(1) int page,
                                              @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
                                              @RequestParam(defaultValue = "") @Size(max = 160) String search) {
        String normalized = search.trim().toLowerCase(Locale.ROOT);
        String pattern = normalized.isEmpty() ? "" : "%" + normalized + "%";
        long total = jdbc.queryForObject("""
                SELECT COUNT(*) FROM users u
                JOIN user_roles ur ON ur.user_id=u.id
                JOIN roles r ON r.id=ur.role_id
                WHERE r.name='CUSTOMER'
                  AND (?='' OR LOWER(CONCAT_WS(' ',u.first_name,u.last_name,u.email,u.phone)) LIKE ?)
                """, Long.class, normalized, pattern);
        List<CustomerSummary> items = jdbc.query(CUSTOMER_ROWS + """
                 AND (?='' OR LOWER(CONCAT_WS(' ',u.first_name,u.last_name,u.email,u.phone)) LIKE ?)
                 ORDER BY u.created_at DESC LIMIT ? OFFSET ?
                """, (rs, row) -> customerSummary(rs), normalized, pattern, limit, (page - 1) * limit);
        return M3Response.ok("Customers retrieved", new CustomerPage(items, total, page, limit));
    }

    @GetMapping("/admin/customers/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<CustomerDetail> customer(@PathVariable @Positive long id) {
        List<CustomerSummary> matches = jdbc.query(CUSTOMER_ROWS + " AND u.id=?",
                (rs, row) -> customerSummary(rs), id);
        if (matches.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found");
        List<CustomerOrder> orders = jdbc.query("""
                SELECT order_number, created_at, status, payment_method, subtotal, discount, shipping, tax, total
                FROM orders WHERE customer_id=? ORDER BY created_at DESC
                """, (rs, row) -> new CustomerOrder(rs.getString("order_number"), rs.getTimestamp("created_at").toInstant(),
                rs.getString("status"), rs.getString("payment_method"), rs.getBigDecimal("subtotal"),
                rs.getBigDecimal("discount"), rs.getBigDecimal("shipping"), rs.getBigDecimal("tax"),
                rs.getBigDecimal("total")), id);
        return M3Response.ok("Customer profile retrieved", new CustomerDetail(matches.get(0), orders));
    }

    @GetMapping("/admin/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public M3Response<List<StaffView>> staff() {
        List<StaffView> result = users.findDistinctByRoles_NameOrderByFirstNameAsc("STAFF").stream()
                .filter(this::isStaffOnly).map(this::staffView).toList();
        return M3Response.ok("Staff retrieved", result);
    }

    @PostMapping("/admin/staff")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public M3Response<StaffView> createStaff(@Valid @RequestBody CreateStaff request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        Role staffRole = roles.findByName("STAFF")
                .orElseThrow(() -> new IllegalStateException("STAFF role seed is missing"));
        UserAccount account = new UserAccount(email, email, passwordEncoder.encode(request.password()),
                request.name().trim());
        account.setPhone(blankToNull(request.phone()));
        account.getRoles().add(staffRole);
        return M3Response.ok("Staff account created", staffView(users.save(account)));
    }

    @PatchMapping("/admin/staff/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public M3Response<StaffView> updateStaff(@PathVariable @Positive long id, @Valid @RequestBody UpdateStaff request) {
        UserAccount account = requireStaff(id);
        account.setFirstName(request.name().trim());
        account.setPhone(blankToNull(request.phone()));
        account.setActive(request.active());
        return M3Response.ok("Staff account updated", staffView(users.save(account)));
    }

    @GetMapping("/admin/banners")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<List<BannerView>> adminBanners() {
        return M3Response.ok("Banners retrieved", banners(false));
    }

    @GetMapping("/banners")
    public M3Response<List<BannerView>> storefrontBanners() {
        return M3Response.ok("Active banners retrieved", banners(true));
    }

    @PostMapping("/admin/banners")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<BannerView> createBanner(@Valid @RequestBody BannerRequest request) {
        validateBanner(request);
        jdbc.update("""
                INSERT INTO banners(title,image_url,target_url,active,sort_order,starts_at,ends_at)
                VALUES(?,?,?,?,?,?,?)
                """, request.title().trim(), request.imageUrl().trim(), blankToNull(request.targetUrl()),
                request.active(), request.sortOrder(), timestamp(request.startsAt()), timestamp(request.endsAt()));
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return M3Response.ok("Banner created", banner(id));
    }

    @PatchMapping("/admin/banners/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<BannerView> updateBanner(@PathVariable @Positive long id,
                                               @Valid @RequestBody BannerRequest request) {
        validateBanner(request);
        int updated = jdbc.update("""
                UPDATE banners SET title=?,image_url=?,target_url=?,active=?,sort_order=?,starts_at=?,ends_at=?
                WHERE id=?
                """, request.title().trim(), request.imageUrl().trim(), blankToNull(request.targetUrl()),
                request.active(), request.sortOrder(), timestamp(request.startsAt()), timestamp(request.endsAt()), id);
        if (updated != 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Banner not found");
        return M3Response.ok("Banner updated", banner(id));
    }

    @DeleteMapping("/admin/banners/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<Void> deleteBanner(@PathVariable @Positive long id) {
        if (jdbc.update("DELETE FROM banners WHERE id=?", id) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Banner not found");
        }
        return M3Response.ok("Banner deleted", null);
    }

    @GetMapping("/admin/contact-messages")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<List<ContactMessageView>> contactMessages() {
        return M3Response.ok("Contact messages retrieved", jdbc.query("""
                SELECT id,name,email,subject,phone,message,status,created_at,read_at
                FROM contact_messages ORDER BY created_at DESC LIMIT 200
                """, (rs, row) -> new ContactMessageView(rs.getLong("id"), rs.getString("name"),
                rs.getString("email"), rs.getString("subject"), rs.getString("phone"), rs.getString("message"),
                rs.getString("status"), rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("read_at") != null)));
    }

    @PatchMapping("/admin/contact-messages/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public M3Response<ContactMessageView> markContactMessage(@PathVariable @Positive long id,
                                                              @Valid @RequestBody ReadMessage request) {
        int updated = jdbc.update("UPDATE contact_messages SET read_at=? WHERE id=?",
                request.read() ? Timestamp.from(Instant.now()) : null, id);
        if (updated != 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact message not found");
        return M3Response.ok("Contact message updated", contactMessage(id));
    }

    @GetMapping("/storefront/settings")
    public M3Response<StoreSettings> storefrontSettings() {
        return M3Response.ok("Store settings retrieved", settings.current());
    }

    @GetMapping("/admin/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public M3Response<StoreSettings> adminSettings() {
        return M3Response.ok("Store settings retrieved", settings.current());
    }

    @PatchMapping("/admin/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public M3Response<StoreSettings> updateSettings(@Valid @RequestBody UpdateSettings request) {
        if (request.contactEmail() != null && !request.contactEmail().isBlank()
                && !EMAIL.matcher(request.contactEmail().trim()).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email is invalid");
        }
        validateOptionalUrl(request.logoUrl(), "Logo URL");
        StoreSettings saved = settings.update(new StoreSettings(request.storeName().trim(),
                nullToEmpty(request.contactEmail()).trim().toLowerCase(Locale.ROOT), nullToEmpty(request.contactPhone()).trim(),
                nullToEmpty(request.contactAddress()).trim(), nullToEmpty(request.logoUrl()).trim(), request.currencyCode().trim(),
                request.currencySymbol().trim(), request.shippingFee(), request.freeShippingThreshold(),
                request.taxRate()));
        return M3Response.ok("Store settings saved", saved);
    }

    private List<BannerView> banners(boolean storefrontOnly) {
        String sql = """
                SELECT id,title,image_url,target_url,active,sort_order,starts_at,ends_at FROM banners
                """ + (storefrontOnly
                ? " WHERE active=TRUE AND (starts_at IS NULL OR starts_at<=UTC_TIMESTAMP(3)) AND (ends_at IS NULL OR ends_at>UTC_TIMESTAMP(3))"
                : "") + " ORDER BY sort_order,id";
        return jdbc.query(sql, (rs, row) -> bannerView(rs));
    }

    private BannerView banner(long id) {
        List<BannerView> rows = jdbc.query("""
                SELECT id,title,image_url,target_url,active,sort_order,starts_at,ends_at FROM banners WHERE id=?
                """, (rs, row) -> bannerView(rs), id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Banner not found");
        return rows.get(0);
    }

    private BannerView bannerView(java.sql.ResultSet rs) throws java.sql.SQLException {
        Timestamp startsAt = rs.getTimestamp("starts_at");
        Timestamp endsAt = rs.getTimestamp("ends_at");
        return new BannerView(rs.getLong("id"), rs.getString("title"), rs.getString("image_url"),
                rs.getString("target_url"), rs.getBoolean("active"), rs.getInt("sort_order"),
                startsAt == null ? null : startsAt.toInstant(), endsAt == null ? null : endsAt.toInstant());
    }

    private void validateBanner(BannerRequest request) {
        if (request.startsAt() != null && request.endsAt() != null && !request.endsAt().isAfter(request.startsAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Banner end time must be after its start time");
        }
        validateImageUrl(request.imageUrl());
        validateOptionalUrl(request.targetUrl(), "Target URL");
    }

    private void validateImageUrl(String value) {
        String url = value.trim();
        if (url.startsWith("/uploads/") && !url.startsWith("//")) return;
        validateHttpUrl(url, "Image URL");
    }

    private void validateOptionalUrl(String value, String field) {
        if (value != null && !value.isBlank() && !value.trim().startsWith("/")) {
            validateHttpUrl(value.trim(), field);
        } else if (value != null && value.trim().startsWith("//")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be a same-site path or an HTTP(S) URL");
        }
    }

    private void validateHttpUrl(String value, String field) {
        try {
            URI uri = URI.create(value);
            if (!uri.isAbsolute() || !Set.of("http", "https").contains(uri.getScheme().toLowerCase(Locale.ROOT))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " must be a same-site path or an HTTP(S) URL");
        }
    }

    private CustomerSummary customerSummary(java.sql.ResultSet rs) throws java.sql.SQLException {
        Timestamp lastOrder = rs.getTimestamp("last_order_at");
        return new CustomerSummary(rs.getLong("id"), rs.getString("email"), rs.getString("first_name"),
                rs.getString("last_name"), rs.getString("phone"), rs.getLong("order_count"),
                lastOrder == null ? null : lastOrder.toInstant());
    }

    private ContactMessageView contactMessage(long id) {
        List<ContactMessageView> rows = jdbc.query("""
                SELECT id,name,email,subject,phone,message,status,created_at,read_at
                FROM contact_messages WHERE id=?
                """, (rs, row) -> new ContactMessageView(rs.getLong("id"), rs.getString("name"),
                rs.getString("email"), rs.getString("subject"), rs.getString("phone"), rs.getString("message"),
                rs.getString("status"), rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("read_at") != null), id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact message not found");
        return rows.get(0);
    }

    private UserAccount requireStaff(long id) {
        UserAccount account = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff account not found"));
        if (!isStaffOnly(account)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff account not found");
        return account;
    }

    private boolean isStaffOnly(UserAccount account) {
        Set<String> names = account.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet());
        return names.contains("STAFF") && !names.contains("ADMIN");
    }

    private StaffView staffView(UserAccount account) {
        return new StaffView(account.getId(), account.getFirstName(), account.getEmail(), account.getPhone(),
                account.isActive(), "STAFF");
    }

    private static Timestamp timestamp(Instant value) {
        return value == null ? null : Timestamp.from(value);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public record CustomerPage(List<CustomerSummary> items, long total, int page, int limit) {}
    public record CustomerSummary(long id, String email, String firstName, String lastName, String phone,
                                  long orderCount, Instant lastOrderAt) {}
    public record CustomerDetail(CustomerSummary customer, List<CustomerOrder> orders) {}
    public record CustomerOrder(String orderNumber, Instant createdAt, String status, String paymentMethod,
                                java.math.BigDecimal subtotal, java.math.BigDecimal discount,
                                java.math.BigDecimal shipping, java.math.BigDecimal tax, java.math.BigDecimal total) {}
    public record StaffView(long id, String name, String email, String phone, boolean active, String role) {}
    public record CreateStaff(@NotBlank @Size(min = 2, max = 80) String name,
                              @NotBlank @Email @Size(max = 160) String email,
                              @NotBlank @Size(min = 12, max = 128) String password,
                              @Size(max = 30) String phone) {}
    public record UpdateStaff(@NotBlank @Size(min = 2, max = 80) String name,
                              @Size(max = 30) String phone, boolean active) {}
    public record BannerView(long id, String title, String imageUrl, String targetUrl, boolean active,
                             int sortOrder, Instant startsAt, Instant endsAt) {}
    public record BannerRequest(@NotBlank @Size(max = 160) String title,
                                @NotBlank @Size(max = 500) String imageUrl,
                                @Size(max = 500) String targetUrl, boolean active,
                                @Min(0) int sortOrder, Instant startsAt, Instant endsAt) {}
    public record ContactMessageView(long id, String name, String email, String subject, String phone,
                                     String message, String status, Instant createdAt, boolean read) {}
    public record ReadMessage(boolean read) {}
    public record UpdateSettings(@NotBlank @Size(max = 120) String storeName,
                                 @Size(max = 160) String contactEmail, @Size(max = 30) String contactPhone,
                                 @Size(max = 255) String contactAddress, @Size(max = 500) String logoUrl,
                                 @NotBlank @jakarta.validation.constraints.Pattern(regexp = "[A-Z]{3}") String currencyCode,
                                 @NotBlank @Size(max = 8) String currencySymbol,
                                 @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) java.math.BigDecimal shippingFee,
                                 @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) java.math.BigDecimal freeShippingThreshold,
                                 @NotNull @DecimalMin("0.00") @DecimalMax("100.00") @Digits(integer = 3, fraction = 2) java.math.BigDecimal taxRate) {}
}
