package com.creative.backend.problem;

import com.creative.backend.service.impl.ProblemProxyUrlRewriter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemProxyUrlRewriterTest {

    private final ProblemProxyUrlRewriter rewriter = new ProblemProxyUrlRewriter();

    @Test
    void rewritesRootRelativeAssetsToProxyRemotePath() {
        String html = """
                <link rel="stylesheet" href="/static/yunxin/css/reset.css?version=20220102">
                <iframe src="/static/gocWebNet/gocWebNet.html?winName=code_123_210"></iframe>
                <script>var url="/static/gocWebNet/judgeNetPrive.html?winName=210&ansCode="+code;</script>
                """;

        String rewritten = rewriter.rewrite(html);

        assertThat(rewritten).contains("href=\"/api/problem/proxy/remote/static/yunxin/css/reset.css?version=20220102\"");
        assertThat(rewritten).contains("src=\"/api/problem/proxy/remote/static/gocWebNet/gocWebNet.html?winName=code_123_210\"");
        assertThat(rewritten).contains("url=\"/api/problem/proxy/remote/static/gocWebNet/judgeNetPrive.html?winName=210&ansCode=\"+code");
    }
}
