package com.krikbuzz;

import com.krikbuzz.repository.*;
import com.krikbuzz.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class KrikbuzzApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired JwtService jwt;

    @Test void healthAndMatchEndpointsWork() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
        mvc.perform(get("/api/matches")).andExpect(status().isOk());
    }
    @Test void signupLoginAndJwtProtectedEndpointWork() throws Exception {
        String email="test"+System.currentTimeMillis()+"@example.com";
        mvc.perform(post("/api/auth/signup").contentType("application/json")
            .content("{\"name\":\"Test Fan\",\"email\":\""+email+"\",\"password\":\"password123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());
        mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\""+email+"\",\"password\":\"password123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.user.role").value("FAN"));
        mvc.perform(post("/api/matches/demo/chat").contentType("application/json")
            .content("{\"text\":\"Great shot!\"}")).andExpect(status().isForbidden());
    }
    @Test void historyAndLeaderboardEndpointsWork() throws Exception {
        mvc.perform(get("/api/matches/demo/balls").param("since","0"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.balls").isArray());
        mvc.perform(get("/api/matches/demo/leaderboard")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }
}
