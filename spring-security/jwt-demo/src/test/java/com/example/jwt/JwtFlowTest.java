package com.example.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.jwt.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class JwtFlowTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;

    @Test
    void noTokenIsRejected() throws Exception {
        mvc.perform(get("/api/hello")).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenWorks() throws Exception {
        mvc.perform(get("/api/admin/dashboard")
                .header("Authorization", "Bearer " + jwt.generateToken("admin")))
           .andExpect(status().isOk());
    }
}
