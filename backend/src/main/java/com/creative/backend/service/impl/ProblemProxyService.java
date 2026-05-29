package com.creative.backend.service.impl;

import com.creative.backend.controller.problem.vo.ProblemUrlVO;
import com.creative.backend.service.SysProblemService;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class ProblemProxyService {

    private final SysProblemService problemService;
    private final ProblemProxyTargetResolver targetResolver;
    private final ProblemProxyUrlRewriter urlRewriter;
    private final RestClient restClient = RestClient.builder().build();

    public ResponseEntity<byte[]> proxyProblemPage(Long problemId) {
        ProblemUrlVO problemUrl = problemService.getProblemUrl(problemId);
        URI target = targetResolver.resolveProblemUrl(problemUrl.getUrl());
        return proxy(target, true);
    }

    public ResponseEntity<byte[]> proxyRemote(String path, String queryString) {
        URI target = targetResolver.resolveRemotePath(path, queryString);
        return proxy(target, shouldRewrite(path));
    }

    private ResponseEntity<byte[]> proxy(URI target, boolean rewriteHtml) {
        ResponseEntity<byte[]> response = restClient.get()
                .uri(target)
                .retrieve()
                .toEntity(byte[].class);

        HttpHeaders headers = new HttpHeaders();
        MediaType contentType = response.getHeaders().getContentType();
        byte[] body = response.getBody() == null ? new byte[0] : response.getBody();
        boolean rewriteBody = rewriteHtml && isTextResponse(contentType);
        if (rewriteBody) {
            body = urlRewriter.rewrite(new String(body, java.nio.charset.StandardCharsets.UTF_8))
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
        MediaType sanitizedContentType = sanitizeContentType(contentType);
        if (sanitizedContentType != null) {
            headers.setContentType(sanitizedContentType);
        }
        headers.setCacheControl("no-store");
        return new ResponseEntity<>(body, headers, response.getStatusCode());
    }

    private boolean shouldRewrite(String path) {
        String lowerPath = path == null ? "" : path.toLowerCase();
        return lowerPath.endsWith(".html") || lowerPath.endsWith(".htm") || lowerPath.endsWith(".js");
    }

    private boolean isTextResponse(MediaType contentType) {
        return contentType != null
                && (MediaType.TEXT_HTML.includes(contentType)
                || MediaType.APPLICATION_JSON.includes(contentType)
                || contentType.getSubtype().contains("javascript"));
    }

    public MediaType sanitizeContentType(MediaType contentType) {
        if (contentType == null) {
            return null;
        }
        if ("*".equals(contentType.getSubtype())) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        return contentType;
    }
}
