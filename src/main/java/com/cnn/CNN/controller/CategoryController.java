package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.CategoryDto;
import com.cnn.CNN.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {


    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryDto.Response>>> getAllCategories() {
        List<CategoryDto.Response> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(200, "Categories retrieved successfully", categories));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryDto.Response>> createOrUpdateCategory(
            @RequestBody CategoryDto.Request request) {

        CategoryDto.Response result = categoryService.createOrUpdateCategory(request);

        boolean isUpdate = request.getId() != null;

        String message = isUpdate ? "Category updated successfully" : "Category created successfully";

        return ResponseEntity.ok(ApiResponse.success(200, message, result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Category deleted successfully", null));
    }

}
