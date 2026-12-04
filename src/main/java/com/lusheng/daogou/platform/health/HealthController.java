package com.lusheng.daogou.platform.health;

import com.lusheng.daogou.platform.trace.TraceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 应用存活与基础组件（数据库、可选缓存）状态检查接口。
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final String applicationName;
    private final boolean redisEnabled;
    private final ObjectProvider<JdbcTemplate> jdbcTemplateProvider;
    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;

    public HealthController(
            @Value("${spring.application.name:daogou-agent}") String applicationName,
            @Value("${daogou.infra.redis-enabled:false}") boolean redisEnabled,
            ObjectProvider<JdbcTemplate> jdbcTemplateProvider,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider
    ) {
        this.applicationName = applicationName;
        this.redisEnabled = redisEnabled;
        this.jdbcTemplateProvider = jdbcTemplateProvider;
        this.redisTemplateProvider = redisTemplateProvider;
    }

    @GetMapping
    public HealthResponse checkHealth() {
        Map<String, String> components = new LinkedHashMap<>();
        components.put("application", "UP");

        boolean degraded = false;

        JdbcTemplate jdbcTemplate = jdbcTemplateProvider.getIfAvailable();
        if (jdbcTemplate != null) {
            try {
                Integer probe = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
                components.put("database", probe != null && probe == 1 ? "UP" : "DOWN");
            } catch (Exception ex) {
                log.warn("Database health probe failed: {}", ex.getMessage());
                components.put("database", "DOWN");
                degraded = true;
            }
        }

        if (redisEnabled) {
            StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
            if (redisTemplate == null) {
                components.put("redis", "DOWN");
                degraded = true;
            } else {
                try {
                    String pong = redisTemplate.execute((RedisConnection connection) -> connection.ping());
                    components.put("redis", pong != null ? "UP" : "DOWN");
                } catch (Exception ex) {
                    log.warn("Redis health probe failed: {}", ex.getMessage());
                    components.put("redis", "DOWN");
                    degraded = true;
                }
            }
        } else {
            components.put("redis", "DISABLED");
        }

        return new HealthResponse(
                degraded ? "DEGRADED" : "UP",
                applicationName,
                TraceContext.currentTraceId(),
                Instant.now(),
                components
        );
    }
}
