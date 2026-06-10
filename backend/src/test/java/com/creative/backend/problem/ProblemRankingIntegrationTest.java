package com.creative.backend.problem;

import com.creative.backend.domain.SysProblem;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.domain.SysUser;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.mapper.SysProblemScoreMapper;
import com.creative.backend.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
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

    @Autowired
    private SysProblemScoreMapper scoreMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Test
    void dailyProblemIsGeneratedOnceAndReusedForTheSameDate() throws Exception {
        String firstResponse = mockMvc.perform(get("/problem/daily"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.date").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.customId").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long firstProblemId = objectMapper.readTree(firstResponse).path("data").path("id").asLong();

        createProblem("daily-extra", "新增题目", 3);

        mockMvc.perform(get("/problem/daily"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(firstProblemId));
    }

    @Test
    void dailyRankingUsesFirstFullScoreForTodayDailyProblem() throws Exception {
        String dailyResponse = mockMvc.perform(get("/problem/daily"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long dailyProblemId = objectMapper.readTree(dailyResponse).path("data").path("id").asLong();

        register("daily_alice", "Alice12345", "Alice");
        register("daily_bob", "Bob12345", "Bob");
        String aliceToken = login("daily_alice", "Alice12345");
        String bobToken = login("daily_bob", "Bob12345");

        submitScore(aliceToken, dailyProblemId, 80, "未满分");
        submitScore(bobToken, dailyProblemId, 100, "先满分");
        Thread.sleep(Duration.ofMillis(10));
        submitScore(aliceToken, dailyProblemId, 100, "后满分");
        submitScore(aliceToken, dailyProblemId, 100, "重复满分");

        mockMvc.perform(get("/problem/daily/ranking?limit=8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].rank").value(1))
                .andExpect(jsonPath("$.data[0].username").value("daily_bob"))
                .andExpect(jsonPath("$.data[0].displayName").value("Bob"))
                .andExpect(jsonPath("$.data[0].completedAt").exists())
                .andExpect(jsonPath("$.data[1].rank").value(2))
                .andExpect(jsonPath("$.data[1].username").value("daily_alice"));
    }

    @Test
    void heatmapRequiresLoginAndAggregatesCurrentUserPracticeScores() throws Exception {
        mockMvc.perform(get("/problem/score/heatmap?days=7"))
                .andExpect(status().isUnauthorized());

        register("heat_user", "Heat12345", "Heat");
        String token = login("heat_user", "Heat12345");
        Long userId = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, "heat_user")
                .last("LIMIT 1"))
                .getId();

        insertScore(userId, 1L, 60, LocalDateTime.now().minusDays(2));
        insertScore(userId, 1L, 100, LocalDateTime.now());
        insertScore(userId, 1L, 90, LocalDateTime.now());

        String response = mockMvc.perform(get("/problem/score/heatmap?days=7")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.days.length()").value(7))
                .andExpect(jsonPath("$.data.totalSubmissions").value(3))
                .andExpect(jsonPath("$.data.activeDays").value(2))
                .andExpect(jsonPath("$.data.currentStreak").value(1))
                .andExpect(jsonPath("$.data.monthSubmissions").value(3))
                .andExpect(jsonPath("$.data.monthCompleted").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode today = findHeatmapDay(objectMapper.readTree(response), LocalDate.now());
        assertThat(today.path("submitCount").asInt()).isEqualTo(2);
        assertThat(today.path("completedCount").asInt()).isEqualTo(1);
    }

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

    private void insertScore(Long userId, Long problemId, Integer scoreValue, LocalDateTime submitTime) {
        SysProblemScore score = new SysProblemScore();
        score.setUserId(userId);
        score.setProblemId(problemId);
        score.setScore(scoreValue);
        score.setDetail("测试");
        score.setRawText("测试完成");
        score.setGmtCreate(submitTime);
        scoreMapper.insert(score);
    }

    private JsonNode findHeatmapDay(JsonNode response, LocalDate date) {
        for (JsonNode day : response.path("data").path("days")) {
            if (date.toString().equals(day.path("date").asText())) {
                return day;
            }
        }
        throw new AssertionError("heatmap day not found: " + date);
    }
}
