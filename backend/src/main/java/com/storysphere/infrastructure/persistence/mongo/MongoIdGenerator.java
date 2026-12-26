package com.storysphere.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MongoIdGenerator {

    private final MongoTemplate mongoTemplate;

    public MongoIdGenerator(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public long nextId(String collection) {
        Query query = new Query(Criteria.where("_id").is(collection));
        Update update = new Update().inc("sequence", 1);
        Map sequence = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Map.class,
                "sequences"
        );
        Object value = sequence.get("sequence");
        return ((Number) value).longValue();
    }
}
