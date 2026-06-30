package com.creative.backend.contest;

import com.creative.backend.domain.SysProblem;
import com.creative.backend.mapper.SysProblemMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContestFlowIntegrationTest {

    private static final ZoneId SHANGHAI_ZONE = ZoneId.of("Asia/Shanghai");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SysProblemMapper problemMapper;

    @Test
    void publicContestUsesLoggedInUsersAndRanksByProblemBestScores() throws Exception {
        Long secondProblemId = createProblem("002", "第二题", 2);
        String adminToken = adminAccessToken();
        Long contestId = createContest(adminToken, "PUBLIC",
                shanghaiNow().minusHours(1),
                shanghaiNow().plusHours(2),
                "公开练习赛",
                "公开用户参赛",
                1L, secondProblemId);

        register("alice_rank", "Alice12345", "Alice");
        register("bob_rank", "Bob12345", "Bob");
        String aliceToken = login("alice_rank", "Alice12345");
        String bobToken = login("bob_rank", "Bob12345");

        mockMvc.perform(post("/contests/" + contestId + "/join")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        mockMvc.perform(post("/contests/" + contestId + "/join")
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        submitUser(contestId, 1L, 80, "80分", aliceToken);
        submitUser(contestId, secondProblemId, 70, "70分", aliceToken);
        submitUser(contestId, 1L, 100, "满分", bobToken);
        submitUser(contestId, secondProblemId, 60, "60分", bobToken);

        mockMvc.perform(get("/contests/" + contestId + "/ranking")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].participantName").value("Bob"))
                .andExpect(jsonPath("$.data[0].totalScore").value(160))
                .andExpect(jsonPath("$.data[0].problemScores[0].score").value(100))
                .andExpect(jsonPath("$.data[0].problemScores[1].score").value(60))
                .andExpect(jsonPath("$.data[1].participantName").value("Alice"))
                .andExpect(jsonPath("$.data[1].totalScore").value(150));
    }

    @Test
    void accountContestImportsAccountsAndUsesContestTokenForSubmissions() throws Exception {
        String adminToken = adminAccessToken();
        Long contestId = createContest(adminToken, "ACCOUNT",
                shanghaiNow().minusHours(1),
                shanghaiNow().plusHours(2),
                "账号赛",
                "发放账号参赛",
                1L);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "accounts.csv",
                "text/csv",
                "姓名,年级,班级,账号,密码\n张三,六年级,一班,team001,Team001pass\n李四,五年级,二班,,\n"
                        .getBytes(StandardCharsets.UTF_8));

        String importResponse = mockMvc.perform(multipart("/admin/contests/" + contestId + "/accounts/import")
                        .file(file)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.imported").value(2))
                .andExpect(jsonPath("$.data.accounts[0].plainPassword").value("Team001pass"))
                .andExpect(jsonPath("$.data.accounts[1].username", notNullValue()))
                .andExpect(jsonPath("$.data.accounts[1].plainPassword", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long accountId = objectMapper.readTree(importResponse).path("data").path("accounts").get(0).path("id").asLong();
        String resetResponse = mockMvc.perform(put("/admin/contests/" + contestId + "/accounts/" + accountId + "/password")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.plainPassword", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String resetPassword = objectMapper.readTree(resetResponse).path("data").path("plainPassword").asText();

        String loginResponse = mockMvc.perform(post("/contests/" + contestId + "/account-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "team001",
                                  "password": "%s"
                                }
                                """.formatted(resetPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contestToken", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String contestToken = objectMapper.readTree(loginResponse).path("data").path("contestToken").asText();

        mockMvc.perform(post("/contests/" + contestId + "/submissions")
                        .header("X-GoC-Contest-Token", contestToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problemId": 1,
                                  "score": 100,
                                  "detail": "满分",
                                  "rawText": "测试完成"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        mockMvc.perform(post("/contests/" + contestId + "/submissions")
                        .header("X-GoC-Contest-Token", contestToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problemId": 1,
                                  "score": 80,
                                  "detail": "最近一次提交",
                                  "rawText": "测试完成 80"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/contests/" + contestId + "/submissions/latest/1")
                        .header("X-GoC-Contest-Token", contestToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(80))
                .andExpect(jsonPath("$.data.detail").value("最近一次提交"))
                .andExpect(jsonPath("$.data.rawText").value("测试完成 80"));

        mockMvc.perform(get("/contests/" + contestId + "/ranking")
                        .header("X-GoC-Contest-Token", contestToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].participantName").value("张三"))
                .andExpect(jsonPath("$.data[0].grade").value("六年级"))
                .andExpect(jsonPath("$.data[0].className").value("一班"))
                .andExpect(jsonPath("$.data[0].totalScore").value(100));
    }

    @Test
    void contestSubmissionsCanBeFilteredAndRankingIsPublic() throws Exception {
        Long secondProblemId = createProblem("filter-002", "筛选第二题", 2);
        String adminToken = adminAccessToken();
        Long contestId = createContest(adminToken, "ACCOUNT",
                shanghaiNow().minusHours(1),
                shanghaiNow().plusHours(2),
                "筛选账号赛",
                "筛选提交记录",
                1L, secondProblemId);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "filter-accounts.csv",
                "text/csv",
                "姓名,年级,班级,账号,密码\n张三,六年级,一班,filter_team_001,Team001pass\n李四,五年级,二班,filter_team_002,Team002pass\n"
                        .getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/admin/contests/" + contestId + "/accounts/import")
                        .file(file)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        String zhangToken = loginContestAccount(contestId, "filter_team_001", "Team001pass");
        String liToken = loginContestAccount(contestId, "filter_team_002", "Team002pass");
        submitContestAccount(contestId, 1L, 100, "满分", zhangToken);
        submitContestAccount(contestId, secondProblemId, 60, "部分通过", zhangToken);
        submitContestAccount(contestId, 1L, 90, "未满分", liToken);

        mockMvc.perform(get("/contests/" + contestId + "/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].participantName").value("张三"));

        mockMvc.perform(get("/contests/" + contestId + "/submissions")
                        .param("status", "accepted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].participantName").value("张三"))
                .andExpect(jsonPath("$.data[0].score").value(100));

        mockMvc.perform(get("/contests/" + contestId + "/submissions")
                        .param("status", "failed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/contests/" + contestId + "/submissions")
                        .param("problemId", secondProblemId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].problemId").value(secondProblemId));

        mockMvc.perform(get("/contests/" + contestId + "/submissions")
                        .param("userKeyword", "六年级"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].participantName").value("张三"));

        mockMvc.perform(get("/contests/" + contestId + "/submissions")
                        .param("userKeyword", "二班"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].participantName").value("李四"));
    }

    @Test
    void submissionsAfterContestEndDoNotAffectOfficialRanking() throws Exception {
        String adminToken = adminAccessToken();
        Long contestId = createContest(adminToken, "PUBLIC",
                shanghaiNow().minusHours(2),
                shanghaiNow().minusHours(1),
                "已结束比赛",
                "赛后可补交",
                1L);
        register("late_user", "Late12345", "Late User");
        String token = login("late_user", "Late12345");
        mockMvc.perform(post("/contests/" + contestId + "/join")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        submitUser(contestId, 1L, 100, "赛后满分", token);

        mockMvc.perform(get("/contests/" + contestId + "/ranking")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalScore").value(0))
                .andExpect(jsonPath("$.data[0].problemScores[0].score").value(0));
    }

    @Test
    void contestTimeJudgmentAndSubmitTimeUseShanghaiZoneWhenServerDefaultZoneDiffers() throws Exception {
        TimeZone originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            LocalDateTime beforeShanghai = LocalDateTime.now(SHANGHAI_ZONE);
            String adminToken = adminAccessToken();
            Long contestId = createContest(adminToken, "PUBLIC",
                    beforeShanghai.minusMinutes(5),
                    beforeShanghai.plusMinutes(30),
                    "上海时区赛",
                    "服务器时区不是上海时仍应按上海时间判断",
                    1L);
            register("shanghai_zone_user", "Shanghai12345", "Shanghai User");
            String token = login("shanghai_zone_user", "Shanghai12345");
            mockMvc.perform(post("/contests/" + contestId + "/join")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());

            submitUser(contestId, 1L, 100, "上海时间提交", token);

            String latestResponse = mockMvc.perform(get("/contests/" + contestId + "/submissions/latest/1")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.score").value(100))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            LocalDateTime submitTime = LocalDateTime.parse(
                    objectMapper.readTree(latestResponse).path("data").path("submitTime").asText());
            LocalDateTime afterShanghai = LocalDateTime.now(SHANGHAI_ZONE);
            assertFalse(submitTime.isBefore(beforeShanghai), "提交时间不应早于上海本地提交前时间");
            assertFalse(submitTime.isAfter(afterShanghai.plusSeconds(2)), "提交时间不应晚于上海本地提交后时间");
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }

    @Test
    void publicContestDetailMarksAlreadyJoinedUser() throws Exception {
        String adminToken = adminAccessToken();
        Long contestId = createContest(adminToken, "PUBLIC",
                shanghaiNow().minusHours(1),
                shanghaiNow().plusHours(2),
                "报名状态赛",
                "已报名状态应从服务端恢复",
                1L);
        register("joined_user", "Joined12345", "Joined User");
        String token = login("joined_user", "Joined12345");

        mockMvc.perform(get("/contests/" + contestId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.joined").value(false));

        mockMvc.perform(post("/contests/" + contestId + "/join")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/contests/" + contestId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.joined").value(true));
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

    private LocalDateTime shanghaiNow() {
        return LocalDateTime.now(SHANGHAI_ZONE);
    }

    private Long createContest(String adminToken, String type, LocalDateTime startTime, LocalDateTime endTime,
                               String title, String description, Long... problemIds) throws Exception {
        String problemIdJson = java.util.Arrays.stream(problemIds)
                .map(String::valueOf)
                .collect(java.util.stream.Collectors.joining(","));
        String response = mockMvc.perform(post("/admin/contests")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "%s",
                                  "type": "%s",
                                  "startTime": "%s",
                                  "endTime": "%s",
                                  "status": 1,
                                  "problemIds": [%s]
                                }
                                """.formatted(title, description, type, startTime, endTime, problemIdJson)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode data = objectMapper.readTree(response).path("data");
        return data.path("id").asLong();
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

    private String adminAccessToken() throws Exception {
        return login("admin", "ChangeMe123");
    }

    private String loginContestAccount(Long contestId, String username, String password) throws Exception {
        String loginResponse = mockMvc.perform(post("/contests/" + contestId + "/account-login")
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
        return objectMapper.readTree(loginResponse).path("data").path("contestToken").asText();
    }

    private void submitUser(Long contestId, Long problemId, Integer score, String detail, String accessToken) throws Exception {
        mockMvc.perform(post("/contests/" + contestId + "/submissions")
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

    private void submitContestAccount(Long contestId, Long problemId, Integer score, String detail, String contestToken) throws Exception {
        mockMvc.perform(post("/contests/" + contestId + "/submissions")
                        .header("X-GoC-Contest-Token", contestToken)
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
