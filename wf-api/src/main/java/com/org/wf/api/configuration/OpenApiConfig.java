package com.org.wf.api.configuration;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer kafkaEventsOpenApi() {
        return openApi -> {
            addSchema(openApi, com.org.wf.api.kafka.events.WorkflowCreated.class);
            addSchema(openApi, com.org.wf.api.kafka.events.TaskAdded.class);
            addSchema(openApi, com.org.wf.api.kafka.events.WorkflowStarted.class);
        };
    }

    private static void addSchema(OpenAPI openApi, Class<?> clazz) {
        Map<String, Schema> schemas = ModelConverters.getInstance().read(clazz);
        openApi.getComponents().getSchemas().putAll(schemas);
    }
}
