package com.gcu.security;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gcu.user.User;
import com.gcu.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests
{
    static final String ADMIN_PAGE = "/admin/users";
    static final String ADMIN_UPDATE = "/admin/users/1";
    static final String API = "/api/albums";
    static final String API_ONE = "/api/albums/1";

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    // test users only exist in the test database, no real credentials are used
    @BeforeEach
    void seed()
    {
        users.deleteAll();
        save("admin", "password", "ADMIN", true, false);
        save("bob", "bobpass", "USER", true, false);
        save("off", "offpass", "USER", false, false);
        save("temp", "temppass", "USER", true, true);
    }

    private void save(String name, String pw, String role, boolean enabled, boolean mustChange)
    {
        User u = new User();
        u.setUsername(name);
        u.setPassword(encoder.encode(pw));
        u.setRole(role);
        u.setEnabled(enabled);
        u.setPasswordChangeRequired(mustChange);
        users.save(u);
    }

    // true when the request got past security, the exact success code belongs to your controller
    private ResultMatcher passedSecurity()
    {
        return status().is(allOf(not(equalTo(401)), not(equalTo(403))));
    }

    private static final String JSON = "{}";

    // public routes

    @Test void landingPageIsPublic() throws Exception { mvc.perform(get("/")).andExpect(status().isOk()); }
    @Test void registerPageIsPublic() throws Exception { mvc.perform(get("/register")).andExpect(status().isOk()); }
    @Test void loginPageIsPublic() throws Exception { mvc.perform(get("/login")).andExpect(status().isOk()); }
    @Test void swaggerUiIsPublic() throws Exception { mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk()); }
    @Test void openApiDocsArePublic() throws Exception { mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()); }

    @Test
    void registrationSubmitIsPublicAndStoresBCryptUser() throws Exception
    {
        mvc.perform(post("/register").with(csrf())
                .param("username", "newbie").param("password", "secret1").param("confirmPassword", "secret1"))
            .andExpect(status().is3xxRedirection());

        User saved = users.findByUsername("newbie").orElseThrow();
        assertTrue(saved.getPassword().startsWith("$2"));
        assertTrue(encoder.matches("secret1", saved.getPassword()));
        assertEquals("USER", saved.getRole());
    }

    @Test
    void registrationIgnoresSubmittedRole() throws Exception
    {
        mvc.perform(post("/register").with(csrf())
                .param("username", "sneaky").param("password", "secret1").param("confirmPassword", "secret1")
                .param("role", "ADMIN"))
            .andExpect(status().is3xxRedirection());

        assertEquals("USER", users.findByUsername("sneaky").orElseThrow().getRole());
    }

    @Test
    void registrationRejectsDuplicateUsername() throws Exception
    {
        mvc.perform(post("/register").with(csrf())
                .param("username", "bob").param("password", "x").param("confirmPassword", "x"))
            .andExpect(status().isOk());
        assertEquals(4, users.count());
    }

    @Test
    void registrationRejectsMismatchedPasswords() throws Exception
    {
        mvc.perform(post("/register").with(csrf())
                .param("username", "mismatch").param("password", "a").param("confirmPassword", "b"))
            .andExpect(status().isOk());
        assertTrue(users.findByUsername("mismatch").isEmpty());
    }

    @Test
    void newlyRegisteredUserCanLogIn() throws Exception
    {
        mvc.perform(post("/register").with(csrf())
                .param("username", "fresh").param("password", "freshpass").param("confirmPassword", "freshpass"));
        mvc.perform(formLogin().user("fresh").password("freshpass")).andExpect(authenticated());
    }

    // authentication

    @Test void adminCanLogIn() throws Exception { mvc.perform(formLogin().user("admin").password("password")).andExpect(authenticated()); }
    @Test void userCanLogIn() throws Exception { mvc.perform(formLogin().user("bob").password("bobpass")).andExpect(authenticated()); }
    @Test void wrongPasswordFails() throws Exception { mvc.perform(formLogin().user("admin").password("nope")).andExpect(unauthenticated()); }
    @Test void unknownUserFails() throws Exception { mvc.perform(formLogin().user("ghost").password("password")).andExpect(unauthenticated()); }
    @Test void disabledAccountFails() throws Exception { mvc.perform(formLogin().user("off").password("offpass")).andExpect(unauthenticated()); }

    @Test
    void temporaryPasswordUserIsSentToPasswordChange() throws Exception
    {
        mvc.perform(formLogin().user("temp").password("temppass"))
            .andExpect(authenticated())
            .andExpect(redirectedUrl("/password/change"));
    }

    @Test
    void passwordsAreStoredAsBCrypt()
    {
        String stored = users.findByUsername("admin").orElseThrow().getPassword();
        assertTrue(stored.startsWith("$2"));
        assertTrue(encoder.matches("password", stored));
    }

    // user administration

    @Test
    void anonymousIsSentToLoginFromAdminPage() throws Exception
    {
        mvc.perform(get(ADMIN_PAGE).accept(MediaType.TEXT_HTML)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test void userCannotOpenAdminPage() throws Exception { mvc.perform(get(ADMIN_PAGE).with(httpBasic("bob", "bobpass"))).andExpect(status().isForbidden()); }
    @Test void adminCanOpenAdminPage() throws Exception { mvc.perform(get(ADMIN_PAGE).with(httpBasic("admin", "password"))).andExpect(status().isOk()); }

    @Test
    void userCannotSubmitAdminUpdate() throws Exception
    {
        mvc.perform(post(ADMIN_UPDATE).with(httpBasic("bob", "bobpass")).with(csrf())
                .param("role", "ADMIN").param("enabled", "true"))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanSubmitAdminUpdate() throws Exception
    {
        mvc.perform(post(ADMIN_UPDATE).with(httpBasic("admin", "password")).with(csrf())
                .param("role", "USER").param("enabled", "true"))
            .andExpect(passedSecurity());
    }

    // rest api

    @Test void anonymousGetIs401() throws Exception { mvc.perform(get(API)).andExpect(status().isUnauthorized()); }
    @Test void anonymousPostIs401() throws Exception { mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(status().isUnauthorized()); }
    @Test void badBasicCredentialsAre401() throws Exception { mvc.perform(get(API).with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized()); }

    @Test void userCanGet() throws Exception { mvc.perform(get(API).with(httpBasic("bob", "bobpass"))).andExpect(passedSecurity()); }
    @Test void userCannotPost() throws Exception { mvc.perform(post(API).with(httpBasic("bob", "bobpass")).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(status().isForbidden()); }
    @Test void userCannotPut() throws Exception { mvc.perform(put(API_ONE).with(httpBasic("bob", "bobpass")).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(status().isForbidden()); }
    @Test void userCannotPatch() throws Exception { mvc.perform(patch(API_ONE).with(httpBasic("bob", "bobpass")).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(status().isForbidden()); }
    @Test void userCannotDelete() throws Exception { mvc.perform(delete(API_ONE).with(httpBasic("bob", "bobpass"))).andExpect(status().isForbidden()); }

    @Test void adminCanGet() throws Exception { mvc.perform(get(API).with(httpBasic("admin", "password"))).andExpect(passedSecurity()); }
    @Test void adminCanPost() throws Exception { mvc.perform(post(API).with(httpBasic("admin", "password")).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(passedSecurity()); }
    @Test void adminCanPut() throws Exception { mvc.perform(put(API_ONE).with(httpBasic("admin", "password")).contentType(MediaType.APPLICATION_JSON).content(JSON)).andExpect(passedSecurity()); }
    @Test void adminCanDelete() throws Exception { mvc.perform(delete(API_ONE).with(httpBasic("admin", "password"))).andExpect(passedSecurity()); }
}
