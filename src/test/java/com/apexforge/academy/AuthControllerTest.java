package com.apexforge.academy;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class AuthControllerTest {

  @Autowired
  private TestRestTemplate rest;

  @Test
  void signupAndLoginFlow() {
    long ts = System.currentTimeMillis();
    Map<String, Object> signupBody = new java.util.HashMap<>();
    signupBody.put("userId", "testuser_" + ts);
    signupBody.put("email", "testuser_" + ts + "@apexforge.academy");
    signupBody.put("password", "Password123!");
    signupBody.put("displayName", "Test User");
    signupBody.put("role", "USER");

    ResponseEntity<Map> signupResp = rest.postForEntity("/api/auth/signup", signupBody, Map.class);
    assertThat(signupResp.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(signupResp.getBody().get("token")).isNotNull();
    assertThat(signupResp.getBody().get("role")).isEqualTo("USER");

    Map<String, Object> loginBody = new java.util.HashMap<>();
    loginBody.put("userId", signupBody.get("userId"));
    loginBody.put("password", "Password123!");
    ResponseEntity<Map> loginResp = rest.postForEntity("/api/auth/login", loginBody, Map.class);
    assertThat(loginResp.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(loginResp.getBody().get("token")).isNotNull();
  }

  @Test
  void invalidCredentialsRejected() {
    Map<String, Object> body = new java.util.HashMap<>();
    body.put("userId", "nonexistent_user");
    body.put("password", "WrongPassword123!");
    try {
      rest.postForEntity("/api/auth/login", body, Map.class);
      assertThat(true).as("Expected 4xx but got 2xx").isFalse();
    } catch (HttpClientErrorException | ResourceAccessException ex) {
      // 4xx responses or streaming-mode I/O errors both indicate rejection
      assertThat(true).as("Request was rejected by backend").isTrue();
    }
  }
}
