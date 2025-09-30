package com.vire.code.scenario.reviewer.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

class DetectStrikeDataDeserializerTest {

    @Test
    void deserialize() throws IOException {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("testData/detect_and_strike_data.txt")) {
            List<DetectStrikeDataDeserializer.Event> events = DetectStrikeDataDeserializer.deserialize(null, input);
            Assertions.assertNotNull(events);
            Assertions.assertEquals(5, events.size());
        }
    }

}