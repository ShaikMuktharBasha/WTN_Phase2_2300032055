package edu.wtn.student;


import edu.wtn.common.Contracts.DepartmentReference;
import edu.wtn.common.Outbox;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:studentapitest;MODE=MySQL","spring.datasource.username=sa","spring.datasource.password=",
    "eureka.client.enabled=false","spring.kafka.admin.auto-create=false",
    "portal.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
    "portal.internal.secret=temporary-integration-test-service-key"
})
@AutoConfigureMockMvc
class StudentApiTest {
    @Autowired MockMvc mvc;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper json;
    @MockitoBean CourseClient courses;
    @MockitoBean Outbox events;
    private static final String STUDENT="{\"studentName\":\"Ravi Singh\",\"rollNumber\":\"CS-1001\",\"email\":\"ravi@example.edu\",\"gender\":\"Male\",\"departmentId\":1,\"semester\":1}";

    @Test void crudOwnershipValidationAndDuplicates() throws Exception {
        when(courses.department(1)).thenReturn(new DepartmentReference(1,"Computing"));
        var admin=jwt().authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"));
        var student=jwt().jwt(token->token.subject("ravi@example.edu"))
            .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_STUDENT"));
        var visitor=jwt().jwt(token->token.subject("other@example.edu"))
            .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_STUDENT"));
        mvc.perform(get("/students")).andExpect(status().isUnauthorized());
        mvc.perform(get("/students").with(student)).andExpect(status().isForbidden());
        mvc.perform(post("/students").with(admin).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
        var created=mvc.perform(post("/students").with(admin).contentType(MediaType.APPLICATION_JSON).content(STUDENT))
            .andExpect(status().isCreated()).andReturn();
        long id=json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/students/"+id).with(visitor)).andExpect(status().isForbidden());
        mvc.perform(get("/students/"+id).with(student)).andExpect(jsonPath("$.email").value("ravi@example.edu"));
        mvc.perform(post("/students").with(admin).contentType(MediaType.APPLICATION_JSON).content(STUDENT))
            .andExpect(status().isConflict());
        mvc.perform(put("/students/"+id).with(admin).contentType(MediaType.APPLICATION_JSON).content(STUDENT.replace("Ravi Singh","Ravi Kumar")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.studentName").value("Ravi Kumar"));
        mvc.perform(delete("/students/"+id).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/students/"+id).with(admin)).andExpect(status().isNotFound());
        verify(events).enqueue("student-events","STUDENT_REGISTERED","ravi@example.edu",id,0,"Your student profile is ready.");
    }
}
