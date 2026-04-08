package com.creative.backend;

import com.creative.backend.client.CloudBaseClient;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void cloudBaseRequest() {
		CloudBaseClient cloudbase;
		try {
			cloudbase = new CloudBaseClient();
		} catch (IllegalStateException ex) {
			Assumptions.assumeTrue(false, ex.getMessage());
			return;
		}
		Map<String, Object> data = new HashMap<>();
		data.put("keyword", "李");

		JsonObject result = cloudbase.request("POST", "/v1/functions/searchStudents", data);

		if (result != null) {
			System.out.println("云函数调用结果: " + result);
		}
	}
}
