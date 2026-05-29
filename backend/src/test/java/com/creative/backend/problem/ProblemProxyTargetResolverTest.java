package com.creative.backend.problem;

import com.creative.backend.service.impl.ProblemProxyTargetResolver;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProblemProxyTargetResolverTest {

    private final ProblemProxyTargetResolver resolver = new ProblemProxyTargetResolver();

    @Test
    void acceptsOnlyAllowedGocHosts() {
        assertThat(resolver.resolveProblemUrl("https://frog.51goc.com/frog/publicBenefit/viewProgram/210?token="))
                .hasToString("https://frog.51goc.com/frog/publicBenefit/viewProgram/210?token=");

        assertThatThrownBy(() -> resolver.resolveProblemUrl("https://example.com/problems/001"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不支持代理");
    }

    @Test
    void rejectsNonHttpSchemes() {
        assertThatThrownBy(() -> resolver.resolveProblemUrl("javascript:alert(1)"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> resolver.resolveProblemUrl("file:///etc/passwd"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
