package com.luxeperfume.catalog.brand;
import com.luxeperfume.common.response.ApiResponse; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/brands")
public class BrandController {
 private final BrandRepository repo; public BrandController(BrandRepository repo){this.repo=repo;}
 @GetMapping public ApiResponse<List<Brand>> list(){return ApiResponse.ok("Brands",repo.findAll());}
 @GetMapping("/{id}") public ApiResponse<Brand> get(@PathVariable Long id){return ApiResponse.ok("Brand",repo.findById(id).orElseThrow());}
 @PostMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Brand> create(@RequestBody Brand body){return ApiResponse.ok("Created",repo.save(body));}
 @PutMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Brand> update(@PathVariable Long id,@RequestBody Brand body){var x=repo.findById(id).orElseThrow();x.setName(body.getName());x.setSlug(body.getSlug());x.setDescription(body.getDescription());x.setActive(body.isActive());return ApiResponse.ok("Updated",repo.save(x));}
 @DeleteMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Void> delete(@PathVariable Long id){repo.deleteById(id);return ApiResponse.ok("Deleted",null);}
}


