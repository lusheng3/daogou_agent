package com.lusheng.daogou.platform.web;

import com.lusheng.daogou.common.error.BusinessException;
import com.lusheng.daogou.common.error.ErrorCode;
import com.lusheng.daogou.platform.trace.TraceContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.ProbeController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    @RequestMapping("/api/v1/test-probe")
    static class ProbeController {

        record SamplePayload(@NotBlank(message = "query must not be blank") String query) {
        }

        @PostMapping("/validate")
        public String validate(@Valid @RequestBody SamplePayload payload) {
            return payload.query();
        }

        @GetMapping("/business-error")
        public String businessError() {
            throw new BusinessException(ErrorCode.OUT_OF_STOCK, "SKU 999_BLK_42 is out of stock");
        }

        @GetMapping("/crash")
        public String crash() {
            throw new IllegalStateException("SELECT secret_token FROM internal_table WHERE path='/etc/passwd'");
        }
    }

    @Test
    void reusesValidIncomingTraceIdOnSuccessAndError() throws Exception {
        String customTraceId = "client_trace_20261204_001";
        mockMvc.perform(get("/api/v1/health")
                        .header(TraceContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(jsonPath("$.traceId").value(customTraceId));

        mockMvc.perform(get("/api/v1/test-probe/business-error")
                        .header(TraceContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(status().isConflict())
                .andExpect(header().string(TraceContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(jsonPath("$.code").value("OUT_OF_STOCK"))
                .andExpect(jsonPath("$.traceId").value(customTraceId));
    }

    @Test
    void replacesInvalidIncomingTraceId() throws Exception {
        mockMvc.perform(get("/api/v1/health")
                        .header(TraceContext.TRACE_ID_HEADER, "bad!"))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceContext.TRACE_ID_HEADER, not("bad!")))
                .andExpect(jsonPath("$.traceId", not("bad!")));
    }

    @Test
    void returnsUnifiedValidationErrorWithFieldDetails() throws Exception {
        mockMvc.perform(post("/api/v1/test-probe/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(header().exists(TraceContext.TRACE_ID_HEADER))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details[0].field").value("query"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    void hidesInternalDetailsAndStackTraceOnUnhandled500() throws Exception {
        mockMvc.perform(get("/api/v1/test-probe/crash"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().exists(TraceContext.TRACE_ID_HEADER))
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(content().string(not(containsString("secret_token"))))
                .andExpect(content().string(not(containsString("/etc/passwd"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))));
    }
}
