package com.luxeperfume.application.port;
import com.luxeperfume.domain.cart.Cart;
public interface CartRepository { Cart findOrCreate(long customerId); void save(Cart cart); }
