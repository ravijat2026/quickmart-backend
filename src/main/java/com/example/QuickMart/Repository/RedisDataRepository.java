package com.example.QuickMart.Repository;

import com.example.QuickMart.Model.Category;
import com.example.QuickMart.Model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class RedisDataRepository {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CATEGORY_KEY = "category:";
    private static final String PRODUCT_KEY = "product:";
    private static final Duration TTL = Duration.ofMinutes(30);

    public void saveCategoryById(Category category) {
        redisTemplate.opsForValue()
                .set(CATEGORY_KEY + category.getId(), category, TTL);
    }

    public Category getCategoryById(Long id) {
        return (Category) redisTemplate.opsForValue()
                .get(CATEGORY_KEY + id);
    }

    public void deleteCategoryById(Long id) {
        redisTemplate.delete(CATEGORY_KEY + id);
    }


    public void saveProductById(Product product) {
        redisTemplate.opsForValue()
                .set(PRODUCT_KEY + product.getId(), product, TTL);
    }

    public Product getProductById(Long id) {
        return (Product) redisTemplate.opsForValue()
                .get(PRODUCT_KEY + id);
    }

    public void deleteProductById(Long id) {
        redisTemplate.delete(PRODUCT_KEY + id);
    }
}
