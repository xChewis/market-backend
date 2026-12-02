package com.tecnm.merida.market.backend;

import com.jayway.jsonpath.JsonPath;
import com.tecnm.merida.market.backend.domain.Client;
import com.tecnm.merida.market.backend.domain.repository.ClientRepository;
import com.tecnm.merida.market.backend.domain.service.ClientService;
import com.tecnm.merida.market.backend.domain.service.ProductService;
import com.tecnm.merida.market.backend.web.controller.AuthController;
import com.tecnm.merida.market.backend.web.controller.ProductController;
import com.tecnm.merida.market.backend.web.security.JwtUtil;
import com.tecnm.merida.market.backend.web.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, ProductController.class})
@Import({SecurityConfig.class, JwtUtil.class, ClientService.class})
class ApplicationTests {

    private static final String EMAIL = "cliente@example.com";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @MockitoBean
    private ClientRepository clientRepository;

    @MockitoBean
    private ProductService productService;

    @BeforeEach
    void setUpClient() {
        Client client = new Client();
        client.setEmail(EMAIL);
        client.setPassword(passwordEncoder.encode("test-password"));
        given(clientRepository.getByEmail(EMAIL)).willReturn(Optional.of(client));
    }

    @Test
    void loginReturnsTokenForProtectedEndpoint() throws Exception {
        String response = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"cliente@example.com","password":"test-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(response, "$.token");
        assertTrue(jwtUtil.validateToken(token));
        assertEquals(EMAIL, jwtUtil.extractUsername(token));

        given(productService.getAll()).willReturn(List.of());
        mvc.perform(get("/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void loginRejectsIncorrectPassword() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"cliente@example.com","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsMissingOrInvalidToken() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/products").header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }
}
