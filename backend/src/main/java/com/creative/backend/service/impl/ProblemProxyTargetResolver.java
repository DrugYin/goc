package com.creative.backend.service.impl;

import java.net.URI;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ProblemProxyTargetResolver {

    private static final Set<String> ALLOWED_HOSTS = Set.of("frog.51goc.com", "www.51goc.com", "51goc.com");

    public URI resolveProblemUrl(String url) {
        if (!StringUtils.hasText(url)) {
            throw new IllegalArgumentException("题目地址不能为空");
        }
        URI uri = URI.create(url.trim());
        if (!isAllowed(uri)) {
            throw new IllegalArgumentException("不支持代理该题目地址");
        }
        return uri;
    }

    public URI resolveRemotePath(String path, String queryString) {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        String value = "https://frog.51goc.com" + normalizedPath;
        if (StringUtils.hasText(queryString)) {
            value += "?" + queryString;
        }
        return resolveProblemUrl(value);
    }

    private boolean isAllowed(URI uri) {
        String scheme = uri.getScheme();
        String host = uri.getHost();
        return ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
                && host != null
                && ALLOWED_HOSTS.contains(host.toLowerCase());
    }
}
