package com.edupack.utilities.ai.rag;

import com.edupack.utilities.ai.tools.AiEntityRegistry;
import com.edupack.utilities.ai.tools.AiToolAccessDeniedException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiDocumentAccessServiceTest {

    private final AiDocumentRepository repository = Mockito.mock(AiDocumentRepository.class);
    private final AiEntityRegistry registry = Mockito.mock(AiEntityRegistry.class);
    private final AiDocumentAccessService service = new AiDocumentAccessService(repository, registry);

    private static AiDocument document(String visibility, String module, String owner, String roles) {
        AiDocument document = new AiDocument();
        document.setVisibility(visibility);
        document.setModule(module);
        document.setCreatedBy(owner);
        document.setAllowedRoles(roles);
        return document;
    }

    private static UsernamePasswordAuthenticationToken user(String name, String... authorities) {
        return new UsernamePasswordAuthenticationToken(name, "n/a",
                List.of(authorities).stream().map(SimpleGrantedAuthority::new).toList());
    }

    @Test
    void ownerCanReadPrivateDocument() {
        assertThat(service.canRead(document("PRIVATE", null, "alice", ""), user("alice"))).isTrue();
    }

    @Test
    void otherUserCannotReadPrivateDocument() {
        assertThat(service.canRead(document("PRIVATE", null, "alice", ""), user("bob"))).isFalse();
    }

    @Test
    void adminCanReadAnything() {
        var admin = user("root", "ROLE_ADMIN");
        assertThat(service.canRead(document("PRIVATE", null, "alice", ""), admin)).isTrue();
    }

    @Test
    void moduleVisibilityRequiresModuleReadAuthority() {
        var hrUser = user("bob", "HR:GET:/v1/hr/all-departments");
        Mockito.when(registry.canRead("HR", hrUser)).thenReturn(true);
        assertThat(service.canRead(document("MODULE", "HR", "alice", ""), hrUser)).isTrue();

        var financeUser = user("carol", "FINANCIALCORE:GET:/v1/finance/budgets");
        assertThat(service.canRead(document("MODULE", "HR", "alice", ""), financeUser)).isFalse();
    }

    @Test
    void allowedRolesGrantAdditionalAccess() {
        var hrUser = user("bob", "HR:GET:/v1/hr/all-departments");
        assertThat(service.canRead(document("PRIVATE", null, "alice", "HR"), hrUser)).isTrue();
    }

    @Test
    void allVisibilityIsReadableByAnyAuthenticatedUser() {
        assertThat(service.canRead(document("ALL", null, "alice", ""), user("bob"))).isTrue();
    }

    @Test
    void manageRequiresOwnerOrAdmin() {
        AiDocument document = document("PRIVATE", null, "alice", "");
        assertThatThrownBy(() -> service.requireManage(document, user("bob")))
                .isInstanceOf(AiToolAccessDeniedException.class);
        service.requireManage(document, user("alice"));
        service.requireManage(document, user("root", "ROLE_ADMIN"));
    }
}
