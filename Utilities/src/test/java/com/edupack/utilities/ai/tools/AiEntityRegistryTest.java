package com.edupack.utilities.ai.tools;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AiEntityRegistryTest {

    private AiEntityRegistry registry() {
        return new AiEntityRegistry(new AiToolProperties());
    }

    @Test
    void authorityKeyNormalisesModuleNames() {
        assertThat(AiEntityRegistry.authorityKey("Human Resource")).isEqualTo("HUMAN_RESOURCE");
        assertThat(AiEntityRegistry.authorityKey("financialcore")).isEqualTo("FINANCIALCORE");
    }

    @Test
    void adminHasReadAccess() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertThat(registry().canRead("HR", authentication)).isTrue();
    }

    @Test
    void moduleGetterAuthorityGrantsRead() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "user", "n/a", List.of(new SimpleGrantedAuthority("HR:GET:/v1/hr/all-departments")));

        assertThat(registry().canRead("HR", authentication)).isTrue();
        assertThat(registry().canRead("FINANCIALCORE", authentication)).isFalse();
    }

    @Test
    void unauthenticatedCallerIsDenied() {
        assertThat(registry().canRead("HR", null)).isFalse();
        assertThat(registry().canReadAny(null)).isFalse();
    }

    @Test
    void sensitiveFieldNamesAreDetected() {
        var registry = registry();
        assertThat(registry.isSensitive("passwordHash")).isTrue();
        assertThat(registry.isSensitive("apiKey")).isTrue();
        assertThat(registry.isSensitive("firstName")).isFalse();
    }

    @Test
    void moduleFallsBackToGeneralForInfrastructurePackages() {
        assertThat(AiEntityRegistry.moduleFor(AiEntityRegistryTest.class)).isEqualTo("General");
    }
}
