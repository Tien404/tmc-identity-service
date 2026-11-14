package com.tmc.identity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthenticatorTests {
    private Authenticator authenticator;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var employees = new DemoEmployeeRepository();
        authenticator = new Authenticator(employees);
        var codec = new TokenCodec();
        mvc = MockMvcBuilders.standaloneSetup(new IdentityController(authenticator,
            new QRCodeGenerator(employees, codec), new QRCodeValidator(employees, codec))).build();
    }

    @Test
    void checksPasswordAndRejectsUnknownOrInactiveEmployees() {
        assertTrue(authenticator.authenticate(1, "1").isPresent());
        assertTrue(authenticator.authenticate(1, "wrong").isEmpty());
        assertTrue(authenticator.authenticate(999, "1").isEmpty());
        assertTrue(authenticator.authenticate(3, "1").isEmpty());
    }

    @Test
    void requiresLoginForOwnQrAndInvalidatesSessionOnLogout() throws Exception {
        mvc.perform(post("/api/employees/1/qr")).andExpect(status().isUnauthorized());
        var oldSession = new MockHttpSession();
        var response = mvc.perform(post("/api/auth/login").session(oldSession)
            .contentType("application/json").content("{\"employeeId\":1,\"password\":\"1\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andExpect(header().string("Cache-Control", "no-store")).andReturn();
        assertTrue(oldSession.isInvalid());
        var session = (MockHttpSession) response.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/api/auth/session").session(session))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(post("/api/employees/1/qr").session(session))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
        mvc.perform(post("/api/employees/2/qr").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isOk());
        assertTrue(session.isInvalid());
        mvc.perform(get("/api/auth/session")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/employees")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsSessionForInactiveEmployee() throws Exception {
        var session = new MockHttpSession();
        session.setAttribute("employeeId", 3);
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isUnauthorized());
        assertTrue(session.isInvalid());
    }

    @Test
    void rejectsInvalidLoginAndCrossSiteRequests() throws Exception {
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"employeeId\":1,\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .header("Sec-Fetch-Site", "cross-site")
            .content("{\"employeeId\":1,\"password\":\"1\"}"))
            .andExpect(status().isForbidden());
    }
}
