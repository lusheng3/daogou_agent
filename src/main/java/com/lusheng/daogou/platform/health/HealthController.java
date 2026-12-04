package com.lusheng.daogou.platform.health;

import com.lusheng.daogou.platform.trace.TraceContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 应用存活与基础组件状态检查接口。
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final String applicationName;
    private final ObjectProvider<HealthEndpoint> healthEndpointProvider;

    public HealthController(
            @Value("${spring.application.name:daogou-agent}") String applicationName,
            ObjectProvider<HealthEndpoint> healthEndpointProvider
    ) {
        this.applicationName = applicationName;
        this.healthEndpointProvider = healthEndpointProvider;
    }

    @GetMapping
    public HealthResponse checkHealth() {
        Map<String, String> components = new LinkedHashMap<>();
        components.put("application", "UP");

        String overallStatus = "UP";
        HealthEndpoint endpoint = healthEndpointProvider.getIfAvailable();
        if (endpoint != null) {
            Status actuatorStatus = endpoint.health().getStatus();
            components.put("actuator", actuatorStatus.getCode());
            if (!Status.UP.equals(actuatorStatus)) {
                overallStatus = "DEGRADED";
            }
        }

        return new HealthResponse(
                overallStatus,
                applicationName,
                TraceContext.currentTraceId(),
                Instant.now(),
                components
        );
    }
}
