package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.SearchCategory;
import com.storysphere.domain.model.SearchHit;
import com.storysphere.domain.model.SearchPage;
import com.storysphere.domain.repository.SearchRepository;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SearchRepositoryAdapter implements SearchRepository {

    private final MongoTemplate mongoTemplate;

    public SearchRepositoryAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public SearchPage searchBooks(String query, int page, int size) {
        return search("books", query, new String[]{"title", "subtitle", "synopsis", "publisher"}, page, size,
                document -> new SearchHit(document.getLong("_id"), SearchCategory.BOOK, document.getString("title"),
                        document.getString("subtitle") == null ? document.getString("publisher") : document.getString("subtitle"),
                        document.getInteger("publicationYear")));
    }

    @Override
    public SearchPage searchMovies(String query, int page, int size) {
        return search("movies", query, new String[]{"title", "originalTitle", "synopsis"}, page, size,
                document -> new SearchHit(document.getLong("_id"), SearchCategory.MOVIE, document.getString("title"),
                        document.getString("originalTitle"), document.getInteger("releaseYear")));
    }

    @Override
    public SearchPage searchAuthors(String query, int page, int size) {
        return search("authors", query, new String[]{"fullName", "nationality", "biography"}, page, size,
                document -> new SearchHit(document.getLong("_id"), SearchCategory.AUTHOR, document.getString("fullName"),
                        document.getString("nationality"), null));
    }

    @Override
    public SearchPage searchDirectors(String query, int page, int size) {
        return search("directors", query, new String[]{"fullName", "nationality", "biography"}, page, size,
                document -> new SearchHit(document.getLong("_id"), SearchCategory.DIRECTOR, document.getString("fullName"),
                        document.getString("nationality"), null));
    }

    private SearchPage search(
            String collection,
            String query,
            String[] fields,
            int page,
            int size,
            java.util.function.Function<Document, SearchHit> mapper
    ) {
        Criteria[] criteria = java.util.Arrays.stream(fields)
                .map(field -> Criteria.where(field).regex(java.util.regex.Pattern.quote(query), "i"))
                .toArray(Criteria[]::new);
        Query mongoQuery = new Query(new Criteria().orOperator(criteria))
                .with(Sort.by(collection.equals("authors") || collection.equals("directors") ? "fullName" : "title").ascending())
                .skip((long) page * size)
                .limit(size);
        long total = mongoTemplate.count(new Query(new Criteria().orOperator(criteria)), Document.class, collection);
        List<SearchHit> hits = mongoTemplate.find(mongoQuery, Document.class, collection).stream().map(mapper).toList();
        int totalPages = (int) Math.ceil(total / (double) size);
        return new SearchPage(hits, page, size, total, totalPages);
    }
}
