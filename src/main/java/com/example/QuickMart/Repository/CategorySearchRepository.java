package com.example.QuickMart.Repository;

import com.example.QuickMart.SearchModel.CategoryDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface CategorySearchRepository extends ElasticsearchRepository<CategoryDocument,Long> {
    List<CategoryDocument> findByNameContaining(String name);

    Page<CategoryDocument> findByNameContainingOrDescriptionContaining(String keyword, String keyword1, PageRequest of);
}
