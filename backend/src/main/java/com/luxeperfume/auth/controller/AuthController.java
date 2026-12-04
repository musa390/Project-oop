package com.luxeperfume.auth.controller;
import com.luxeperfume.auth.dto.AuthDtos.*; import com.luxeperfume.auth.service.AuthService; import com.luxeperfume.security.AuthUser; import com.luxeperfume.auth.repository.UserAccountRepository; import com.luxeperfume.auth.entity.UserAccount;
import jakarta.servlet.http.HttpServletRequest; import jakarta.servlet.http.HttpServletResponse; import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import org.springframework.web.bind.annotation.CookieValue;
import java.util.Map;
@RestController @RequestMapping("/api/v1/auth") public class AuthController {
 private final AuthService auth; private final boolean secureCookies; private final UserAccountRepository users; public AuthController(AuthService auth,UserAccountRepository users,@org.springframework.beans.factory.annotation.Value("${app.cookie.secure:false}") boolean secureCookies){this.auth=auth;this.users=users;this.secureCookies=secureCookies;}
 private String cookieFlags(){return "; HttpOnly; SameSite="+(secureCookies?"None":"Lax")+(secureCookies?"; Secure":"");}
 private void setCookies(HttpServletResponse res,AuthService.UserRecord u){String flags=cookieFlags();res.addHeader("Set-Cookie","access_token="+auth.access(u)+"; Path="+"/"+flags+"; Max-Age=900");res.addHeader("Set-Cookie","refresh_token="+auth.newRefresh(u)+"; Path=/api/v1/auth"+flags+"; Max-Age=604800");}
 @GetMapping("/csrf") public ResponseEntity<?> csrf(org.springframework.security.web.csrf.CsrfToken token){return ResponseEntity.ok(Map.of("headerName",token.getHeaderName(),"parameterName",token.getParameterName(),"token",token.getToken()));}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r,HttpServletResponse res){var u=auth.register(r);setCookies(res,u);return ResponseEntity.status(201).body(Map.of("email",u.email(),"role",u.role()));}
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r,HttpServletResponse res){var u=auth.authenticate(r);setCookies(res,u);return ResponseEntity.ok(Map.of("email",u.email(),"role",u.role()));}
 @PostMapping("/refresh") public ResponseEntity<?> refresh(@CookieValue(value="refresh_token",required=false) String token,HttpServletResponse res){if(token==null)return ResponseEntity.status(401).body(Map.of("error","Refresh token missing"));var u=auth.refresh(token);setCookies(res,u);return ResponseEntity.ok(Map.of("email",u.email(),"role",u.role()));}
 @PostMapping("/logout") public ResponseEntity<?> logout(@CookieValue(value="refresh_token",required=false) String token,HttpServletResponse res){auth.revoke(token);String flags=cookieFlags();res.addHeader("Set-Cookie","access_token=; Path=/"+flags+"; Max-Age=0");res.addHeader("Set-Cookie","refresh_token=; Path=/api/v1/auth"+flags+"; Max-Age=0");return ResponseEntity.ok(Map.of("message","Logged out"));}

 public record ProfileRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min=2,max=80) String name,@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Pattern(regexp="^(?:\\+?880|0)1[3-9]\\d{8}$") @jakarta.validation.constraints.Size(max=30) String phone){}
 @PatchMapping("/profile") @org.springframework.security.access.prepost.PreAuthorize("hasRole('CUSTOMER')") @org.springframework.transaction.annotation.Transactional
 public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileRequest body,Authentication authentication){AuthUser principal=(AuthUser)authentication.getPrincipal();UserAccount account=users.findById(principal.id()).orElseThrow();String[] parts=body.name().trim().split("\\s+",2);account.setFirstName(parts[0]);account.setLastName(parts.length>1?parts[1]:null);account.setPhone(body.phone().trim());users.save(account);return ResponseEntity.ok(Map.of("name",body.name().trim(),"email",account.getEmail(),"phone",account.getPhone()));}
 @GetMapping("/me") public ResponseEntity<?> me(Authentication authentication){if(authentication==null)return ResponseEntity.status(401).build();var u=(AuthUser)authentication.getPrincipal();return ResponseEntity.ok(Map.of("email",u.email(),"role",u.role()));}
}


