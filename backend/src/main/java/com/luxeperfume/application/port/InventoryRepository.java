package com.luxeperfume.application.port;
import com.luxeperfume.domain.inventory.Inventory;
import java.util.*;
/** JPA adapter must load rows with PESSIMISTIC_WRITE inside the order transaction. */
public interface InventoryRepository { Optional<Inventory> find(long variantId); List<Inventory> findAll(); void save(Inventory i); }
