package com.example.QuickMart.Service;

import com.example.QuickMart.DTO.CategoryRequest;
import com.example.QuickMart.Exception.ResourceNotFoundException;
import com.example.QuickMart.Mapper.CategoryMapper;
import com.example.QuickMart.Mapper.CategorySearchMapper;
import com.example.QuickMart.Model.Category;
import com.example.QuickMart.Repository.CategoryRepository;
import com.example.QuickMart.Repository.CategorySearchRepository;
import com.example.QuickMart.Repository.RedisDataRepository;
import com.example.QuickMart.SearchModel.CategoryDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final RedisDataRepository redisDataRepository;
    private final CategorySearchRepository categorySearchRepository;


    public Category createCategory(CategoryRequest categoryRequest) {
        Category category = CategoryMapper.mapToCategory(categoryRequest);
        category.setIsActive(true);
        Category savedCategory = categoryRepository.save(category);
        log.info("Category save in repository");

        //save category
        redisDataRepository.saveCategoryById(savedCategory);
        log.info("Category cached in Redis after creation | id={}", savedCategory.getId());

        categorySearchRepository.save(
                CategorySearchMapper.toDocument(savedCategory)
        );
        log.info("Category indexed in Elasticsearch | id={}", savedCategory.getId());
        return savedCategory;
    }

    public Category updateCategory(Long id, CategoryRequest updatedCategory) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category is not found with given id"));

        if (updatedCategory.getName() != null) category.setName(updatedCategory.getName());
        if (updatedCategory.getDescription() != null) category.setDescription(updatedCategory.getDescription());
        if (updatedCategory.getImageUrl() != null) category.setImageUrl(updatedCategory.getImageUrl());
        if (updatedCategory.getIsActive() != null) category.setIsActive(updatedCategory.getIsActive());
        Category savedCategory = categoryRepository.save(category);

        // Update cache
        redisDataRepository.saveCategoryById(savedCategory);
        log.info("Category cache updated | id={}", id);

        categorySearchRepository.save(
                CategorySearchMapper.toDocument(savedCategory)
        );
        log.info("Category indexed updated | id={}", id);
        return savedCategory;
    }


    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category is not found with given id"));
        categoryRepository.delete(category);

        // Evict cache
        redisDataRepository.deleteCategoryById(id);
        log.info("Category removed from Redis cache | id={}", id);

        categorySearchRepository.deleteById(id);
        log.info("Category removed from ElasticSearch | id={}", id);

    }

    public Page<Category> getAll(int page, int size) {
        return categoryRepository.findAll(PageRequest.of(page, size));
    }

    public Category getCategoryById(Long id) {
        Category cachedCategory = redisDataRepository.getCategoryById(id);
        if (cachedCategory != null) {
            log.info("Redis cache HIT for Category | id={}", id);
            return cachedCategory;
        }

        log.warn("Redis cache MISS for Category | id={}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category is not found with given id"));

        redisDataRepository.saveCategoryById(category);
        log.info("Category cached in Redis | id={}", id);
        return category;
    }

    public Page<CategoryDocument> searchCategories(String keyword, int page, int size) {
        return categorySearchRepository
                .findByNameContainingOrDescriptionContaining(
                        keyword,
                        keyword,
                        PageRequest.of(page, size)
                );
    }
}
