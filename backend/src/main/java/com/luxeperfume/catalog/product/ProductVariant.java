package com.luxeperfume.catalog.product;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name = "product_variants")
public class ProductVariant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id") private Product product;
    @Column(nullable = false, unique = true, length = 80) private String sku;
    @Column(name = "size_ml", nullable = false) private Integer volumeMl;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal price;
    @Column(nullable = false) private boolean active = true;
    public ProductVariant() {}
    public Long getId() { return id; } public Product getProduct() { return product; } public void setProduct(Product v) { product = v; }
    public String getSku() { return sku; } public void setSku(String v) { sku = v; } public Integer getVolumeMl() { return volumeMl; } public void setVolumeMl(Integer v) { volumeMl = v; }
    public BigDecimal getPrice() { return price; } public void setPrice(BigDecimal v) { price = v; } public boolean isActive() { return active; } public void setActive(boolean v) { active = v; }
}
