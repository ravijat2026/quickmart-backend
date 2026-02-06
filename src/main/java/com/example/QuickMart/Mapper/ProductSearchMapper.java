package com.example.QuickMart.Mapper;

import com.example.QuickMart.Model.Product;
import com.example.QuickMart.SearchModel.ProductDocument;
import org.springframework.stereotype.Component;

@Component
public class ProductSearchMapper {

    public ProductDocument toDocument(Product product) {
        return new ProductDocument(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory().getId(),
                product.getCategory().getName()
        );
    }
}

