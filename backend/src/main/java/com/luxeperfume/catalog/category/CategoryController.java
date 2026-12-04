package com.luxeperfume.catalog.category;
import com.luxeperfume.common.response.ApiResponse; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/categories")
public class CategoryController {
 private final CategoryRepository repo; public CategoryController(CategoryRepository repo){this.repo=repo;}
 @GetMapping public ApiResponse<List<Category>> list(){return ApiResponse.ok("Categorys",repo.findAll());}
 @GetMapping("/{id}") public ApiResponse<Category> get(@PathVariable Long id){return ApiResponse.ok("Category",repo.findById(id).orElseThrow());}
 @PostMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Category> create(@RequestBody Category body){return ApiResponse.ok("Created",repo.save(body));}
 @PutMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Category> update(@PathVariable Long id,@RequestBody Category body){var x=repo.findById(id).orElseThrow();x.setName(body.getName());x.setSlug(body.getSlug());x.setDescription(body.getDescription());x.setActive(body.isActive());return ApiResponse.ok("Updated",repo.save(x));}
 @DeleteMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Void> delete(@PathVariable Long id){repo.deleteById(id);return ApiResponse.ok("Deleted",null);}
}


