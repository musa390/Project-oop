package com.luxeperfume.web;
/** Member 2 implements this from the authenticated principal (JWT cookie). customerId must NEVER come from the request body. */
public interface CurrentUserProvider {
    long customerId();
    String displayName();
    String email();
    String phone();
    String actor();   // e.g. "admin:7" for audit/history
}
