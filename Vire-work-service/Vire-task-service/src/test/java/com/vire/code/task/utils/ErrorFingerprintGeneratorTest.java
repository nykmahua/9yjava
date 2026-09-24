package com.vire.code.task.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorFingerprintGeneratorTest {

    @Test
    void shouldGenerateStableSha256Fingerprint() {
        String first = ErrorFingerprintGenerator.generate(
                "task-service", "10002", "java.lang.IllegalStateException", "任务分发失败");
        String second = ErrorFingerprintGenerator.generate(
                "task-service", "10002", "java.lang.IllegalStateException", "任务分发失败");

        assertEquals(first, second);
        assertEquals(64, first.length());
        assertTrue(first.matches("[0-9a-f]{64}"));
    }

    @Test
    void shouldDistinguishDifferentErrorTitles() {
        String first = ErrorFingerprintGenerator.generate(
                "task-service", "10002", "java.lang.IllegalStateException", "任务分发失败");
        String second = ErrorFingerprintGenerator.generate(
                "task-service", "10002", "java.lang.IllegalStateException", "文件解析失败");

        assertNotEquals(first, second);
    }
}
