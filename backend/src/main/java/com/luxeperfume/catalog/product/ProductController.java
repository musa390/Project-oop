package com.luxeperfume.catalog.product;

import com.luxeperfume.catalog.brand.Brand;
import com.luxeperfume.catalog.brand.BrandRepository;
import com.luxeperfume.catalog.category.Category;
import com.luxeperfume.catalog.category.CategoryRepository;
import com.luxeperfume.catalog.collection.Collection;
import com.luxeperfume.catalog.collection.CollectionRepository;
import com.luxeperfume.common.response.ApiResponse;
import jakarta.transaction.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final CollectionRepository collections;
    private final JdbcTemplate jdbc;

    public ProductController(ProductRepository products, CategoryRepository categories,
                             BrandRepository brands, CollectionRepository collections, JdbcTemplate jdbc) {
        this.products = products; this.categories = categories; this.brands = brands;
        this.collections = collections; this.jdbc = jdbc;
    }

    @GetMapping
    @Transactional
    public ApiResponse<List<ProductView>> list(@RequestParam(required=false) String q,
            @RequestParam(required=false) Boolean active, @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="100") int size) {
        boolean admin = isAdmin();
        Boolean visible = admin ? active : Boolean.TRUE;
        var found = products.search(q, null, null, visible,
                org.springframework.data.domain.PageRequest.of(Math.max(0,page), Math.min(Math.max(1,size),100),
                        org.springframework.data.domain.Sort.by("name")));
        return ApiResponse.ok("Products", found.getContent().stream().map(this::view).toList());
    }

    @GetMapping("/{id}") @Transactional
    public ApiResponse<ProductView> get(@PathVariable Long id) {
        Product p=products.findById(id).orElseThrow();
        if (!p.isActive() && !isAdmin()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        return ApiResponse.ok("Product",view(p));
    }

    @GetMapping("/slug/{slug}") @Transactional
    public ApiResponse<ProductView> bySlug(@PathVariable String slug) {
        Product p=products.findAll().stream().filter(x->slug.equals(x.getSlug())).findFirst().orElseThrow();
        if (!p.isActive() && !isAdmin()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        return ApiResponse.ok("Product",view(p));
    }

    @PostMapping @Transactional @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ApiResponse<ProductView> create(@RequestBody ProductWrite body) {
        Product p=new Product(); apply(p,body); return ApiResponse.ok("Created",view(products.save(p)));
    }

    @PutMapping("/{id}") @Transactional @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ApiResponse<ProductView> update(@PathVariable Long id,@RequestBody ProductWrite body) {
        Product p=products.findById(id).orElseThrow(); apply(p,body); return ApiResponse.ok("Updated",view(products.save(p)));
    }

    @DeleteMapping("/{id}") @Transactional @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) { Product p=products.findById(id).orElseThrow(); p.setActive(false); products.save(p); return ApiResponse.ok("Archived",null); }

    private void apply(Product p, ProductWrite b) {
        if (b.name()==null || b.name().isBlank() || b.slug()==null || b.slug().isBlank() || b.price()==null || b.price().signum()<=0)
            throw new IllegalArgumentException("Name, slug and positive price are required");
        String categoryName=(b.category()==null||b.category().isBlank())?"Signature":b.category();
        Category category=categories.findAll().stream().filter(x->x.getName().equalsIgnoreCase(categoryName) || x.getSlug().equalsIgnoreCase(slug(categoryName))).findFirst().orElseGet(()->categories.save(new Category(categoryName,slug(categoryName),null)));
        Brand brand=brands.findAll().stream().filter(x->x.getName().equalsIgnoreCase(Optional.ofNullable(b.brand()).orElse("LUXE PARFUMS"))).findFirst().orElseGet(()->brands.save(new Brand("LUXE PARFUMS","luxe-parfums",null)));
        p.setName(b.name().trim()); p.setSlug(slug(b.slug())); p.setDescription(b.description()); p.setBasePrice(b.price()); p.setOldPrice(b.oldPrice());
        p.setCategory(category); p.setBrand(brand); p.setGender(b.gender()); p.setFragranceFamily(b.fragranceFamily()); p.setBadge(b.badge()); p.setLongevity(b.longevity()); p.setSillage(b.sillage());
        p.setTopNotes(join(b.topNotes())); p.setHeartNotes(join(b.heartNotes())); p.setBaseNotes(join(b.baseNotes())); p.setActive(b.active()); p.setFeatured(b.featured());
        p.getCollections().clear();
        if (b.collection()!=null && !b.collection().isBlank()) {
            String cs=slug(b.collection()); Collection col=collections.findAll().stream().filter(x->x.getSlug().equals(cs)||x.getName().equalsIgnoreCase(b.collection())).findFirst().orElseGet(()->collections.save(new Collection(b.collection(),cs,null)));
            p.getCollections().add(col);
        }
        p.getImages().clear(); int i=0;
        if (b.images()!=null) for(String url:b.images()) if(url!=null&&!url.isBlank()) { ProductImage img=new ProductImage(); img.setProduct(p); img.setUrl(url); img.setSortOrder(i++); p.getImages().add(img); }
        if (b.variants()!=null) {
            Set<Integer> desiredSizes=new HashSet<>();
            for (var v:b.variants()) {
                if(v.sizeMl()==null||!List.of(30,50,100).contains(v.sizeMl())||v.price()==null||v.price().signum()<=0||v.sku()==null||v.sku().isBlank()||!desiredSizes.add(v.sizeMl())) throw new IllegalArgumentException("Each variant needs a unique size, SKU and positive price");
            }
            p.getVariants().removeIf(existing->!desiredSizes.contains(existing.getVolumeMl()));
            for (var v:b.variants()) {
                ProductVariant pv=p.getVariants().stream().filter(existing->existing.getVolumeMl().equals(v.sizeMl())).findFirst().orElseGet(()->{ProductVariant created=new ProductVariant();created.setProduct(p);p.getVariants().add(created);return created;});
                pv.setSku(v.sku()); pv.setVolumeMl(v.sizeMl()); pv.setPrice(v.price()); pv.setActive(v.active());
            }
        }
        products.saveAndFlush(p);
        if (b.variants()!=null) for(var v:b.variants()) {
            Long variantId=jdbc.queryForObject("SELECT id FROM product_variants WHERE sku=?",Long.class,v.sku());
            int stock=Math.max(0,Optional.ofNullable(v.stock()).orElse(0));
            List<Integer> beforeRows=jdbc.query("SELECT available_qty FROM inventory WHERE variant_id=?",(rs,row)->rs.getInt(1),variantId);
            jdbc.update("INSERT INTO inventory(variant_id,available_qty,reserved_qty,sold_qty,low_stock_threshold) VALUES(?,?,0,0,3) ON DUPLICATE KEY UPDATE available_qty=VALUES(available_qty)",variantId,stock);
            if(!beforeRows.isEmpty() && beforeRows.get(0)!=stock){int before=beforeRows.get(0);jdbc.update("INSERT INTO inventory_movements(variant_id,previous_qty,changed_qty,new_qty,reason,actor) VALUES(?,?,?,?,?,?)",variantId,before,stock-before,stock,"PRODUCT_STOCK_SET","admin");}
        }
    }

    private ProductView view(Product p) {
        List<ProductView.VariantView> variants=p.getVariants().stream().map(v->{
            List<Integer> stockRows=jdbc.query("SELECT available_qty FROM inventory WHERE variant_id=?",(rs,row)->rs.getInt(1),v.getId());
            int stock=stockRows.isEmpty()?0:stockRows.get(0);
            return new ProductView.VariantView(v.getId(),v.getSku(),v.getVolumeMl(),v.getPrice(),stock,v.isActive());
        }).toList();
        List<String> images=p.getImages().stream().sorted(Comparator.comparingInt(ProductImage::getSortOrder)).map(ProductImage::getUrl).toList();
        String collection=p.getCollections().stream().findFirst().map(Collection::getName).orElse("Signature");
        int stock=variants.stream().mapToInt(ProductView.VariantView::stock).sum();
        return new ProductView(p.getId(),p.getSlug(),p.getName(),p.getBrand()==null?"LUXE PARFUMS":p.getBrand().getName(),p.getGender(),collection,
                p.getCategory()==null?collection:p.getCategory().getName(),p.getBasePrice(),p.getOldPrice(),p.getDescription(),images.isEmpty()?null:images.get(0),images,p.getBadge(),p.getRating(),p.getReviewCount(),split(p.getTopNotes()),split(p.getHeartNotes()),split(p.getBaseNotes()),p.getFragranceFamily(),p.getLongevity(),p.getSillage(),stock,variants,p.isActive(),p.isFeatured());
    }
    private boolean isAdmin(){Authentication a=SecurityContextHolder.getContext().getAuthentication();return a!=null&&a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")||x.getAuthority().equals("ROLE_STAFF"));}
    private String slug(String s){return s==null?"":java.text.Normalizer.normalize(s.trim().toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");}
    private String join(List<String> v){return v==null?null:String.join(", ",v);}
    private List<String> split(String v){return v==null||v.isBlank()?List.of():Arrays.stream(v.split(",\\s*")).toList();}
}
