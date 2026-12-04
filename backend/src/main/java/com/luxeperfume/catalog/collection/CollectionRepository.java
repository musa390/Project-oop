package com.luxeperfume.catalog.collection;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CollectionRepository extends JpaRepository<Collection,Long> { boolean existsBySlug(String slug); }


