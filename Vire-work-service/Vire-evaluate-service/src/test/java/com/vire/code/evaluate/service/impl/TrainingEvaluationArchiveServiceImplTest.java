package com.vire.code.evaluate.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.exception.ServiceException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Paths;
import java.util.Collections;

class TrainingEvaluationArchiveServiceImplTest {

    private final TrainingEvaluationArchiveServiceImpl service =
            new TrainingEvaluationArchiveServiceImpl();

    @Test
    void shouldReplaceReplayFileIds() throws Exception {
        JsonNode fileList = new ObjectMapper().readTree(
                "[{\"files\":[{\"fileName\":\"data.csv\",\"fileId\":12}]}]");

        ReflectionTestUtils.invokeMethod(service, "replaceFileIds", fileList,
                Collections.singletonMap(12L, 99L));

        Assertions.assertEquals(99L,
                fileList.get(0).get("files").get(0).get("fileId").asLong());
    }

    @Test
    void shouldRejectZipSlipEntry() {
        Assertions.assertThrows(ServiceException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "resolveSafeEntry",
                        Paths.get("target", "archive-test"), "../outside.txt"));
    }

    @Test
    void shouldRejectAbsoluteReplayFileName() {
        Assertions.assertThrows(ServiceException.class, () ->
                ReflectionTestUtils.invokeMethod(service, "normalizeOriginalName",
                        "C:\\temp\\data.csv"));
    }
}
