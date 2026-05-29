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
                <script>var draw="/static/gocWebNet/drawNet/drawNet.html?winName=Std";</script>
                """;

        String rewritten = rewriter.rewrite(html);

        assertThat(rewritten).contains("href=\"/api/problem/proxy/remote/static/yunxin/css/reset.css?version=20220102\"");
        assertThat(rewritten).contains("src=\"/api/problem/proxy/remote/static/gocWebNet/gocWebNet.html?winName=code_123_210\"");
        assertThat(rewritten).contains("url=\"/api/problem/proxy/remote/static/gocWebNet/judgeNetPrive.html?winName=210&ansCode=\"+code");
        assertThat(rewritten).contains("draw=\"/api/problem/proxy/remote/static/gocWebNet/drawNet/drawNet.html?winName=Std\"");
    }

    @Test
    void rewritesEscapedRootRelativeAssetsInObfuscatedJavascript() {
        String javascript = "var paths=[\"\\x2F\\x73\\x74\\x61\\x74\\x69\\x63\\x2F\\x67\\x6F\\x63\\x57\\x65\\x62\\x4E\\x65\\x74\\x2FdrawNet/drawNet.html?winName=Std\"];";

        String rewritten = rewriter.rewrite(javascript);

        assertThat(rewritten).contains("\"/api/problem/proxy/remote/static/\\x67\\x6F\\x63\\x57\\x65\\x62\\x4E\\x65\\x74\\x2FdrawNet/drawNet.html?winName=Std\"");
    }
}
