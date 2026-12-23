package com.example.retry;

import io.micronaut.runtime.EmbeddedApplication;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@MicronautTest
class ApplicationStartupTest {

    @Inject
    EmbeddedApplication<?> application;

    @Test
    void applicationStarts() {
        Assertions.assertTrue(application.isRunning());
    }
}
