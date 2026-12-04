package com.lusheng.daogou.platform.infra;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "daogou.infra.redis-enabled=true",
        "spring.data.redis.host=127.0.0.1",
        "spring.data.redis.port=16399",
        "spring.data.redis.connect-timeout=200ms",
        "spring.data.redis.timeout=200ms"
})
class RedisDegradedStartupIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void applicationStillStartsAndMarksDegradedWhenRedisIsUnreachable() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEGRADED"))
                .andExpect(jsonPath("$.components.application").value("UP"))
                .andExpect(jsonPath("$.components.database").value("UP"))
                .andExpect(jsonPath("$.components.redis").value("DOWN"));
    }
}
