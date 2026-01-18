package com.org.wf.api.configuration;

import com.org.wf.api.kafka.events.task.TaskAdded;
import com.org.wf.api.kafka.events.workflow.WorkflowCreated;
import com.org.wf.api.kafka.events.workflow.WorkflowStarted;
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
            addSchema(openApi, WorkflowCreated.class);
            addSchema(openApi, TaskAdded.class);
            addSchema(openApi, WorkflowStarted.class);
        };
    }

    private static void addSchema(OpenAPI openApi, Class<?> clazz) {
        Map<String, Schema> schemas = ModelConverters.getInstance().read(clazz);
        openApi.getComponents().getSchemas().putAll(schemas);
    }
}
