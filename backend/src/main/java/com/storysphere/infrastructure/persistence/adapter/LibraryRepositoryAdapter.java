package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.LibraryItemPreview;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.repository.LibraryRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import com.storysphere.infrastructure.persistence.mongo.MongoTransactionRunner;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class LibraryRepositoryAdapter implements LibraryRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    private final MongoTransactionRunner transactions;

    public LibraryRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids,
                                    MongoTransactionRunner transactions) {
        this.transactions = transactions;
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public List<LibrarySummary> findByOwner(Long ownerId) {
        return mongoTemplate.find(new Query(Criteria.where("userId").is(ownerId))
                        .with(Sort.by("name").ascending()), Document.class, "libraries")
                .stream().map(this::toSummary).toList();
    }

    @Override
    public Optional<LibrarySummary> findOwnedById(Long ownerId, Long libraryId) {
        Document library = mongoTemplate.findOne(
                new Query(Criteria.where("_id").is(libraryId).and("userId").is(ownerId)),
                Document.class,
                "libraries"
        );
        return library == null ? Optional.empty() : Optional.of(toSummary(library));
    }

    @Override
    public LibrarySummary create(Long ownerId, String name, String description, boolean isPublic) {
        Document library = new Document("_id", ids.nextId("libraries"))
                .append("userId", ownerId)
                .append("name", name)
                .append("description", description)
                .append("isPublic", isPublic)
                .append("createdAt", Instant.now())
                .append("updatedAt", Instant.now());
        mongoTemplate.save(library, "libraries");
        return toSummary(library);
    }

    @Override
    public LibrarySummary update(Long ownerId, Long libraryId, String name, String description, boolean isPublic) {
        // Never upsert: saving a stale copy would bring back a library deleted in the meantime.
        long matched = mongoTemplate.updateFirst(owned(ownerId, libraryId),
                new Update().set("name", name).set("description", description).set("isPublic", isPublic)
                        .set("updatedAt", Instant.now()), "libraries").getMatchedCount();
        if (matched == 0) throw new ResourceNotFoundException("Library", libraryId);
        return findOwnedById(ownerId, libraryId)
                .orElseThrow(() -> new ResourceNotFoundException("Library", libraryId));
    }

    @Override
    public void delete(Long ownerId, Long libraryId) {
        transactions.run(() -> {
            if (mongoTemplate.remove(owned(ownerId, libraryId), "libraries").getDeletedCount() > 0) {
                mongoTemplate.remove(new Query(Criteria.where("libraryId").is(libraryId)), "library_items");
            }
        });
    }

    @Override
    public LibrarySummary addWork(Long ownerId, Long libraryId, Long bookId, Long movieId) {
        long itemId = ids.nextId("library_items");
        String field = bookId != null ? "bookId" : "movieId";
        String otherField = bookId != null ? "movieId" : "bookId";
        Long workId = bookId != null ? bookId : movieId;
        transactions.run(() -> {
            // Writing to the parent makes a concurrent library delete conflict with this insert.
            long matched = mongoTemplate.updateFirst(owned(ownerId, libraryId),
                    new Update().inc("itemsRevision", 1), "libraries").getMatchedCount();
            if (matched == 0) throw new ResourceNotFoundException("Library", libraryId);
            mongoTemplate.upsert(
                    new Query(Criteria.where("libraryId").is(libraryId).and(field).is(workId)),
                    new Update().setOnInsert("_id", itemId).setOnInsert(otherField, null)
                            .setOnInsert("addedAt", Instant.now()),
                    "library_items");
        });
        return findOwnedById(ownerId, libraryId)
                .orElseThrow(() -> new ResourceNotFoundException("Library", libraryId));
    }

    @Override
    public LibrarySummary removeWork(Long ownerId, Long libraryId, Long bookId, Long movieId) {
        ownedLibrary(ownerId, libraryId);
        mongoTemplate.remove(new Query(itemCriteria(libraryId, bookId, movieId)), "library_items");
        return findOwnedById(ownerId, libraryId).orElseThrow();
    }

    @Override
    public boolean bookExists(Long bookId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(bookId)), "books");
    }

    @Override
    public boolean movieExists(Long movieId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(movieId)), "movies");
    }

    private Document ownedLibrary(Long ownerId, Long libraryId) {
        Document library = mongoTemplate.findOne(owned(ownerId, libraryId), Document.class, "libraries");
        if (library == null) {
            throw new ResourceNotFoundException("Library", libraryId);
        }
        return library;
    }

    private static Query owned(Long ownerId, Long libraryId) {
        return new Query(Criteria.where("_id").is(libraryId).and("userId").is(ownerId));
    }

    private LibrarySummary toSummary(Document library) {
        Long libraryId = library.getLong("_id");
        List<LibraryItemPreview> previews = new ArrayList<>();
        List<Document> items = mongoTemplate.find(
                new Query(Criteria.where("libraryId").is(libraryId)).with(Sort.by(Sort.Direction.DESC, "addedAt")),
                Document.class,
                "library_items"
        );
        for (Document item : items) {
            if (item.get("bookId") != null) {
                Document book = mongoTemplate.findById(item.getLong("bookId"), Document.class, "books");
                if (book != null) {
                    previews.add(new LibraryItemPreview(item.getLong("bookId"), "BOOK",
                            book.getString("title"), book.getString("coverImageUrl")));
                }
            } else if (item.get("movieId") != null) {
                Document movie = mongoTemplate.findById(item.getLong("movieId"), Document.class, "movies");
                if (movie != null) {
                    previews.add(new LibraryItemPreview(item.getLong("movieId"), "MOVIE",
                            movie.getString("title"), movie.getString("posterImageUrl")));
                }
            }
        }
        return new LibrarySummary(libraryId, library.getString("name"), library.getString("description"),
                library.getBoolean("isPublic", false), items.size(), List.copyOf(previews));
    }

    private static Criteria itemCriteria(Long libraryId, Long bookId, Long movieId) {
        Criteria target = bookId != null
                ? Criteria.where("bookId").is(bookId)
                : Criteria.where("movieId").is(movieId);
        return new Criteria().andOperator(Criteria.where("libraryId").is(libraryId), target);
    }
}
