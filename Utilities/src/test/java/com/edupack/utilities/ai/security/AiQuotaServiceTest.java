package com.edupack.utilities.ai.security;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AiQuotaServiceTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final AiSecurityProperties properties = new AiSecurityProperties();
    private final AiQuotaService service = new AiQuotaService(jdbcTemplate, properties);

    private static UsernamePasswordAuthenticationToken user(String name, String... authorities) {
        return new UsernamePasswordAuthenticationToken(name, "n/a",
                List.of(authorities).stream().map(SimpleGrantedAuthority::new).toList());
    }

    @Test
    void unlimitedQuotaDoesNotQuery() {
        service.enforce(user("alice"));
        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void exceedingDailyRequestLimitIsRejected() {
        properties.setDailyRequestLimit(2);
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
                .thenReturn(2L);

        assertThatThrownBy(() -> service.enforce(user("alice")))
                .isInstanceOf(AiQuotaExceededException.class);
    }

    @Test
    void underLimitIsAllowed() {
        properties.setDailyRequestLimit(5);
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
                .thenReturn(1L);

        assertThatCode(() -> service.enforce(user("alice"))).doesNotThrowAnyException();
    }

    @Test
    void adminsAreExempt() {
        properties.setDailyRequestLimit(1);
        assertThatCode(() -> service.enforce(user("root", "ROLE_ADMIN"))).doesNotThrowAnyException();
        verifyNoInteractions(jdbcTemplate);
    }
}
