package com.luxeperfume.web;

import com.luxeperfume.security.AuthUser;
import com.luxeperfume.auth.repository.UserAccountRepository;
import com.luxeperfume.auth.entity.UserAccount;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class JwtCurrentUserProvider implements CurrentUserProvider {
    private final UserAccountRepository users;
    public JwtCurrentUserProvider(UserAccountRepository users){this.users=users;}
    private AuthUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUser user)) throw new IllegalStateException("Authenticated user is required");
        return user;
    }
    public long customerId() { return current().id(); }
    private UserAccount account(){return users.findById(current().id()).orElseThrow();}
    public String displayName() { UserAccount u=account();return (u.getFirstName()==null?"":u.getFirstName())+(u.getLastName()==null?"":" "+u.getLastName()); }
    public String email() { return current().email(); }
    public String phone() { String p=account().getPhone();return p==null?"":p; }
    public String actor() { return current().role().toLowerCase() + ":" + current().id(); }
}
