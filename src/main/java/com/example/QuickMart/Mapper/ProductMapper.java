package com.example.QuickMart.Mapper;

import com.example.QuickMart.DTO.ProductRequest;
import com.example.QuickMart.Model.Category;
import com.example.QuickMart.Model.Product;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProductMapper {
    public Product mapToProduct(Category category, ProductRequest productRequest) {
        return Product.builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .quantity(productRequest.getQuantity())
                .unit(productRequest.getUnit())
                .imageUrl(productRequest.getImageUrl())
                .isActive(true)
                .category(category)
                .build();
    }
}
