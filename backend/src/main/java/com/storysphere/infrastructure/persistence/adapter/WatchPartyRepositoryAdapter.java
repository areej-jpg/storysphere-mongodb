package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyAttendee;
import com.storysphere.domain.model.WatchPartyMessage;
import com.storysphere.domain.repository.WatchPartyRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class WatchPartyRepositoryAdapter implements WatchPartyRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    public WatchPartyRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids) {
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public List<WatchParty> findUpcoming(Instant now) {
        Query query = new Query(Criteria.where("startsAt").gte(now)).with(Sort.by("startsAt").ascending());
        return mongoTemplate.find(query, Document.class, "watch_parties").stream()
                .map(this::mapParty).toList();
    }

    @Override
    public Optional<WatchParty> findById(Long partyId) {
        Document party = mongoTemplate.findById(partyId, Document.class, "watch_parties");
        return party == null ? Optional.empty() : Optional.of(mapParty(party));
    }

    @Override
    public WatchParty create(String movieTitle, String description, Instant startsAt, Long hostUserId, String hostName) {
        Instant now = Instant.now();
        Document party = new Document("_id", ids.nextId("watch_parties"))
                .append("movieTitle", movieTitle)
                .append("description", description)
                .append("startsAt", startsAt)
                .append("hostUserId", hostUserId)
                .append("attendeeIds", List.of(hostUserId))
                .append("messages", List.of())
                .append("createdAt", now);
        mongoTemplate.save(party, "watch_parties");
        return mapParty(party);
    }

    @Override
    public void addAttendee(Long partyId, Long userId) {
        mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(partyId)),
                new Update().addToSet("attendeeIds", userId),
                "watch_parties"
        );
    }

    @Override
    public void removeAttendee(Long partyId, Long userId) {
        mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(partyId)),
                new Update().pull("attendeeIds", userId),
                "watch_parties"
        );
    }

    @Override
    public WatchPartyMessage addMessage(Long partyId, Long userId, String body) {
        Document user = mongoTemplate.findById(userId, Document.class, "users");
        String authorName = user == null ? "Unknown"
                : Optional.ofNullable(user.getString("displayName")).orElse(user.getString("username"));
        Instant now = Instant.now();
        Document message = new Document("_id", ids.nextId("watch_party_messages"))
                .append("userId", userId)
                .append("authorName", authorName)
                .append("body", body)
                .append("createdAt", now);
        // The attendee condition is part of the write, so a concurrent leave or cancel is respected.
        long matched = mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(partyId).and("attendeeIds").is(userId)),
                new Update().push("messages", message),
                "watch_parties"
        ).getMatchedCount();
        if (matched == 0) {
            if (!mongoTemplate.exists(new Query(Criteria.where("_id").is(partyId)), "watch_parties")) {
                throw new ResourceNotFoundException("Watch party not found: " + partyId);
            }
            throw new BusinessRuleViolationException("Join the watch party before posting a message");
        }
        return new WatchPartyMessage(message.getLong("_id"), userId, authorName, body, now);
    }

    @Override
    public void delete(Long partyId) {
        mongoTemplate.remove(new Query(Criteria.where("_id").is(partyId)), "watch_parties");
    }

    private WatchParty mapParty(Document party) {
        Long hostUserId = number(party.get("hostUserId"));
        Document host = mongoTemplate.findById(hostUserId, Document.class, "users");
        String hostName = host == null ? "Unknown"
                : Optional.ofNullable(host.getString("displayName")).orElse(host.getString("username"));
        List<WatchPartyAttendee> attendees = new ArrayList<>();
        for (Object value : list(party.get("attendeeIds"))) {
            Long userId = number(value);
            Document user = mongoTemplate.findById(userId, Document.class, "users");
            if (user != null) {
                attendees.add(new WatchPartyAttendee(userId,
                        Optional.ofNullable(user.getString("displayName")).orElse(user.getString("username"))));
            }
        }
        List<WatchPartyMessage> messages = new ArrayList<>();
        for (Object value : list(party.get("messages"))) {
            if (value instanceof Map<?, ?> message) {
                messages.add(new WatchPartyMessage(
                        number(message.get("_id")),
                        number(message.get("userId")),
                        string(message.get("authorName")),
                        string(message.get("body")),
                        toInstant(message.get("createdAt"))
                ));
            }
        }
        return new WatchParty(
                number(party.get("_id")),
                party.getString("movieTitle"),
                party.getString("description"),
                toInstant(party.get("startsAt")),
                hostUserId,
                hostName,
                List.copyOf(attendees),
                List.copyOf(messages),
                toInstant(party.get("createdAt"))
        );
    }

    private static List<?> list(Object value) {
        return value instanceof List<?> values ? values : List.of();
    }

    private static Long number(Object value) {
        return value instanceof Number number ? number.longValue() : null;
    }

    private static String string(Object value) {
        return value instanceof String text ? text : "";
    }

    private static Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof Date date) return date.toInstant();
        return null;
    }
}
