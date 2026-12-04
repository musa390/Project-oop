package com.luxeperfume.catalog.product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p where (:keyword is null or lower(p.name) like lower(concat('%',:keyword,'%')) or lower(p.description) like lower(concat('%',:keyword,'%'))) and (:brandId is null or p.brand.id=:brandId) and (:categoryId is null or p.category.id=:categoryId) and (:active is null or p.active=:active)")
    Page<Product> search(@Param("keyword") String keyword, @Param("brandId") Long brandId, @Param("categoryId") Long categoryId, @Param("active") Boolean active, Pageable pageable);
}
