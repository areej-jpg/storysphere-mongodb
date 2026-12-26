package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.exception.DuplicateResourceException;
import com.storysphere.domain.model.User;
import com.storysphere.domain.repository.UserRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    public UserRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids) {
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public User save(User user) {
        Document document;
        if (user.getId() == null) {
            document = new Document("_id", ids.nextId("users"));
        } else {
            document = mongoTemplate.findById(user.getId(), Document.class, "users");
            if (document == null) {
                document = new Document("_id", user.getId());
            }
        }
        Instant now = Instant.now();
        document.put("username", user.getUsername());
        document.put("email", user.getEmail());
        document.put("passwordHash", user.getPasswordHash());
        document.put("displayName", user.getDisplayName());
        document.put("active", user.isActive());
        document.putIfAbsent("createdAt", now);
        document.put("updatedAt", now);
        try {
            if (user.getId() == null) {
                mongoTemplate.insert(document, "users");
            } else {
                mongoTemplate.save(document, "users");
            }
        } catch (DuplicateKeyException ex) {
            String message = String.valueOf(ex.getMessage());
            if (message.contains("uq_users_username")) {
                throw new DuplicateResourceException("Username is already taken");
            }
            if (message.contains("uq_users_email")) {
                throw new DuplicateResourceException("Email is already registered");
            }
            throw ex;
        }
        return toDomain(document);
    }

    @Override
    public Optional<User> findById(Long id) {
        Document document = mongoTemplate.findById(id, Document.class, "users");
        return document == null ? Optional.empty() : Optional.of(toDomain(document));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Document document = mongoTemplate.findOne(
                new Query(Criteria.where("email").regex("^" + java.util.regex.Pattern.quote(email) + "$", "i")),
                Document.class,
                "users");
        return document == null ? Optional.empty() : Optional.of(toDomain(document));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Document document = mongoTemplate.findOne(
                new Query(Criteria.where("username").regex("^" + java.util.regex.Pattern.quote(username) + "$", "i")),
                Document.class,
                "users");
        return document == null ? Optional.empty() : Optional.of(toDomain(document));
    }

    @Override
    public boolean existsByEmail(String email) {
        return mongoTemplate.exists(
                new Query(Criteria.where("email").regex("^" + java.util.regex.Pattern.quote(email) + "$", "i")),
                "users");
    }

    @Override
    public boolean existsByUsername(String username) {
        return mongoTemplate.exists(
                new Query(Criteria.where("username").regex("^" + java.util.regex.Pattern.quote(username) + "$", "i")),
                "users");
    }

    private User toDomain(Document document) {
        return User.builder()
                .id(((Number) document.get("_id")).longValue())
                .username(document.getString("username"))
                .email(document.getString("email"))
                .passwordHash(document.getString("passwordHash"))
                .displayName(document.getString("displayName"))
                .active(document.getBoolean("active", true))
                .createdAt(toInstant(document.get("createdAt")))
                .updatedAt(toInstant(document.get("updatedAt")))
                .build();
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof java.util.Date date) return date.toInstant();
        return null;
    }
}
