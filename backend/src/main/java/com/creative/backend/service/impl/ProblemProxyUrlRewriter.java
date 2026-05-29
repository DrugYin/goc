package com.creative.backend.service.impl;

import org.springframework.stereotype.Component;

@Component
public class ProblemProxyUrlRewriter {

    private static final String REMOTE_PREFIX = "/api/problem/proxy/remote";

    public String rewrite(String html) {
        if (html == null || html.isBlank()) {
            return html;
        }
        return html
                .replace("href=\"/static/", "href=\"" + REMOTE_PREFIX + "/static/")
                .replace("src=\"/static/", "src=\"" + REMOTE_PREFIX + "/static/")
                .replace("action=\"/static/", "action=\"" + REMOTE_PREFIX + "/static/")
                .replace("=\"/static/", "=\"" + REMOTE_PREFIX + "/static/")
                .replace("href='/static/", "href='" + REMOTE_PREFIX + "/static/")
                .replace("src='/static/", "src='" + REMOTE_PREFIX + "/static/")
                .replace("action='/static/", "action='" + REMOTE_PREFIX + "/static/")
                .replace("='/static/", "='" + REMOTE_PREFIX + "/static/")
                .replace("\"/static/", "\"" + REMOTE_PREFIX + "/static/")
                .replace("'/static/", "'" + REMOTE_PREFIX + "/static/")
                .replace("url=\"/static/", "url=\"" + REMOTE_PREFIX + "/static/")
                .replace("url='/static/", "url='" + REMOTE_PREFIX + "/static/")
                .replace("\\x2F\\x73\\x74\\x61\\x74\\x69\\x63\\x2F", REMOTE_PREFIX + "/static/")
                .replace("\\x2f\\x73\\x74\\x61\\x74\\x69\\x63\\x2f", REMOTE_PREFIX + "/static/")
                .replace("content : '/", "content : '" + REMOTE_PREFIX + "/")
                .replace("content: '/", "content: '" + REMOTE_PREFIX + "/")
                .replace("url : \"/", "url : \"" + REMOTE_PREFIX + "/")
                .replace("url: \"/", "url: \"" + REMOTE_PREFIX + "/");
    }
}
