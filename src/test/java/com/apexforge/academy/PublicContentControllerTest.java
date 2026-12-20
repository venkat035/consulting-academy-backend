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

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class PublicContentControllerTest {

  @Autowired
  private TestRestTemplate rest;

  @Test
  void getSettingsReturnsMap() {
    ResponseEntity<Map> resp = rest.getForEntity("/api/public/settings", Map.class);
    assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(resp.getBody()).isNotNull();
    assertThat(resp.getBody()).isInstanceOf(Map.class);
  }
}
