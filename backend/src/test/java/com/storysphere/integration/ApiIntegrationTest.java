package com.storysphere.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiIntegrationTest extends MongoIntegrationTest {

    @Autowired private MockMvc mvc;

    /** Seeded reviews have no linked rating; this used to fail with HTTP 500. */
    @Test
    void detailPagesLoadWhenReviewsHaveNoRating() throws Exception {
        mvc.perform(get("/api/books/1")).andExpect(status().isOk());
        mvc.perform(get("/api/movies/1")).andExpect(status().isOk());
    }

    @Test
    void duplicateRegistrationReturnsConflict() throws Exception {
        String body = """
                {"username":"apiuser","email":"api@example.com","password":"password123"}
                """;
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }
}
