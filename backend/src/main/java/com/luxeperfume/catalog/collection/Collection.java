package com.luxeperfume.catalog.collection;
import jakarta.persistence.*;
@Entity @Table(name="collections")
public class Collection {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=120) private String name;
 @Column(nullable=false,unique=true,length=140) private String slug;
 @Column(length=1000) private String description;
 private boolean active=true;
 public Collection() {}
 public Collection(String name,String slug,String description) {this.name=name;this.slug=slug;this.description=description;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}


