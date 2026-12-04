package com.luxeperfume.catalog.product;
import jakarta.persistence.*;
@Entity @Table(name = "product_images")
public class ProductImage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id") private Product product;
    @Column(name = "image_url", nullable = false, length = 500) private String url;
    @Column(name = "sort_order", nullable = false) private int sortOrder;
    public ProductImage() {}
    public Long getId() { return id; } public Product getProduct() { return product; } public void setProduct(Product v) { product = v; }
    public String getUrl() { return url; } public void setUrl(String v) { url = v; } public int getSortOrder() { return sortOrder; } public void setSortOrder(int v) { sortOrder = v; }
}
