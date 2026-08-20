package com.vire.code.evaluate.entity.archive;

import com.vire.code.base.feign.entity.model.ReplayRecord;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.entity.vo.IndicatorSystemExportVo;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manifest stored in a training-evaluation ZIP package.
 */
@Data
public class TrainingEvaluationArchive {

    public static final String FORMAT_VERSION = "1.0";

    private String formatVersion = FORMAT_VERSION;

    private String exportedAt;

    private List<TaskResource> tasks = new ArrayList<>();

    private List<IndicatorSystemResource> indicatorSystems = new ArrayList<>();

    private List<ReplayResource> replayRecords = new ArrayList<>();

    private List<FileResource> files = new ArrayList<>();

    @Data
    public static class TaskResource {

        private IndicatorSystemTask task;

        /**
         * CSV header -> data-item name. IDs are deliberately not persisted
         * because they are regenerated on import.
         */
        private Map<String, String> itemMapping = new LinkedHashMap<>();
    }

    @Data
    public static class IndicatorSystemResource {

        private Integer sourceId;

        private String classificationName;

        private IndicatorSystemExportVo indicatorSystem;
    }

    @Data
    public static class ReplayResource {

        private Long sourceId;

        private ReplayRecord replayRecord;

        private WorkoutLog workoutLog;
    }

    @Data
    public static class FileResource {

        private Long sourceId;

        private String entryName;

        private String originalName;

        private Long size;

        private String sha256;
    }
}
