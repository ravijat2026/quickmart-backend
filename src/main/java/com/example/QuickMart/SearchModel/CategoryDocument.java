package com.example.QuickMart.SearchModel;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "categories")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDocument {

    @Id
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
}
