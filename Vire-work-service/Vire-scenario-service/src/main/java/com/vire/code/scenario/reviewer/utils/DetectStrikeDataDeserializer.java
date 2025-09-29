package com.vire.code.scenario.reviewer.utils;


import com.vire.code.utils.StringUtils;
import lombok.Data;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DetectStrikeDataDeserializer {

    public static List<Event> deserialize(InputStream input) throws IOException {
        StringBuilder sb = new StringBuilder();

        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
        String line;
        while ((line = reader.readLine()) != null) {
            line = StringUtils.replace(line, "   ", ",");
            sb.append(line).append("\n");
        }

        List<Event> events = new ArrayList<>();

        try (CSVParser parser = CSVParser.parse(sb.toString(), CSVFormat.DEFAULT)) {
            List<CSVRecord> records = parser.getRecords();
            for (int i = 1; i < records.size(); i++) {
                CSVRecord record = records.get(i);
                Event event = readEvent(record);
                events.add(event);
            }
        }

        return events;
    }

    private static Event readEvent(CSVRecord record) {
        Event event = new Event();
        event.setTarget(record.get(0));
        event.setAction(record.get(1));
        event.setSource(record.get(2));
        event.setSourceSensor(record.get(3));
        event.setSourceWeapon(record.get(4));
        event.setStrikeResult(record.get(5));
        double beginTime = Double.parseDouble(record.get(6));
        double endTime = Double.parseDouble(record.get(7));
        event.setBeginTime(beginTime);
        event.setEndTime(endTime);
        return event;
    }

    @Data
    public static class Event {
        private String target;
        private String action;
        private String source;
        private String sourceSensor;
        private String sourceWeapon;
        private String strikeResult;
        private double beginTime;
        private double endTime;
    }

}
