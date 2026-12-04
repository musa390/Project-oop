package com.luxeperfume.application.wishlist;
import com.luxeperfume.application.port.WishlistRepository;
import com.luxeperfume.domain.wishlist.Wishlist;
import java.util.List;
public class WishlistService {
    private final WishlistRepository repo;
    public WishlistService(WishlistRepository r) { repo = r; }
    public List<Long> view(long customerId) { return repo.findOrCreate(customerId).productIds(); }
    /** Adding twice is a no-op, not an error. */
    public List<Long> add(long customerId, long productId) { Wishlist w = repo.findOrCreate(customerId); w.add(productId); repo.save(w); return w.productIds(); }
    public List<Long> remove(long customerId, long productId) { Wishlist w = repo.findOrCreate(customerId); w.remove(productId); repo.save(w); return w.productIds(); }
}
