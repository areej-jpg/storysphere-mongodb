package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.GenreRef;
import com.storysphere.domain.model.TasteMatch;
import com.storysphere.domain.model.TasteMatchWork;
import com.storysphere.domain.repository.TasteMatchRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public class TasteMatchRepositoryAdapter implements TasteMatchRepository {

    private final MongoTemplate mongoTemplate;

    public TasteMatchRepositoryAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public TasteMatch compare(Long viewerUserId, Long targetUserId) {
        Document target = mongoTemplate.findById(targetUserId, Document.class, "users");
        String displayName = target == null ? "Reader" :
                target.getString("displayName") == null ? target.getString("username") : target.getString("displayName");
        Map<String, Integer> mine = highRatings(viewerUserId);
        Map<String, Integer> theirs = highRatings(targetUserId);
        Set<String> sharedKeys = new HashSet<>(mine.keySet());
        sharedKeys.retainAll(theirs.keySet());
        int matchPercent = jaccardPercent(mine.keySet(), theirs.keySet());

        List<TasteMatchWork> sharedWorks = new ArrayList<>();
        for (String key : sharedKeys) {
            String[] parts = key.split(":", 2);
            String kind = parts[0];
            Long workId = Long.valueOf(parts[1]);
            String collection = kind.equals("BOOK") ? "books" : "movies";
            Document work = mongoTemplate.findById(workId, Document.class, collection);
            if (work == null) continue;
            sharedWorks.add(new TasteMatchWork(workId, kind, work.getString("title"),
                    work.getString(kind.equals("BOOK") ? "coverImageUrl" : "posterImageUrl"),
                    work.getInteger(kind.equals("BOOK") ? "publicationYear" : "releaseYear"),
                    mine.get(key), theirs.get(key)));
        }
        sharedWorks.sort(Comparator.comparing(TasteMatchWork::title, String.CASE_INSENSITIVE_ORDER));

        Set<Long> mineGenres = genresFor(mine.keySet());
        Set<Long> theirGenres = genresFor(theirs.keySet());
        mineGenres.retainAll(theirGenres);
        List<GenreRef> sharedGenres = mineGenres.stream().sorted().map(id -> {
            Document genre = mongoTemplate.findById(id, Document.class, "genres");
            return genre == null ? null : new GenreRef(id, genre.getString("name"));
        }).filter(java.util.Objects::nonNull).toList();

        return new TasteMatch(targetUserId, displayName, matchPercent, mine.size(), theirs.size(),
                List.copyOf(sharedWorks), sharedGenres);
    }

    private Map<String, Integer> highRatings(Long userId) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Document rating : mongoTemplate.find(
                new Query(Criteria.where("userId").is(userId).and("score").gte(4)),
                Document.class,
                "ratings")) {
            if (rating.get("bookId") != null) result.put("BOOK:" + rating.getLong("bookId"), rating.getInteger("score"));
            if (rating.get("movieId") != null) result.put("MOVIE:" + rating.getLong("movieId"), rating.getInteger("score"));
        }
        return result;
    }

    private Set<Long> genresFor(Set<String> ratedWorks) {
        Set<Long> genres = new HashSet<>();
        for (String key : ratedWorks) {
            String[] parts = key.split(":", 2);
            Document work = mongoTemplate.findById(Long.valueOf(parts[1]), Document.class,
                    parts[0].equals("BOOK") ? "books" : "movies");
            if (work != null) genres.addAll(ids(work.get("genreIds")));
        }
        return genres;
    }

    private static List<Long> ids(Object value) {
        if (!(value instanceof List<?> list)) return List.of();
        List<Long> result = new ArrayList<>();
        for (Object item : list) if (item instanceof Number number) result.add(number.longValue());
        return result;
    }

    static int jaccardPercent(Collection<?> first, Collection<?> second) {
        Set<Object> union = new HashSet<>(first);
        union.addAll(second);
        if (union.isEmpty()) return 0;
        Set<Object> intersection = new HashSet<>(first);
        intersection.retainAll(second);
        return (int) Math.round(intersection.size() * 100.0 / union.size());
    }
}
