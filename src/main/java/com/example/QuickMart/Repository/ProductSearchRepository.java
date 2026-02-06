package com.example.QuickMart.Repository;

import com.example.QuickMart.SearchModel.ProductDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, Long> {
    List<ProductDocument> findByNameContaining(String name);

    Page<ProductDocument> findByNameContainingOrDescriptionContaining(String keyword, String keyword1, PageRequest of);
}
