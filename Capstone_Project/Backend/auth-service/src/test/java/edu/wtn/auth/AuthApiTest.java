package edu.wtn.auth;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import edu.wtn.common.Outbox;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
  "spring.datasource.url=jdbc:h2:mem:authapitest;MODE=MySQL","spring.datasource.username=sa","spring.datasource.password=",
  "eureka.client.enabled=false","spring.kafka.admin.auto-create=false",
  "portal.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
  "portal.internal.secret=temporary-integration-test-service-key",
  "DEMO_ADMIN_EMAIL=admin@example.edu","DEMO_PASSWORD=DemoPassword1!"
})
@AutoConfigureMockMvc
class AuthApiTest {
    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper json;
    @MockitoBean Outbox outbox;
    @MockitoBean StudentClient students;

    @Test void issuesValidatedJwtAndProtectsPublicRegistrationRole() throws Exception {
        String credentials="{\"email\":\"admin@example.edu\",\"password\":\"DemoPassword1!\"}";
        var login=mvc.perform(post("/auth/login").header("X-Portal-Request","same-origin").header("X-Portal-Client","cli")
            .contentType(MediaType.APPLICATION_JSON).content(credentials))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN")).andReturn();
        String token=json.readTree(login.getResponse().getContentAsString()).get("token").asText();
        assertTrue(accounts.findById("admin@example.edu").orElseThrow().passwordHash.startsWith("$2a$"));
        mvc.perform(get("/auth/me").header("Authorization","Bearer "+token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("admin@example.edu"));
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(credentials))
            .andExpect(status().isForbidden());
        mvc.perform(post("/auth/login").header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(credentials.replace("DemoPassword1!","WrongPassword")))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/register").header("X-Portal-Request","same-origin").contentType(MediaType.APPLICATION_JSON)
            .content("{\"profile\":{},\"password\":\"DemoPassword1!\",\"role\":\"ADMIN\"}")).andExpect(status().isBadRequest());
    }
}
