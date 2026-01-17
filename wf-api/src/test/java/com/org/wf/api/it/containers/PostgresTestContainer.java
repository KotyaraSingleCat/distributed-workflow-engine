package com.org.wf.api.it.containers;

import org.testcontainers.containers.PostgreSQLContainer;

public final class PostgresTestContainer {

    private static final PostgreSQLContainer<?> INSTANCE =
            new PostgreSQLContainer<>("postgres:18.1")
                    .withDatabaseName("wf")
                    .withUsername("wf")
                    .withPassword("wf");

    static {
        INSTANCE.start();
    }

    public static PostgreSQLContainer<?> getInstance() {
        return INSTANCE;
    }

    private PostgresTestContainer() {}
}


