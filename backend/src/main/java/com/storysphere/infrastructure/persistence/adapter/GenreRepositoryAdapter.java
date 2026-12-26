package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.GenreLabel;
import com.storysphere.domain.repository.GenreRepository;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GenreRepositoryAdapter implements GenreRepository {

    private final MongoTemplate mongoTemplate;

    public GenreRepositoryAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<GenreLabel> findAll() {
        return mongoTemplate.find(new Query().with(Sort.by("name").ascending()), Document.class, "genres")
                .stream()
                .map(document -> new GenreLabel(document.getLong("_id"), document.getString("name")))
                .toList();
    }
}
