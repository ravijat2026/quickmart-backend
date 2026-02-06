package com.example.QuickMart.Mapper;

import com.example.QuickMart.Model.Category;
import com.example.QuickMart.SearchModel.CategoryDocument;
import org.springframework.stereotype.Component;

@Component
public class CategorySearchMapper {

    public static CategoryDocument toDocument(Category category) {
        return new CategoryDocument(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getIsActive()
        );
    }
}
