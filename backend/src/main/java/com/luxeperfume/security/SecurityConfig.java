package com.luxeperfume.security;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration @org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:3001}") String[] origins){
  CorsConfiguration cfg=new CorsConfiguration();
  cfg.setAllowedOrigins(Arrays.stream(origins).map(String::trim).filter(s->!s.isEmpty()).toList());
  cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
  cfg.setAllowedHeaders(List.of("Content-Type","X-XSRF-TOKEN","X-CSRF-TOKEN","Idempotency-Key"));
  cfg.setAllowCredentials(true);
  cfg.setMaxAge(3600L);
  UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
  source.registerCorsConfiguration("/api/**",cfg);
  return source;
 }
 @Bean SecurityFilterChain filterChain(HttpSecurity http, JwtCookieFilter jwtFilter, @Value("${app.cookie.secure:false}") boolean secureCookies) throws Exception {
  var csrfRepo=CookieCsrfTokenRepository.withHttpOnlyFalse();
  csrfRepo.setCookiePath("/");
  csrfRepo.setCookieCustomizer(c->c.sameSite(secureCookies?"None":"Lax").secure(secureCookies));
  var csrfHandler=new CsrfTokenRequestAttributeHandler();
  http.csrf(c->c.csrfTokenRepository(csrfRepo).csrfTokenRequestHandler(csrfHandler))
   .cors(c->{}) .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->res.sendError(HttpServletResponse.SC_UNAUTHORIZED,"Authentication required")))
   .authorizeHttpRequests(a->a.requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/products/**", "/api/v1/categories/**", "/api/v1/brands/**", "/api/v1/collections/**", "/api/v1/banners", "/api/v1/banners/**", "/api/v1/storefront/settings").permitAll().requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/contact").permitAll().requestMatchers("/uploads/**").permitAll().requestMatchers("/api/v1/auth/csrf","/api/v1/auth/register","/api/v1/auth/login","/api/v1/auth/refresh","/api/v1/auth/logout","/api/health","/actuator/health","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll().anyRequest().authenticated())
   .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
  return http.build();
 }
}


