package com.edupack;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the auth pipeline against the real Spring context and
 * PostgreSQL (Flyway V1-V6 + Hibernate validate + the full security filter chain):
 *
 * <ul>
 *   <li>valid / invalid / expired bearer-token handling on protected endpoints</li>
 *   <li>error-dispatch status passthrough (a controller 404/500 must surface as
 *       its real status, not as a masked 401 from the /error dispatch)</li>
 *   <li>refresh-token rotation with both text/plain and JSON request bodies, plus
 *       blacklist rejection (403) and invalid-token rejection (401)</li>
 * </ul>
 *
 * Requires a reachable PostgreSQL (default: {@code edupack_test} on localhost:5432,
 * override with DB_HOST/DB_PORT/DB_NAME) and no other instance of the app running
 * the Flyway migrations on that database. The admin user (admin / 10Mazero!) is
 * created by {@code UserDatabaseInitializer} during context startup, so no seed
 * script is required.
 */
@SpringBootTest(properties = {
        "spring.profiles.active=test",
        "spring.main.allow-circular-references=true",
        "jwt.secret=edupack-integration-test-secret-0123456789abcdef-very-long-256bit",
        "openai.api.key="
})
@AutoConfigureMockMvc
class AuthPipelineIntegrationTest {

    private static final String SECRET = "edupack-integration-test-secret-0123456789abcdef-very-long-256bit";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "10Mazero!";
    private static final String PROTECTED_URL = "/api/parameters/campuses";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private AuthTokens login() throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", USERNAME, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthTokens(json.get("jwtToken").asText(), json.get("refreshToken").asText());
    }

    /** Mints a JWT with the same secret the running filter uses, for expired-token tests. */
    private String mintToken(String subject, Instant issuedAt, Instant expiresAt) {
        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(issuedAt))
                .withExpiresAt(Date.from(expiresAt))
                .sign(Algorithm.HMAC256(SECRET));
    }

    private String expiredToken() {
        Instant now = Instant.now();
        return mintToken(USERNAME, now.minusSeconds(2 * 3600), now.minusSeconds(3600));
    }

    // ------------------------------------------------------------------
    // 1. Valid / invalid / expired token handling
    // ------------------------------------------------------------------

    @Test
    void login_returnsAccessAndRefreshTokens() throws Exception {
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", USERNAME, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void login_withWrongPassword_returns401JsonContract() throws Exception {
        // Bad credentials must surface as 401 with the same JSON error body the
        // refresh/invalidate endpoints produce — not a masked 500.
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", USERNAME, "password", "definitely-wrong"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                .andExpect(jsonPath("$.path").value("/auth/authenticate"));
    }

    @Test
    void login_withUnknownUser_returns401JsonContract() throws Exception {
        // The DaoAuthenticationProvider wraps unknown-user lookups in a
        // BadCredentialsException, so this must also be a clean 401 JSON body.
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", "no-such-user", "password", PASSWORD))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void login_withMissingBody_returns400JsonContract() throws Exception {
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or missing request body"));
    }

    @Test
    void login_withDisabledAccount_returns403JsonContract() throws Exception {
        // The User entity maps every status flag (isAccountNonLocked, ...) to the
        // `enabled` column, so disabling surfaces as an AccountStatusException →
        // 403 with the standard JSON error body. Admin is restored in finally so
        // later tests can still log in.
        User admin = userRepository.findByUsername(USERNAME).orElseThrow();
        admin.setEnabled(false);
        // Use the version-fresh instance returned by save() in both the request
        // and the finally-restore, or the optimistic-lock @Version check fails.
        admin = userRepository.save(admin);
        try {
            mockMvc.perform(post("/auth/authenticate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    java.util.Map.of("username", USERNAME, "password", PASSWORD))))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.error").value("Forbidden"))
                    .andExpect(jsonPath("$.message").value("User account is disabled"))
                    .andExpect(jsonPath("$.path").value("/auth/authenticate"));
        } finally {
            admin.setEnabled(true);
            userRepository.save(admin);
        }
    }

    @Test
    void validToken_allowsProtectedEndpoint() throws Exception {
        AuthTokens tokens = login();
        mockMvc.perform(get(PROTECTED_URL).header("Authorization", "Bearer " + tokens.access()))
                .andExpect(status().isOk());
    }

    @Test
    void garbageToken_rejectedOnProtectedEndpoint() throws Exception {
        mockMvc.perform(get(PROTECTED_URL).header("Authorization", "Bearer not.a.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredToken_rejectedOnProtectedEndpoint() throws Exception {
        mockMvc.perform(get(PROTECTED_URL).header("Authorization", "Bearer " + expiredToken()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingToken_rejectedOnProtectedEndpoint() throws Exception {
        mockMvc.perform(get(PROTECTED_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void garbageToken_onPublicEndpoint_passesThrough() throws Exception {
        // permitAll endpoints must not 401 because of a bad token.
        mockMvc.perform(get("/actuator/health").header("Authorization", "Bearer garbage"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // 2. Error-dispatch status passthrough
    // ------------------------------------------------------------------

    @Test
    void unknownRoute_withValidToken_returnsReal404Not401() throws Exception {
        AuthTokens tokens = login();
        // A controller/route 404 must surface as 404 — the /error dispatch must not
        // re-enter the chain anonymously and bounce it to the 401 entry point.
        mockMvc.perform(get("/api/v1/definitely-not-a-route-xyz")
                        .header("Authorization", "Bearer " + tokens.access()))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownRoute_withGarbageToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/definitely-not-a-route-xyz")
                        .header("Authorization", "Bearer garbage"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void throwingController_withValidToken_returnsReal500Not401() throws Exception {
        AuthTokens tokens = login();
        // A real server error thrown inside a controller handler must surface as
        // 500 — the servlet error dispatch to /error must not re-enter the security
        // chain anonymously and bounce it to the 401 entry point (the other leg of
        // the /error passthrough fix, alongside the 404 test above).
        mockMvc.perform(get("/api/v1/test/server-error")
                        .header("Authorization", "Bearer " + tokens.access()))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void throwingController_withGarbageToken_returns401() throws Exception {
        // The endpoint itself is protected: without a valid token the security
        // chain must reject it with 401 before the controller body ever runs.
        mockMvc.perform(get("/api/v1/test/server-error")
                        .header("Authorization", "Bearer garbage"))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------
    // 3. Refresh: text/plain, JSON, rotation, blacklist, invalid
    // ------------------------------------------------------------------

    @Test
    void refresh_withTextPlain_returnsRotatedTokens() throws Exception {
        AuthTokens tokens = login();

        MvcResult result = mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(tokens.refresh()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("jwtToken").asText()).isNotEqualTo(tokens.access());
        assertThat(json.get("refreshToken").asText()).isNotEqualTo(tokens.refresh());
    }

    @Test
    void refresh_withJsonBody_returnsRotatedTokens() throws Exception {
        AuthTokens tokens = login();

        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + tokens.refresh() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void refresh_withAlreadyBlacklistedToken_returns403Json() throws Exception {
        AuthTokens tokens = login();

        // First refresh succeeds and rotates/blacklists the presented token...
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(tokens.refresh()))
                .andExpect(status().isOk());

        // ...so presenting it again is forbidden with a JSON body, not a 500.
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(tokens.refresh()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value(
                        "Refresh token has been blacklisted. Please sign in again."));
    }

    @Test
    void refresh_withGarbageToken_returns401Json() throws Exception {
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("not.a.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid or expired refresh token"));
    }

    @Test
    void refresh_withGarbageJsonBody_returns401Json() throws Exception {
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"garbage\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void refresh_withEmptyJsonBody_returns400() throws Exception {
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("refreshToken is required"));
    }

    @Test
    void refresh_withMissingBody_returns400() throws Exception {
        mockMvc.perform(post("/auth/token/refresh")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    private record AuthTokens(String access, String refresh) {
    }

    // ------------------------------------------------------------------
    // Test-only controller: throws an Error (not an Exception) so the
    // @ControllerAdvice @ExceptionHandler(Exception.class) handlers do NOT
    // intercept it — it escapes to the servlet container and dispatches to
    // /error with a genuine 500, exercising the exact passthrough the
    // security /error permitAll fix protects.
    // ------------------------------------------------------------------

    @TestConfiguration
    static class ThrowingControllerConfig {

        @Bean
        ThrowingProbeController throwingProbeController() {
            return new ThrowingProbeController();
        }
    }

    @RestController
    static class ThrowingProbeController {

        @GetMapping("/api/v1/test/server-error")
        public String boom() {
            throw new Error("intentional test error: exercises the /error dispatch passthrough");
        }
    }
}
