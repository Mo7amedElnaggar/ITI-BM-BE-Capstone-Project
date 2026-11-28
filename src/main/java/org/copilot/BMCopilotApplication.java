package org.copilot;

import org.copilot.common.CopilotProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CopilotProperties.class)
public class BMCopilotApplication {

    public static void main(String[] args) {
        SpringApplication.run(BMCopilotApplication.class, args);
    }
}
