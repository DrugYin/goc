package com.creative.backend.problem;

import com.creative.backend.domain.SysProblem;
import com.creative.backend.mapper.SysProblemMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProblemRankingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SysProblemMapper problemMapper;

    @Test
    void anonymousUsersCanViewRankingByDistinctCompletedProblems() throws Exception {
        Long secondProblemId = createProblem("rank-002", "第二题", 2);
        register("ranking_alice", "Alice12345", "Alice");
        register("ranking_bob", "Bob12345", "Bob");
        String aliceToken = login("ranking_alice", "Alice12345");
        String bobToken = login("ranking_bob", "Bob12345");

        submitScore(aliceToken, 1L, 100, "满分");
        submitScore(aliceToken, 1L, 100, "重复满分");
        submitScore(bobToken, 1L, 100, "满分");
        submitScore(bobToken, secondProblemId, 99, "差一分");
        submitScore(aliceToken, secondProblemId, 100, "第二题满分");

        mockMvc.perform(get("/problem/ranking?limit=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].rank").value(1))
                .andExpect(jsonPath("$.data[0].username").value("ranking_alice"))
                .andExpect(jsonPath("$.data[0].displayName").value("Alice"))
                .andExpect(jsonPath("$.data[0].completedCount").value(2))
                .andExpect(jsonPath("$.data[0].lastCompletedAt").exists())
                .andExpect(jsonPath("$.data[1].rank").value(2))
                .andExpect(jsonPath("$.data[1].username").value("ranking_bob"))
                .andExpect(jsonPath("$.data[1].completedCount").value(1));
    }

    @Test
    void usersWithSameCompletedCountAreRankedByEarlierLastCompletedTime() throws Exception {
        register("ranking_early", "Early12345", "Early");
        register("ranking_late", "Late12345", "Late");
        String earlyToken = login("ranking_early", "Early12345");
        String lateToken = login("ranking_late", "Late12345");

        submitScore(earlyToken, 1L, 100, "先完成");
        Thread.sleep(Duration.ofMillis(10));
        submitScore(lateToken, 1L, 100, "后完成");

        mockMvc.perform(get("/problem/ranking?limit=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].username").value("ranking_early"))
                .andExpect(jsonPath("$.data[0].completedCount").value(1))
                .andExpect(jsonPath("$.data[1].username").value("ranking_late"))
                .andExpect(jsonPath("$.data[1].completedCount").value(1));
    }

    private Long createProblem(String customId, String title, Integer difficulty) {
        SysProblem problem = new SysProblem();
        problem.setCustomId(customId);
        problem.setTitle(title);
        problem.setStatus(1);
        problem.setUrl("https://example.com/problems/" + customId);
        problem.setDifficulty(difficulty);
        problemMapper.insert(problem);
        return problem.getId();
    }

    private void register(String username, String password, String nickname) throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s",
                                  "nickname": "%s"
                                }
                                """.formatted(username, password, nickname)))
                .andExpect(status().isOk());
    }

    private String login(String username, String password) throws Exception {
        String loginResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(loginResponse).path("data").path("accessToken").asText();
    }

    private void submitScore(String accessToken, Long problemId, Integer score, String detail) throws Exception {
        mockMvc.perform(post("/problem/score")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problemId": %d,
                                  "score": %d,
                                  "detail": "%s",
                                  "rawText": "测试完成"
                                }
                                """.formatted(problemId, score, detail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
