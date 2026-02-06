package com.example.QuickMart.Service;

import com.example.QuickMart.DTO.ProductRequest;
import com.example.QuickMart.Exception.ResourceNotFoundException;
import com.example.QuickMart.Mapper.ProductMapper;
import com.example.QuickMart.Mapper.ProductSearchMapper;
import com.example.QuickMart.Model.Category;
import com.example.QuickMart.Model.Product;
import com.example.QuickMart.Repository.CategoryRepository;
import com.example.QuickMart.Repository.ProductRepository;
import com.example.QuickMart.Repository.ProductSearchRepository;
import com.example.QuickMart.Repository.RedisDataRepository;
import com.example.QuickMart.SearchModel.ProductDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@RequiredArgsConstructor
@Service
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final RedisDataRepository redisDataRepository;
    private final ProductSearchRepository productSearchRepository;
    private final ProductSearchMapper mapper;

    public Product addProduct(Long categoryId, ProductRequest productRequest) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found with id: " + categoryId)
                );
        Product product = ProductMapper.mapToProduct(category, productRequest);
        Product savedProduct = productRepository.save(product);

        // Save product
        redisDataRepository.saveProductById(savedProduct);
        log.info("Product cached in Redis after creation | id={}", savedProduct.getId());

        productSearchRepository.save(mapper.toDocument(savedProduct));
        log.info("Product indexed in Elasticsearch | id={}", savedProduct.getId());
        return savedProduct;
    }


    public Product updateProduct(Long id, ProductRequest updatedProduct) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found for given id"));

        if (updatedProduct.getName() != null) product.setName(updatedProduct.getName());
        if (updatedProduct.getDescription() != null) product.setDescription(updatedProduct.getDescription());
        if (updatedProduct.getPrice() != null) product.setPrice(updatedProduct.getPrice());
        if (updatedProduct.getQuantity() != null) product.setQuantity(updatedProduct.getQuantity());
        if (updatedProduct.getUnit() != null) product.setUnit(updatedProduct.getUnit());
        if (updatedProduct.getImageUrl() != null) product.setImageUrl(updatedProduct.getImageUrl());
        if (updatedProduct.getIsActive() != null) product.setIsActive(updatedProduct.getIsActive());

        Product savedProduct = productRepository.save(product);

        // Update cache
        redisDataRepository.saveProductById(savedProduct);
        log.info("Product cache updated | id={}", id);

        productSearchRepository.save(mapper.toDocument(savedProduct));
        log.info("Product re-indexed in Elasticsearch | id={}", id);

        return savedProduct;
    }


    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product is not found with given id"));
        productRepository.delete(product);
        redisDataRepository.deleteProductById(id);
        log.info("Product removed from Redis cache | id={}", id);

        productSearchRepository.deleteById(id);
        log.info("Product removed from Elasticsearch | id={}", id);
    }

    public Page<Product> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findAll(pageable);
    }

    public Product getProductById(Long id) {
        Product cachedProduct = redisDataRepository.getProductById(id);
        if (cachedProduct != null) {
            log.info("Redis cache HIT for Product | id={}", id);
            return cachedProduct;
        }
        log.warn("Redis cache MISS for Product | id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found for the given id")
                );
        redisDataRepository.saveProductById(product);
        log.info("Product cached in Redis | id={}", id);
        return product;

    }

    public Page<Product> getProductByCategory(Long categoryId, int page, int size) {
        return productRepository.findByCategoryId(categoryId, PageRequest.of(page, size));
    }

    public Page<ProductDocument> searchProducts(String keyword, int page, int size) {
        return productSearchRepository.findByNameContainingOrDescriptionContaining(
                keyword, keyword, PageRequest.of(page, size)
        );
    }
}
