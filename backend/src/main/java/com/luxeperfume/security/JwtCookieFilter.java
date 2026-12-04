package com.luxeperfume.security;
import jakarta.servlet.FilterChain; import jakarta.servlet.ServletException; import jakarta.servlet.http.HttpServletRequest; import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component public class JwtCookieFilter extends OncePerRequestFilter {
 private final JwtService jwt; public JwtCookieFilter(JwtService jwt){this.jwt=jwt;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException {
  String token=null; var cookies=req.getCookies(); if(cookies!=null) for(var c:cookies) if("access_token".equals(c.getName())) token=c.getValue();
  if(token!=null&&SecurityContextHolder.getContext().getAuthentication()==null){try{var claims=jwt.parse(token); long id=claims.get("uid",Number.class).longValue(); var principal=new AuthUser(id,claims.getSubject(),claims.get("role",String.class)); var auth=new UsernamePasswordAuthenticationToken(principal,null,principal.getAuthorities()); SecurityContextHolder.getContext().setAuthentication(auth);}catch(Exception ignored){}}
  chain.doFilter(req,res);
 }
}


