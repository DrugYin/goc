package com.creative.backend.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysUser;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.mapper.SysRoleMapper;
import com.creative.backend.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysProblemMapper problemMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void keepsProblemListPublicButRequiresAuthenticationForAdminApi() throws Exception {
        mockMvc.perform(get("/problem"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsProblemProxyPageToBeEmbeddedBySameOriginPracticePage() throws Exception {
        SysProblem problem = problemMapper.selectById(1L);
        problem.setUrl("https://frog.51goc.com/frog/publicBenefit/viewProgram/210?token=");
        problemMapper.updateById(problem);

        mockMvc.perform(get("/problem/proxy/view/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
    }

    @Test
    void registersUserAndLogsInWithTokens() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "alice",
                                  "password": "Alice12345",
                                  "nickname": "Alice"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "alice",
                                  "password": "Alice12345"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andExpect(jsonPath("$.data.refreshToken", notNullValue()))
                .andExpect(jsonPath("$.data.user.username").value("alice"))
                .andExpect(jsonPath("$.data.user.roles[0]").value("USER"));
    }

    @Test
    void currentUserCanUpdateProfileAndReadLatestEmail() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "profile_user",
                                  "password": "Profile12345",
                                  "nickname": "旧昵称",
                                  "email": "old@example.com"
                                }
                                """))
                .andExpect(status().isOk());
        String accessToken = login("profile_user", "Profile12345");

        mockMvc.perform(put("/auth/profile")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "新昵称",
                                  "email": "new@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("profile_user"))
                .andExpect(jsonPath("$.data.nickname").value("新昵称"))
                .andExpect(jsonPath("$.data.email").value("new@example.com"));

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("profile_user"))
                .andExpect(jsonPath("$.data.nickname").value("新昵称"))
                .andExpect(jsonPath("$.data.email").value("new@example.com"));
    }

    @Test
    void currentUserCanChangePasswordAndKeepCurrentRefreshToken() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "password_user",
                                  "password": "Password12345",
                                  "nickname": "Password User"
                                }
                                """))
                .andExpect(status().isOk());

        JsonNode currentSession = loginSession("password_user", "Password12345");
        JsonNode otherSession = loginSession("password_user", "Password12345");
        String currentAccessToken = currentSession.get("accessToken").asText();
        String currentRefreshToken = currentSession.get("refreshToken").asText();
        String otherRefreshToken = otherSession.get("refreshToken").asText();

        mockMvc.perform(put("/auth/password")
                        .header("Authorization", "Bearer " + currentAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "WrongPassword123",
                                  "newPassword": "Changed12345",
                                  "refreshToken": "%s"
                                }
                                """.formatted(currentRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));

        mockMvc.perform(put("/auth/password")
                        .header("Authorization", "Bearer " + currentAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "Password12345",
                                  "newPassword": "weak",
                                  "refreshToken": "%s"
                                }
                                """.formatted(currentRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));

        mockMvc.perform(put("/auth/password")
                        .header("Authorization", "Bearer " + currentAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "Password12345",
                                  "newPassword": "Changed12345",
                                  "refreshToken": "%s"
                                }
                                """.formatted(currentRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("password_user"))
                .andExpect(jsonPath("$.data.forcePasswordChange").value(false));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "password_user",
                                  "password": "Password12345"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "password_user",
                                  "password": "Changed12345"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken", notNullValue()));

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + currentAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.forcePasswordChange").value(false));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(currentRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(otherRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void refreshRotatesRefreshTokenAndReturnsLatestUserSession() throws Exception {
        JsonNode loginSession = loginSession("admin", "ChangeMe123");
        String oldRefreshToken = loginSession.get("refreshToken").asText();

        String refreshResponse = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(oldRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andExpect(jsonPath("$.data.refreshToken", notNullValue()))
                .andExpect(jsonPath("$.data.user.username").value("admin"))
                .andExpect(jsonPath("$.data.user.roles[0]").value("SUPER_ADMIN"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String newRefreshToken = objectMapper.readTree(refreshResponse).get("data").get("refreshToken").asText();
        org.junit.jupiter.api.Assertions.assertNotEquals(oldRefreshToken, newRefreshToken);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(oldRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        JsonNode loginSession = loginSession("admin", "ChangeMe123");
        String refreshToken = loginSession.get("refreshToken").asText();

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void adminTokenCanAccessAdminApi() throws Exception {
        String loginResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "ChangeMe123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String accessToken = loginResponse.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/admin/users")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
    }

    @Test
    void forbidsDeletingSelf() throws Exception {
        String loginResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "ChangeMe123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String accessToken = loginResponse.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(delete("/admin/users/1")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void adminCanManageUserRolesStatusAndPassword() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "managed_user",
                                  "password": "Managed12345",
                                  "nickname": "Managed"
                                }
                                """))
                .andExpect(status().isOk());
        SysUser managedUser = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, "managed_user"));
        SysRole superAdminRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, "SUPER_ADMIN"));
        String accessToken = adminAccessToken();

        mockMvc.perform(put("/admin/users/" + managedUser.getId() + "/roles")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roleIds": [%d]
                                }
                                """.formatted(superAdminRole.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(put("/admin/users/" + managedUser.getId() + "/status")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(put("/admin/users/" + managedUser.getId() + "/password")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "password": "Reset12345"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void adminCanCreateRouteAndAssignItToRole() throws Exception {
        String accessToken = adminAccessToken();
        SysRole userRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, "USER"));

        mockMvc.perform(post("/admin/routes")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "path": "/admin/custom",
                                  "name": "AdminCustom",
                                  "title": "自定义后台页",
                                  "component": "AdminDashboard",
                                  "icon": "Setting",
                                  "sortOrder": 99,
                                  "visible": true,
                                  "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(put("/admin/roles/" + userRole.getId() + "/routes")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "routeIds": [1]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void returnsLatestProblemScoreForCurrentUserAndProblem() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "score_user",
                                  "password": "Score12345",
                                  "nickname": "Score User"
                                }
                                """))
                .andExpect(status().isOk());
        String accessToken = login("score_user", "Score12345");

        mockMvc.perform(post("/problem/score")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problemId": 1,
                                  "score": 60,
                                  "detail": "首次提交",
                                  "rawText": "测试完成 60"
                                }
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/problem/score")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problemId": 1,
                                  "score": 90,
                                  "detail": "最近提交",
                                  "rawText": "测试完成 90"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/problem/score/latest/1")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(90))
                .andExpect(jsonPath("$.data.detail").value("最近提交"))
                .andExpect(jsonPath("$.data.rawText").value("测试完成 90"));
    }

    private String adminAccessToken() throws Exception {
        return login("admin", "ChangeMe123");
    }

    private String login(String username, String password) throws Exception {
        return loginSession(username, password).get("accessToken").asText();
    }

    private JsonNode loginSession(String username, String password) throws Exception {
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
        return objectMapper.readTree(loginResponse).get("data");
    }
}
