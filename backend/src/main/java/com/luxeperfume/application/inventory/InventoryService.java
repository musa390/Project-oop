package com.luxeperfume.application.inventory;
import com.luxeperfume.application.common.*;
import com.luxeperfume.application.port.InventoryRepository;
import com.luxeperfume.domain.inventory.*;
import java.util.List;
public class InventoryService {
    private final InventoryRepository repo;
    public InventoryService(InventoryRepository r) { repo = r; }
    public List<Inventory> all() { return repo.findAll(); }
    public List<Inventory> lowStock() { return repo.findAll().stream().filter(i -> i.isLowStock() || i.isOutOfStock()).toList(); }
    public Inventory adjust(long variantId, int delta, String reason, String actor) {
        Inventory inv = repo.find(variantId).orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_NOT_FOUND, "No inventory for variant"));
        try { inv.adjust(delta, reason, actor); } catch (IllegalArgumentException e) { throw new BusinessException(ErrorCode.VALIDATION_ERROR, e.getMessage()); }
        repo.save(inv); return inv;
    }
    public List<StockMovement> history(long variantId) {
        return repo.find(variantId).orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_NOT_FOUND, "No inventory for variant")).history();
    }
}
