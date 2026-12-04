package com.lusheng.daogou;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 电商智能导购 Agent 启动入口。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
public class DaogouAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaogouAgentApplication.class, args);
    }
}
