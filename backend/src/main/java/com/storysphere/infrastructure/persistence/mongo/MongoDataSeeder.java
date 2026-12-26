package com.storysphere.infrastructure.persistence.mongo;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Restores missing seed records. Every record has a stable identity and is written with
 * insert-if-absent semantics, so existing documents are never overwritten.
 */
@Component
public class MongoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MongoDataSeeder.class);
    /** Public demo credential. Disable demo data (STORYSPHERE_SEED_DEMO_DATA=false) outside demos. */
    private static final String DEMO_PASSWORD_HASH = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG";

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;
    private final boolean seedDemoData;

    public MongoDataSeeder(MongoTemplate mongoTemplate, MongoIdGenerator ids,
                           @Value("${storysphere.seed.demo-data:true}") boolean seedDemoData) {
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
        this.seedDemoData = seedDemoData;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedGenres();
        seedPeople();
        seedBooks();
        seedMovies();
        if (seedDemoData) {
            seedDemoReviews(seedDemoUsers());
        }
    }

    private Map<String, Long> seedDemoUsers() {
        Map<String, Long> userIds = new HashMap<>();
        String[][] readers = {
                {"reader1", "Amina", "1"}, {"cinephile", "Omar", "2"}, {"bookworm", "Leila", "3"}
        };
        for (String[] reader : readers) {
            ensureUser(reader[0], Long.parseLong(reader[2]), new LinkedHashMap<>(Map.of("displayName", reader[1])))
                    .ifPresent(id -> userIds.put(reader[0], id));
        }
        String[][] profiles = {
                {"demo_noura", "Demo - Noura", "1,2"},
                {"demo_samir", "Demo - Samir", "1,5"},
                {"demo_maya", "Demo - Maya", "3,4"},
                {"demo_yusuf", "Demo - Yusuf", "2,3"},
                {"demo_lina", "Demo - Lina", "1,3"}
        };
        for (String[] profile : profiles) {
            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("displayName", profile[1]);
            fields.put("bio", "A sample profile for the StorySphere preview.");
            fields.put("favoriteGenreIds", Arrays.stream(profile[2].split(",")).map(Long::valueOf).toList());
            fields.put("isDemo", true);
            ensureUser(profile[0], null, fields).ifPresent(id -> userIds.put(profile[0], id));
        }
        return userIds;
    }

    /** Returns the id of the existing or newly created account, keyed by username. */
    private Optional<Long> ensureUser(String username, Long preferredId, Map<String, Object> fields) {
        String email = username + "@storysphere.local";
        Document existing = findByAccountField("username", username);
        if (existing != null) return Optional.of(((Number) existing.get("_id")).longValue());
        if (findByAccountField("email", email) != null) {
            log.warn("Demo user {} not created: {} belongs to another account", username, email);
            return Optional.empty();
        }
        long id = preferredId != null && !mongoTemplate.exists(byId(preferredId), "users")
                ? preferredId
                : ids.nextId("users");
        Instant now = Instant.now();
        Document user = new Document("_id", id)
                .append("username", username)
                .append("email", email)
                .append("passwordHash", DEMO_PASSWORD_HASH)
                .append("active", true)
                .append("createdAt", now)
                .append("updatedAt", now);
        user.putAll(fields);
        try {
            mongoTemplate.insert(user, "users");
        } catch (DuplicateKeyException ex) {
            // Another instance seeded or registered it first.
            return Optional.ofNullable(findByAccountField("username", username))
                    .map(found -> ((Number) found.get("_id")).longValue());
        }
        mongoTemplate.upsert(byId("users"), new Update().max("sequence", id), "sequences");
        return Optional.of(id);
    }

    private Document findByAccountField(String field, String value) {
        return mongoTemplate.findOne(new Query(Criteria.where(field)
                        .regex("^" + java.util.regex.Pattern.quote(value) + "$", "i")),
                Document.class, "users");
    }

    private void seedDemoReviews(Map<String, Long> userIds) {
        Object[][] reviews = {
                {"demo_noura", 1L, null, "A desert that gets under your skin", "What stays with me is how the harshness of Arrakis shapes every choice. The world feels enormous, but the story always comes back to people trying to survive inside it.", false},
                {"demo_samir", 1L, null, "Politics, ecology, and a lot of sand", "I loved how the setting is not just scenery. Water, power, and belief are woven into the conflicts, so even the quiet chapters feel consequential.", false},
                {"demo_maya", 2L, null, "A dreamlike little world", "The circus has such a vivid atmosphere. I took my time with this one and enjoyed how the small details gradually connected.", false},
                {"demo_yusuf", 3L, null, "A voice finding its own shape", "This retelling made me think about who gets to tell a myth. Circe's growth feels earned, and the quieter moments are my favorite.", false},
                {"demo_lina", 4L, null, "A joyful problem-solving adventure", "The science is playful and the central friendship gives the big cosmic stakes a warm, human center. Great pick for a weekend read.", false},
                {"demo_noura", 5L, null, "An unsettling, necessary read", "The speculative premise is gripping, but the emotional weight is what makes this book difficult to put aside.", true},
                {"demo_samir", 6L, null, "Still sparkling after all these years", "The humor gives the romance its charm. Elizabeth's sharp observations make every reread feel lively.", false},
                {"demo_maya", 7L, null, "A whole family in a few chapters", "Each sister feels distinct, and the book makes ordinary ambitions feel worthy of an epic. I kept coming back to the family scenes.", false},
                {"demo_yusuf", 8L, null, "Big ideas with a tender center", "The collection balances speculative ideas with intimate human questions. The title story especially rewards a slow read.", false},
                {"demo_lina", 9L, null, "A strange and thoughtful classic", "Its future is bleak, but the questions about empathy and identity are what lingered for me afterward.", false},
                {"demo_noura", null, 1L, "A spectacle with a human pulse", "The scale is incredible, but the film is strongest when it slows down and lets the characters sit with the cost of their choices.", false},
                {"demo_samir", null, 1L, "A world worth seeing on a big screen", "The sound and landscapes are immersive. Even if you know the story, the visual rhythm makes it feel fresh.", false},
                {"demo_maya", null, 2L, "Quietly moving science fiction", "I appreciated that the mystery is also a story about communication and grief. The restrained performances sell the emotion.", false},
                {"demo_yusuf", null, 3L, "Beautiful, but deliberately chilly", "The production design is stunning, and the patient pace gives the city a haunting mood. Definitely one to discuss afterward.", false},
                {"demo_lina", null, 4L, "A warm, witty adaptation", "The performances make the banter sing, and the film keeps the characters' wit and tenderness in balance.", false},
                {"demo_noura", null, 5L, "A story about making room for yourself", "I liked how this version lets the sisters have different kinds of ambition without treating one path as the only right answer.", false},
                {"demo_samir", null, 6L, "Small moments, enormous feeling", "The patient storytelling and natural performances make the landscape feel like part of the cast.", false},
                {"demo_noura", null, 2L, "A second watch made it richer", "Knowing the shape of the story let me notice all the careful choices in the sound and editing. It stayed with me.", false},
                {"demo_yusuf", null, 1L, "A thoughtful companion to the novel", "The adaptation has its own point of view and knows when to let an image do the talking. The scale never overwhelms the people.", false},
                {"demo_lina", 2L, null, "I read this right after the movie", "Seeing the source story and the adaptation close together made the changes fascinating. Both versions have something distinct to say.", false}
        };
        Instant now = Instant.now();
        for (int i = 0; i < reviews.length; i++) {
            Object[] review = reviews[i];
            String seedKey = "demo-review-" + (i + 1);
            Long userId = userIds.get((String) review[0]);
            if (userId == null) continue;

            String targetField = review[1] != null ? "bookId" : "movieId";
            Object targetId = review[1] != null ? review[1] : review[2];
            boolean present = mongoTemplate.exists(new Query(Criteria.where("seedKey").is(seedKey)), "reviews")
                    || mongoTemplate.exists(new Query(Criteria.where("userId").is(userId)
                    .and(targetField).is(targetId)), "reviews");
            if (present) continue;

            Instant reviewedAt = now.minusSeconds((long) (reviews.length - i) * 86400);
            Document document = new Document("_id", ids.nextId("reviews"))
                    .append("userId", userId)
                    .append("bookId", review[1])
                    .append("movieId", review[2])
                    .append("ratingId", null)
                    .append("title", review[3])
                    .append("body", review[4])
                    .append("containsSpoilers", review[5])
                    .append("published", true)
                    .append("isDemo", true)
                    .append("seedKey", seedKey)
                    .append("createdAt", reviewedAt)
                    .append("updatedAt", reviewedAt);
            try {
                mongoTemplate.insert(document, "reviews");
            } catch (DuplicateKeyException ex) {
                log.debug("Review {} was created concurrently", seedKey);
            }
        }
    }

    private void seedGenres() {
        String[][] genres = {
                {"Science Fiction", "science-fiction"}, {"Fantasy", "fantasy"}, {"Drama", "drama"},
                {"Romance", "romance"}, {"Adventure", "adventure"}, {"Thriller", "thriller"},
                {"Action", "action"}, {"Animation", "animation"}, {"Family", "family"}, {"Comedy", "comedy"}
        };
        for (int i = 0; i < genres.length; i++) {
            insertIfAbsent("genres", (long) i + 1, new Document("name", genres[i][0]).append("slug", genres[i][1]));
        }
    }

    private void seedPeople() {
        String[] authors = {"Frank Herbert", "Erin Morgenstern", "Madeline Miller", "Andy Weir",
                "Octavia E. Butler", "Jane Austen", "Louisa May Alcott", "Ted Chiang",
                "Philip K. Dick", "Jessica Bruder"};
        for (int i = 0; i < authors.length; i++) {
            insertIfAbsent("authors", (long) i + 1,
                    new Document("fullName", authors[i]).append("nationality", "American"));
        }
        String[] directors = {"Denis Villeneuve", "Greta Gerwig", "Joe Wright", "Chloe Zhao"};
        for (int i = 0; i < directors.length; i++) {
            insertIfAbsent("directors", (long) i + 1, new Document("fullName", directors[i])
                    .append("nationality", i == 0 ? "Canadian" : i == 3 ? "Chinese" : "American"));
        }
    }

    private void seedBooks() {
        Object[][] books = {
                {1L, "Dune", "Book One in the Dune Chronicles", 1965, "A mythic desert epic of power, prophecy, and survival on Arrakis.", "/media/books/dune.jpg", "Chilton Books", 412, List.of(1L), List.of(1L, 5L)},
                {2L, "The Night Circus", null, 2011, "A magical circus opens only at night, binding two young illusionists.", "/media/books/night-circus.jpg", "Doubleday", 387, List.of(2L), List.of(2L, 4L)},
                {3L, "Circe", null, 2018, "A witch exile becomes a story of agency, myth, and transformation.", "/media/books/circe.jpg", "Little, Brown", 393, List.of(3L), List.of(2L, 3L)},
                {4L, "Project Hail Mary", null, 2021, "A lone astronaut wakes with amnesia and a mission to save Earth.", "/media/books/project-hail-mary.jpg", "Ballantine Books", 476, List.of(4L), List.of(1L, 5L)},
                {5L, "Kindred", null, 1979, "A woman is pulled through time into the brutal past that shaped her.", "/media/books/kindred.jpg", "Doubleday", 264, List.of(5L), List.of(1L, 3L)},
                {6L, "Pride and Prejudice", null, 1813, "Wit, misunderstanding, and romance among the Bennet sisters.", "/media/books/pride-and-prejudice.jpg", "T. Egerton", 279, List.of(6L), List.of(3L, 4L)},
                {7L, "Little Women", null, 1868, "The March sisters come of age amid love, ambition, and wartime America.", "/media/books/little-women.jpg", "Roberts Brothers", 759, List.of(7L), List.of(3L, 9L)},
                {8L, "Stories of Your Life and Others", null, 2002, "Speculative stories including Story of Your Life, the basis for Arrival.", "/media/books/dune.jpg", "Tor Books", 281, List.of(8L), List.of(1L, 3L)},
                {9L, "Do Androids Dream of Electric Sheep?", null, 1968, "A bounty hunter tracks androids in a ruined future.", "/media/books/dune.jpg", "Doubleday", 210, List.of(9L), List.of(1L, 6L)},
                {10L, "Nomadland", "Surviving America in the Twenty-First Century", 2017, "Reportage on Americans living on the road after the Great Recession.", "/media/books/dune.jpg", "W. W. Norton", 273, List.of(10L), List.of(3L)}
        };
        for (Object[] book : books) {
            insertIfAbsent("books", book[0], new Document("title", book[1]).append("subtitle", book[2])
                    .append("publicationYear", book[3]).append("synopsis", book[4]).append("coverImageUrl", book[5])
                    .append("publisher", book[6]).append("pageCount", book[7]).append("authorIds", book[8])
                    .append("genreIds", book[9]));
        }
    }

    private void seedMovies() {
        Object[][] movies = {
                {1L, "Dune: Part Two", "Dune: Part Two", 2024, "Paul Atreides joins the Fremen.", "/media/movies/dune-part-two.jpg", 166, List.of(1L), List.of(1L, 5L)},
                {2L, "Arrival", "Arrival", 2016, "A linguist decodes an alien language.", "/media/movies/arrival.jpg", 116, List.of(1L), List.of(1L, 3L)},
                {3L, "Blade Runner 2049", "Blade Runner 2049", 2017, "A blade runner uncovers a secret.", "/media/movies/blade-runner-2049.jpg", 164, List.of(1L), List.of(1L, 6L)},
                {4L, "Pride & Prejudice", "Pride & Prejudice", 2005, "A luminous adaptation of Austen's classic.", "/media/movies/pride-and-prejudice.jpg", 129, List.of(3L), List.of(3L, 4L)},
                {5L, "Little Women", "Little Women", 2019, "The March sisters chase art, love, and independence.", "/media/movies/little-women.jpg", 135, List.of(2L), List.of(3L, 9L)},
                {6L, "Nomadland", "Nomadland", 2020, "A woman reinvents home among the open roads.", "/media/movies/nomadland.jpg", 107, List.of(4L), List.of(3L)}
        };
        for (Object[] movie : movies) {
            insertIfAbsent("movies", movie[0], new Document("title", movie[1]).append("originalTitle", movie[2])
                    .append("releaseYear", movie[3]).append("synopsis", movie[4]).append("posterImageUrl", movie[5])
                    .append("runtimeMinutes", movie[6]).append("directorIds", movie[7]).append("genreIds", movie[8]));
        }
    }

    /** Atomic upsert that only writes when the document does not exist yet. */
    private void insertIfAbsent(String collection, Object id, Document fields) {
        Update update = new Update();
        fields.forEach(update::setOnInsert);
        mongoTemplate.upsert(byId(id), update, collection);
    }

    private static Query byId(Object id) {
        return new Query(Criteria.where("_id").is(id));
    }
}
