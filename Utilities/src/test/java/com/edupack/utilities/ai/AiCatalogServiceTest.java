package com.edupack.utilities.ai;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AiCatalogServiceTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final AiCatalogService service = new AiCatalogService(jdbcTemplate);

    @Test
    void createProviderPersistsNormalizedProviderInDatabase() {
        AiCatalogService.Provider expected = new AiCatalogService.Provider(
                "openai", "OpenAI", "OpenAI", "https://api.openai.com/v1", "Compatible API"
        );
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq("openai")
        )).thenReturn(0);
        when(jdbcTemplate.queryForObject(
                anyString(),
                any(RowMapper.class),
                eq("openai")
        )).thenReturn(expected);

        AiCatalogService.Provider created = service.createProvider(
                new AiProviderRegistrationRequest(
                        " openai ",
                        " OpenAI ",
                        " OpenAI ",
                        " https://api.openai.com/v1/// ",
                        " Compatible API "
                )
        );

        assertThat(created).isEqualTo(expected);
        verify(jdbcTemplate).update(
                contains("INSERT INTO ai_providers"),
                eq("openai"),
                eq("OpenAI"),
                eq("OpenAI"),
                eq("https://api.openai.com/v1"),
                eq("Compatible API")
        );
    }

    @Test
    void createProviderRejectsInvalidBaseUrlWithoutWritingToDatabase() {
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq("private")
        )).thenReturn(0);

        assertThatThrownBy(() -> service.createProvider(
                new AiProviderRegistrationRequest(
                        "private", "Private", "", "https://user:password@example.com/v1", ""
                )
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("without credentials");

        verify(jdbcTemplate, never()).update(contains("INSERT INTO ai_providers"), any(), any(), any(), any(), any());
    }

    @Test
    void createModelPersistsModelCapabilities() {
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq("openai")
        )).thenReturn(1);
        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Integer.class),
                eq("openai"),
                eq("gpt-4o-mini")
        )).thenReturn(0);
        AiCatalogService.Model expected = new AiCatalogService.Model(
                "gpt-4o-mini", "GPT-4o mini", 128000, true, false, true, true, false
        );
        when(jdbcTemplate.queryForObject(
                anyString(),
                any(RowMapper.class),
                eq("openai"),
                eq("gpt-4o-mini")
        )).thenReturn(expected);

        AiCatalogService.Model created = service.createModel(
                "openai",
                new AiModelRegistrationRequest(
                        "gpt-4o-mini", "GPT-4o mini", 128000, true, false, true, true, false
                )
        );

        assertThat(created).isEqualTo(expected);
        verify(jdbcTemplate).update(
                contains("INSERT INTO ai_models"),
                eq("openai"),
                eq("gpt-4o-mini"),
                eq("GPT-4o mini"),
                eq(128000),
                eq(true),
                eq(false),
                eq(true),
                eq(true),
                eq(false)
        );
    }
}
