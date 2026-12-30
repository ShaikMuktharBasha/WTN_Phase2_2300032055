package edu.wtn.auth;


import org.junit.jupiter.api.Test;
import jakarta.servlet.http.Cookie;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.mockito.Mockito.*;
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
    @MockitoBean FacultyRegistrationClient faculty;
    @MockitoBean GoogleIdentity google;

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

    @Test void googleLinksAStudentOnlyWhenTheyConfirmTheirPortalPassword() throws Exception {
        var account=new Account();
        account.email="google-student@example.edu";
        account.passwordHash=new BCryptPasswordEncoder().encode("DemoPassword1!");
        account.role=Account.Role.STUDENT;
        account.active=true;
        accounts.save(account);

        when(google.enabled()).thenReturn(true);
        when(google.clientId()).thenReturn("test-client");
        var challenge=mvc.perform(post("/auth/google/challenge").header("X-Portal-Request","same-origin"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.clientId").value("test-client"))
            .andExpect(header().string("Set-Cookie",org.hamcrest.Matchers.containsString("HttpOnly"))).andReturn();
        String nonce=json.readTree(challenge.getResponse().getContentAsString()).get("nonce").asText();
        when(google.verify("student-credential",nonce)).thenReturn(new GoogleIdentity.Claims("student-subject",account.email,false));
        when(google.verify("admin-credential",nonce)).thenReturn(new GoogleIdentity.Claims("admin-subject","admin@example.edu",false));

        mvc.perform(post("/auth/google").contentType(MediaType.APPLICATION_JSON)
            .content("{\"credential\":\"student-credential\"}")).andExpect(status().isForbidden());
        mvc.perform(googleLogin(nonce,"admin-credential",null)).andExpect(status().isForbidden());
        mvc.perform(googleLogin(nonce,"student-credential",null)).andExpect(status().isAccepted());
        assertNull(accounts.findById(account.email).orElseThrow().googleSubject);
        mvc.perform(googleLogin(nonce,"student-credential","WrongPassword")).andExpect(status().isUnauthorized());
        var login=mvc.perform(googleLogin(nonce,"student-credential","DemoPassword1!"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("STUDENT")).andReturn();
        assertNotNull(login.getResponse().getCookie(edu.wtn.common.BusinessConfiguration.SESSION_COOKIE));
        assertEquals("student-subject",accounts.findById(account.email).orElseThrow().googleSubject);

        when(google.verify("student-credential",nonce)).thenReturn(new GoogleIdentity.Claims("student-subject","changed@example.edu",false));
        mvc.perform(googleLogin(nonce,"student-credential",null))
            .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(account.email));
    }


    @Test void newGoogleStudentGetsAnOnboardingSessionUntilTheirProfileIsSaved() throws Exception {
        String email="onboarding-student@gmail.com";
        String nonce="onboarding-nonce";
        when(google.verify("new-google-credential",nonce))
            .thenReturn(new GoogleIdentity.Claims("onboarding-subject",email,true));
        var login=mvc.perform(googleLogin(nonce,"new-google-credential",null))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("STUDENT"))
            .andExpect(jsonPath("$.profileRequired").value(true)).andReturn();
        assertFalse(accounts.findById(email).orElseThrow().active);
        verifyNoInteractions(students);

        var onboarding=login.getResponse().getCookie(edu.wtn.common.BusinessConfiguration.SESSION_COOKIE);
        assertNotNull(onboarding);
        mvc.perform(get("/auth/me").cookie(onboarding)).andExpect(status().isOk())
            .andExpect(jsonPath("$.profileRequired").value(true));
        mvc.perform(get("/students/me").cookie(onboarding)).andExpect(status().isForbidden());
        mvc.perform(googleLogin(nonce,"new-google-credential",null))
            .andExpect(jsonPath("$.profileRequired").value(true));

        var profile=json.createObjectNode().put("studentName","New Student").put("rollNumber","GGL-1001")
            .put("email","someone-else@gmail.com").put("gender","Prefer not to say").put("departmentId",1).put("semester",1);
        mvc.perform(post("/auth/google/profile").cookie(onboarding).header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(profile)))
            .andExpect(status().isForbidden());
        verifyNoInteractions(students);
        profile.put("email",email);
        var completed=mvc.perform(post("/auth/google/profile").cookie(onboarding).header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(profile)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.profileRequired").value(false)).andReturn();
        assertTrue(accounts.findById(email).orElseThrow().active);
        verify(students).register(eq(json.treeToValue(profile,edu.wtn.common.Contracts.Registration.class)));
        var session=completed.getResponse().getCookie(edu.wtn.common.BusinessConfiguration.SESSION_COOKIE);
        assertNotNull(session);
        mvc.perform(get("/auth/me").cookie(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$.profileRequired").value(false));
        mvc.perform(googleLogin(nonce,"new-google-credential",null))
            .andExpect(jsonPath("$.profileRequired").value(false));
    }

    @Test void googleVerificationRejectsMissingChallengeAndInvalidToken() {
        var identity=new GoogleIdentity("test-client");
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->identity.verify("invalid",null));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->identity.verify("invalid","challenge"));
    }


    @Test void staffSignupRequiresAnAdminIssuedSingleUseInvitation() throws Exception {
        var credentials=json.createObjectNode().put("email","admin@example.edu").put("password","DemoPassword1!");
        var admin=mvc.perform(post("/auth/login").header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(credentials)))
            .andExpect(status().isOk()).andReturn().getResponse().getCookie(edu.wtn.common.BusinessConfiguration.SESSION_COOKIE);
        assertNotNull(admin);

        String email="invited-faculty@example.edu";
        var request=json.createObjectNode().put("email",email).put("role","FACULTY");
        var create=post("/auth/staff-invitations").header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request));
        mvc.perform(create).andExpect(status().isUnauthorized());
        var invitation=mvc.perform(create.cookie(admin)).andExpect(status().isCreated()).andReturn();
        String code=json.readTree(invitation.getResponse().getContentAsString()).path("code").asText();

        var signup=request.deepCopy().put("code",code).put("password","DemoPassword1!");
        signup.putObject("facultyProfile").put("name","Invited Faculty").put("designation","Instructor").put("departmentId",1);
        signup.put("role","ADMIN");
        mvc.perform(staffSignup(signup)).andExpect(status().isForbidden());
        signup.put("role","FACULTY").put("email","wrong@example.edu");
        mvc.perform(staffSignup(signup)).andExpect(status().isForbidden());
        signup.put("email",email);
        mvc.perform(staffSignup(signup)).andExpect(status().isCreated());
        mvc.perform(staffSignup(signup)).andExpect(status().isForbidden());
        verify(faculty).register(new edu.wtn.common.Contracts.FacultyRegistration("Invited Faculty","Instructor",1,email));

        credentials.put("email",email);
        var login=mvc.perform(post("/auth/login").header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(credentials)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("FACULTY")).andReturn();
        var staff=login.getResponse().getCookie(edu.wtn.common.BusinessConfiguration.SESSION_COOKIE);
        mvc.perform(post("/auth/staff-invitations").cookie(staff).header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request)))
            .andExpect(status().isForbidden());

        String adminEmail="invited-admin@example.edu";
        request.put("email",adminEmail).put("role","ADMIN");
        var adminInvite=mvc.perform(post("/auth/staff-invitations").cookie(admin).header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request)))
            .andExpect(status().isCreated()).andReturn();
        String adminCode=json.readTree(adminInvite.getResponse().getContentAsString()).path("code").asText();
        var adminSignup=request.deepCopy().put("code",adminCode).put("password","DemoPassword1!");
        mvc.perform(staffSignup(adminSignup)).andExpect(status().isCreated());
        assertEquals(Account.Role.ADMIN,accounts.findById(adminEmail).orElseThrow().role);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder staffSignup(
        com.fasterxml.jackson.databind.JsonNode signup) throws Exception {
        return post("/auth/register/staff").header("X-Portal-Request","same-origin")
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(signup));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder googleLogin(
        String nonce,String credential,String password) throws Exception {
        var body=json.createObjectNode().put("credential",credential);
        if (password!=null) body.put("password",password);
        return post("/auth/google").header("X-Portal-Request","same-origin")
            .cookie(new Cookie("portal_google_nonce",nonce)).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(body));
    }
}
