package edu.wtn;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test void walksThroughCrud() throws Exception {
        var input = new StudentInput("Isha", "Computing", "isha@example.edu", 75);
        var response = mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(input))).andExpect(status().isCreated()).andReturn();
        long id = json.readTree(response.getResponse().getContentAsString()).get("studentId").asLong();
        mvc.perform(get("/students")).andExpect(status().isOk());
        mvc.perform(get("/students/{id}", id)).andExpect(jsonPath("$.studentName").value("Isha"));
        mvc.perform(put("/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(new StudentInput("Isha", "Engineering", "isha@example.edu", 91))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.marks").value(91));
        mvc.perform(delete("/students/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/students/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void rejectsInvalidMarks() throws Exception {
        mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(new StudentInput("Isha", "Computing", "isha@example.edu", 101))))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Marks must be between 0 and 100"));
    }

    @Test void readsSeededRelationshipsAndPagesStudents() throws Exception {
        mvc.perform(get("/students/page").param("department", "Computing").param("sort", "marks")
            .param("direction", "desc"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].address.city").value("Hyderabad"))
            .andExpect(jsonPath("$.content[0].courses[0].code").value("CS101"));
        mvc.perform(get("/students/achievers").param("department", "Computing").param("minimum", "80"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].departmentRecord.name").value("Computing"));
    }
}
