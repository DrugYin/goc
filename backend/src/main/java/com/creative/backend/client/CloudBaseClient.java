package com.creative.backend.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Getter
public class CloudBaseClient {
    private final String envId;
    private final String accessToken;
    private final String baseUrl;
    private final OkHttpClient client;
    private final Gson gson;
    private final Map<String, String> defaultHeaders;


    public CloudBaseClient() {
        Dotenv dotenv = Dotenv.configure()
                .directory(".")
                .filename(".env")
                .ignoreIfMissing()
                .load();

        this.envId = getConfigValue(dotenv, "CLOUDBASE_ENV_ID");
        this.accessToken = getConfigValue(dotenv, "CLOUDBASE_ACCESS_TOKEN");
        this.baseUrl = resolveBaseUrl(dotenv, envId);

        validateRequiredConfig();

        log.info("CloudBase 客户端初始化完成, envId: {}, baseUrl: {}", envId, baseUrl);
        this.client = new OkHttpClient();
        this.gson = new Gson();

        this.defaultHeaders = new HashMap<>();
        this.defaultHeaders.put("Content-Type", "application/json");
        this.defaultHeaders.put("Accept", "application/json");
        this.defaultHeaders.put("Authorization", "Bearer " + accessToken);
    }

    private static String getConfigValue(Dotenv dotenv, String key) {
        String systemValue = System.getenv(key);
        if (hasText(systemValue)) {
            return systemValue.trim();
        }

        String propertyValue = System.getProperty(key);
        if (hasText(propertyValue)) {
            return propertyValue.trim();
        }

        String dotenvValue = dotenv.get(key);
        if (hasText(dotenvValue)) {
            return dotenvValue.trim();
        }

        return null;
    }

    private static String resolveBaseUrl(Dotenv dotenv, String envId) {
        String configuredBaseUrl = getConfigValue(dotenv, "CLOUDBASE_BASE_URL");
        if (hasText(configuredBaseUrl)) {
            return configuredBaseUrl;
        }

        if (!hasText(envId)) {
            return null;
        }

        return "https://" + envId + ".api.tcloudbasegateway.com";
    }

    private void validateRequiredConfig() {
        if (!hasText(envId)) {
            throw new IllegalStateException("缺少 CLOUDBASE_ENV_ID，请通过运行环境变量或 backend/.env 提供");
        }

        if (!hasText(accessToken)) {
            throw new IllegalStateException("缺少 CLOUDBASE_ACCESS_TOKEN，请通过运行环境变量或 backend/.env 提供");
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * 统一的HTTP请求方法
     *
     * @param method 请求方法 (GET, POST, PUT, PATCH, DELETE)
     * @param path API路径 (如 /v1/rdb/rest/table_name)
     * @param body 请求体 (可选)
     * @param customHeaders 自定义请求头 (可选)
     * @return 响应数据或null
     */
    public JsonObject request(String method, String path, Object body, Map<String, String> customHeaders) {
        try {
            String url = baseUrl + path;

            // 构建请求头
            Headers.Builder headersBuilder = new Headers.Builder();
            defaultHeaders.forEach(headersBuilder::add);
            if (customHeaders != null) {
                customHeaders.forEach(headersBuilder::add);
            }

            // 构建请求体
            RequestBody requestBody = null;
            if (body != null) {
                String jsonBody = gson.toJson(body);
                requestBody = RequestBody.create(jsonBody, MediaType.parse("application/json"));
            } else if (method.equals("POST") || method.equals("PUT") || method.equals("PATCH")) {
                requestBody = RequestBody.create("", MediaType.parse("application/json"));
            }

            // 构建请求
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .headers(headersBuilder.build())
                    .method(method, requestBody);

            // 发送请求
            try (Response response = client.newCall(requestBuilder.build()).execute()) {
                if (!response.isSuccessful()) {
                    log.error("CloudBase 请求失败: {} {}", response.code(), response.message());
                    return null;
                }

                // 如果响应为空，返回成功标识
                ResponseBody responseBodyObj = response.body();
                if (responseBodyObj == null) {
                    JsonObject result = new JsonObject();
                    result.addProperty("success", true);
                    return result;
                }

                String responseBody = responseBodyObj.string();
                if (responseBody == null || responseBody.isEmpty()) {
                    JsonObject result = new JsonObject();
                    result.addProperty("success", true);
                    return result;
                }

                return gson.fromJson(responseBody, JsonObject.class);
            }
        } catch (IOException e) {
            log.error("CloudBase 请求异常: {}", e.getMessage(), e);
            return null;
        }
    }

    public JsonObject request(String method, String path, Object body) {
        return request(method, path, body, null);
    }

    public JsonObject request(String method, String path) {
        return request(method, path, null, null);
    }
}
