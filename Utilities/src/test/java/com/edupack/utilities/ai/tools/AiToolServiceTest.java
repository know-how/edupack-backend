package com.edupack.utilities.ai.tools;

import com.edupack.commons.exceptions.InvalidRequestException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;

class AiToolServiceTest {

    private final AiEntityRegistry registry = Mockito.mock(AiEntityRegistry.class);
    private final AiSystemCatalogService catalogService = Mockito.mock(AiSystemCatalogService.class);
    private final AiQueryService queryService = Mockito.mock(AiQueryService.class);
    private final AiToolService service = new AiToolService(registry, catalogService, queryService);

    @Test
    void metadataToolsAreAlwaysAvailable() {
        Mockito.when(registry.canReadAny(any())).thenReturn(false);

        assertThat(service.toolsFor(null))
                .extracting(AiToolDefinition::name)
                .containsExactly("list_modules", "describe_entity");
    }

    @Test
    void dataToolsAppearOnlyWithReadAccess() {
        Mockito.when(registry.canReadAny(any())).thenReturn(true);

        assertThat(service.toolsFor(null))
                .extracting(AiToolDefinition::name)
                .containsExactly("list_modules", "describe_entity", "query_records", "aggregate_records");
    }

    @Test
    void unknownToolIsRejected() {
        assertThatThrownBy(() -> service.invoke(new AiToolRequest("drop_everything", Map.of()), null))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void describeRequiresAnEntityArgument() {
        assertThatThrownBy(() -> service.invoke(new AiToolRequest("describe_entity", Map.of()), null))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void queryRecordsDelegatesToQueryService() {
        var authentication = new UsernamePasswordAuthenticationToken("user", "n/a");
        List<Map<String, Object>> rows = List.of(Map.of("id", 1));
        Mockito.when(queryService.query(eq("employees"), anyList(), anyList(), any(), eq(5), eq(authentication)))
                .thenReturn(rows);

        AiToolResult result = service.invoke(new AiToolRequest(
                "query_records", Map.of("entity", "employees", "limit", 5)), authentication);

        assertThat(result.success()).isTrue();
        assertThat(result.data()).isEqualTo(rows);
    }

    @Test
    void aggregateRequiresAnEntityArgument() {
        assertThatThrownBy(() -> service.invoke(new AiToolRequest("aggregate_records", Map.of()), null))
                .isInstanceOf(InvalidRequestException.class);
    }
}
