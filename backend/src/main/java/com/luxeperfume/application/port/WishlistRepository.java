package com.luxeperfume.application.port;
import com.luxeperfume.domain.wishlist.Wishlist;
public interface WishlistRepository { Wishlist findOrCreate(long customerId); void save(Wishlist w); }
