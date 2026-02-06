package com.example.QuickMart.SearchModel;


import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "products123")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDocument {
    @Id
    private Long id;

    private String name;
    private String description;
    private Double price;

    private Long categoryId;
    private String categoryName;
}
