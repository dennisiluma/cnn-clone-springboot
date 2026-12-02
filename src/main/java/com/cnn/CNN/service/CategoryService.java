package com.cnn.CNN.service;


import com.cnn.CNN.dto.CategoryDto;
import com.cnn.CNN.entity.CategoryEntity;
import com.cnn.CNN.exception.BadRequestException;
import com.cnn.CNN.exception.ResourceNotFoundException;
import com.cnn.CNN.repo.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;




    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-");
    }


    @Transactional
    public CategoryDto.Response createOrUpdateCategory(CategoryDto.Request request) {
        CategoryEntity category;

        if (request.getId() != null) {
            // --- UPDATE FLOW ---
            category = categoryRepository.findById(request.getId())
                    .orElseThrow(() -> new BadRequestException("Category not found with id: " + request.getId()));

            // Check if the new name already exists for a DIFFERENT category
            if (!category.getName().equalsIgnoreCase(request.getName()) &&
                    categoryRepository.existsByNameIgnoreCase(request.getName())) {
                throw new BadRequestException("Category already exists: " + request.getName());
            }

            category.setName(request.getName());
            category.setSlug(generateSlug(request.getName()));

        } else {
            // --- CREATE FLOW ---
            if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
                throw new BadRequestException("Category already exists: " + request.getName());
            }

            category = CategoryEntity.builder()
                    .name(request.getName())
                    .slug(generateSlug(request.getName()))
                    .build();
        }

        return CategoryDto.Response.fromEntity(categoryRepository.save(category));
    }

    public List<CategoryDto.Response> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryDto.Response::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with ID: " + id);
        }
        categoryRepository.deleteById(id);
    }



}
