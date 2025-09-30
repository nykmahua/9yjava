package com.vire.code.scenario.reviewer.utils;


import com.vire.code.utils.StringUtils;
import lombok.Data;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FilenameUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DetectStrikeDataDeserializer {

    public static List<Event> deserialize(String filename, InputStream input) throws IOException {
        StringBuilder sb = new StringBuilder();

        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
        String line;
        while ((line = reader.readLine()) != null) {
            line = StringUtils.replace(line, "   ", ",");
            sb.append(line).append("\n");
        }

        List<Event> events = new ArrayList<>();

        int round = getRound(filename);
        try (CSVParser parser = CSVParser.parse(sb.toString(), CSVFormat.DEFAULT)) {
            List<CSVRecord> records = parser.getRecords();
            for (int i = 1; i < records.size(); i++) {
                CSVRecord record = records.get(i);
                Event event = readEvent(record);
                event.setRound(round);
                events.add(event);
            }
        }

        return events;
    }

    private static int getRound(String filename) {
        int round = 1;
        if (StringUtils.isBlank(filename)) {
            return round;
        }
        String name = FilenameUtils.getBaseName(filename);
        String[] splits = StringUtils.split(name, "-");
        if (splits.length > 2) {
            return Integer.parseInt(splits[2]);
        }
        return round;
    }

    private static Event readEvent(CSVRecord record) {
        Event event = new Event();
        if (record.isSet(0)) {
            event.setTarget(record.get(0));
        }
        if (record.isSet(1)) {
            event.setAction(record.get(1));
        }
        if (record.isSet(2)) {
            event.setSource(record.get(2));
        }
        if (record.isSet(3)) {
            event.setSourceSensor(record.get(3));
        }
        if (record.isSet(4)) {
            event.setSourceWeapon(record.get(4));
        }
        if (record.isSet(5)) {
            event.setStrikeResult(record.get(5));
        }
        if (record.isSet(6)) {
            double beginTime = Double.parseDouble(record.get(6));
            event.setBeginTime(beginTime);
        }
        if (record.isSet(7)) {
            double endTime = Double.parseDouble(record.get(7));
            event.setEndTime(endTime);
        }
        return event;
    }

    @Data
    public static class Event {
        private int round;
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
