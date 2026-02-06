package com.example.QuickMart.Mapper;

import com.example.QuickMart.DTO.CategoryRequest;
import com.example.QuickMart.Model.Category;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CategoryMapper {
    public Category mapToCategory(CategoryRequest categoryRequest){
        return Category.builder()
                .name(categoryRequest.getName())
                .description(categoryRequest.getDescription())
                .imageUrl(categoryRequest.getImageUrl())
                .build();
    }
}
