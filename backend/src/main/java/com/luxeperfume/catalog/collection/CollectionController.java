package com.luxeperfume.catalog.collection;
import com.luxeperfume.common.response.ApiResponse; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/v1/collections")
public class CollectionController {
 private final CollectionRepository repo; public CollectionController(CollectionRepository repo){this.repo=repo;}
 @GetMapping public ApiResponse<List<Collection>> list(){return ApiResponse.ok("Collections",repo.findAll());}
 @GetMapping("/{id}") public ApiResponse<Collection> get(@PathVariable Long id){return ApiResponse.ok("Collection",repo.findById(id).orElseThrow());}
 @PostMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Collection> create(@RequestBody Collection body){return ApiResponse.ok("Created",repo.save(body));}
 @PutMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Collection> update(@PathVariable Long id,@RequestBody Collection body){var x=repo.findById(id).orElseThrow();x.setName(body.getName());x.setSlug(body.getSlug());x.setDescription(body.getDescription());x.setActive(body.isActive());return ApiResponse.ok("Updated",repo.save(x));}
 @DeleteMapping("/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')") public ApiResponse<Void> delete(@PathVariable Long id){repo.deleteById(id);return ApiResponse.ok("Deleted",null);}
}


