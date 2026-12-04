package com.luxeperfume.auth.service;

import com.luxeperfume.auth.entity.UserAccount;
import com.luxeperfume.auth.repository.RoleRepository;
import com.luxeperfume.auth.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrapper implements ApplicationRunner {
    private static final Logger log=LoggerFactory.getLogger(AdminBootstrapper.class);
    private final UserAccountRepository users; private final RoleRepository roles; private final PasswordEncoder encoder;
    @Value("${APP_ADMIN_EMAIL:}") private String email;
    @Value("${APP_ADMIN_PASSWORD:}") private String password;
    @Value("${APP_ADMIN_NAME:Store Administrator}") private String name;
    public AdminBootstrapper(UserAccountRepository users,RoleRepository roles,PasswordEncoder encoder){this.users=users;this.roles=roles;this.encoder=encoder;}
    @Override @Transactional public void run(ApplicationArguments args) {
        if(email==null||email.isBlank()||password==null||password.length()<12){log.warn("Admin bootstrap skipped. Set APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD (12+ chars) in .env to create the first administrator.");return;}
        String normalized=email.trim().toLowerCase();
        var role=roles.findByName("ADMIN").orElseThrow(()->new IllegalStateException("ADMIN role seed missing"));
        var existing=users.findByEmailIgnoreCase(normalized);
        if(existing.isPresent()) {
            if(existing.get().getRoles().stream().noneMatch(r->r.getName().equals("ADMIN"))) throw new IllegalStateException("Configured bootstrap email exists but is not an administrator; refusing automatic privilege escalation");
            log.info("Configured administrator already exists; password was not changed."); return;
        }
        UserAccount account=new UserAccount(normalized,normalized,encoder.encode(password),name==null||name.isBlank()?"Administrator":name);
        account.getRoles().add(role); users.save(account); log.info("Initial administrator account created for {}",normalized);
    }
}
