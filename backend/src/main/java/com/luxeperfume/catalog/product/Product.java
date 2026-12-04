package com.luxeperfume.catalog.product;

import com.luxeperfume.catalog.brand.Brand;
import com.luxeperfume.catalog.category.Category;
import com.luxeperfume.catalog.collection.Collection;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "category_id") private Category category;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "brand_id") private Brand brand;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false, unique = true, length = 180) private String slug;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(name = "base_price", nullable = false, precision = 12, scale = 2) private BigDecimal basePrice;
    @Column(name = "fragrance_family", length = 80) private String fragranceFamily;
    @Column(name = "top_notes", length = 500) private String topNotes;
    @Column(name = "heart_notes", length = 500) private String heartNotes;
    @Column(name = "base_notes", length = 500) private String baseNotes;
    @Column(name = "badge", length = 40) private String badge;
    @Column(name = "old_price", precision = 12, scale = 2) private BigDecimal oldPrice;
    @Column(name = "gender", length = 30) private String gender;
    @Column(name = "longevity", length = 40) private String longevity;
    @Column(name = "sillage", length = 40) private String sillage;
    @Column(nullable = false, precision = 3, scale = 2) private BigDecimal rating = BigDecimal.ZERO;
    @Column(name = "review_count", nullable = false) private int reviewCount;
    @Column(nullable = false) private boolean active = true;
    @ManyToMany @JoinTable(name = "product_collections", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "collection_id")) private List<Collection> collections = new ArrayList<>();
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true) private List<ProductImage> images = new ArrayList<>();
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true) private List<ProductVariant> variants = new ArrayList<>();
    @Transient private boolean featured;
    public Product() {}
    public Long getId() { return id; }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getSlug() { return slug; } public void setSlug(String v) { slug = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public BigDecimal getBasePrice() { return basePrice; } public void setBasePrice(BigDecimal v) { basePrice = v; }
    public BigDecimal getPrice() { return basePrice; } public void setPrice(BigDecimal v) { basePrice = v; }
    public String getFragranceFamily() { return fragranceFamily; } public void setFragranceFamily(String v) { fragranceFamily = v; }
    public String getScentFamily() { return fragranceFamily; } public void setScentFamily(String v) { fragranceFamily = v; }
    public String getTopNotes() { return topNotes; } public void setTopNotes(String v) { topNotes = v; }
    public String getHeartNotes() { return heartNotes; } public void setHeartNotes(String v) { heartNotes = v; }
    public String getBaseNotes() { return baseNotes; } public void setBaseNotes(String v) { baseNotes = v; }
    public String getBadge() { return badge; } public void setBadge(String v) { badge = v; }
    public BigDecimal getOldPrice() { return oldPrice; } public void setOldPrice(BigDecimal v) { oldPrice = v; }
    public String getGender() { return gender; } public void setGender(String v) { gender = v; }
    public String getLongevity() { return longevity; } public void setLongevity(String v) { longevity = v; }
    public String getSillage() { return sillage; } public void setSillage(String v) { sillage = v; }
    public BigDecimal getRating() { return rating; } public void setRating(BigDecimal v) { rating = v; }
    public int getReviewCount() { return reviewCount; } public void setReviewCount(int v) { reviewCount = v; }
    public boolean isActive() { return active; } public void setActive(boolean v) { active = v; }
    public boolean isFeatured() { return featured; } public void setFeatured(boolean v) { featured = v; }
    public Category getCategory() { return category; } public void setCategory(Category v) { category = v; }
    public Brand getBrand() { return brand; } public void setBrand(Brand v) { brand = v; }
    public List<Collection> getCollections() { return collections; } public void setCollections(List<Collection> v) { collections = v; }
    public List<ProductImage> getImages() { return images; } public void setImages(List<ProductImage> v) { images = v; }
    public List<ProductVariant> getVariants() { return variants; } public void setVariants(List<ProductVariant> v) { variants = v; }
}
