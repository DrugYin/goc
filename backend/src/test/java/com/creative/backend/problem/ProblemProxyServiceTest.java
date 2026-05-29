package com.creative.backend.problem;

import com.creative.backend.service.impl.ProblemProxyService;
import com.creative.backend.service.impl.ProblemProxyTargetResolver;
import com.creative.backend.service.impl.ProblemProxyUrlRewriter;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemProxyServiceTest {

    @Test
    void fallsBackToOctetStreamForWildcardRemoteContentType() {
        ProblemProxyService service = new ProblemProxyService(null, new ProblemProxyTargetResolver(), new ProblemProxyUrlRewriter());

        MediaType contentType = service.sanitizeContentType(MediaType.parseMediaType("image/*;charset=UTF-8"));

        assertThat(contentType).isEqualTo(MediaType.APPLICATION_OCTET_STREAM);
    }
}
