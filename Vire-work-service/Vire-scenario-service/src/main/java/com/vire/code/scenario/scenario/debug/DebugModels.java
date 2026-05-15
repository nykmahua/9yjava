package com.vire.code.scenario.scenario.debug;

import java.util.ArrayList;
import java.util.List;

public final class DebugModels {

    private DebugModels() {
    }

    public static class DebugBreakpointGroup {
        private String filePath;
        private List<Integer> lines = new ArrayList<>();

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public List<Integer> getLines() {
            return lines;
        }

        public void setLines(List<Integer> lines) {
            this.lines = lines;
        }
    }

    public static class DebugLocation {
        private String filePath;
        private Integer line;
        private Integer column;

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
        }

        public Integer getLine() {
            return line;
        }

        public void setLine(Integer line) {
            this.line = line;
        }

        public Integer getColumn() {
            return column;
        }

        public void setColumn(Integer column) {
            this.column = column;
        }
    }

    public static class DebugDiagnostic {
        private String level;
        private String message;

        public static DebugDiagnostic of(String level, String message) {
            DebugDiagnostic diagnostic = new DebugDiagnostic();
            diagnostic.setLevel(level);
            diagnostic.setMessage(message);
            return diagnostic;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public static class DebugStackFrame {
        private String id;
        private String name;
        private DebugLocation location;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public DebugLocation getLocation() {
            return location;
        }

        public void setLocation(DebugLocation location) {
            this.location = location;
        }
    }

    public static class DebugVariable {
        private String name;
        private String value;
        private String type;
        private List<DebugVariable> children;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<DebugVariable> getChildren() {
            return children;
        }

        public void setChildren(List<DebugVariable> children) {
            this.children = children;
        }
    }

    public static class BridgeStateResponse {
        private Integer id;
        private Boolean ok;
        private String state;
        private DebugLocation currentLocation;
        private DebugBreakpointGroup breakpoints;
        private List<DebugDiagnostic> diagnostics = new ArrayList<>();
        private String error;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Boolean getOk() {
            return ok;
        }

        public void setOk(Boolean ok) {
            this.ok = ok;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public DebugLocation getCurrentLocation() {
            return currentLocation;
        }

        public void setCurrentLocation(DebugLocation currentLocation) {
            this.currentLocation = currentLocation;
        }

        public DebugBreakpointGroup getBreakpoints() {
            return breakpoints;
        }

        public void setBreakpoints(DebugBreakpointGroup breakpoints) {
            this.breakpoints = breakpoints;
        }

        public List<DebugDiagnostic> getDiagnostics() {
            return diagnostics;
        }

        public void setDiagnostics(List<DebugDiagnostic> diagnostics) {
            this.diagnostics = diagnostics;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }

    public static class DebugSessionSnapshot {
        private String id;
        private String state;
        private String scenarioRoot;
        private String startup;
        private DebugLocation currentLocation;
        private List<DebugBreakpointGroup> breakpoints = new ArrayList<>();
        private List<DebugDiagnostic> diagnostics = new ArrayList<>();
        private DebugMissionRecord mission;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getScenarioRoot() {
            return scenarioRoot;
        }

        public void setScenarioRoot(String scenarioRoot) {
            this.scenarioRoot = scenarioRoot;
        }

        public String getStartup() {
            return startup;
        }

        public void setStartup(String startup) {
            this.startup = startup;
        }

        public DebugLocation getCurrentLocation() {
            return currentLocation;
        }

        public void setCurrentLocation(DebugLocation currentLocation) {
            this.currentLocation = currentLocation;
        }

        public List<DebugBreakpointGroup> getBreakpoints() {
            return breakpoints;
        }

        public void setBreakpoints(List<DebugBreakpointGroup> breakpoints) {
            this.breakpoints = breakpoints;
        }

        public List<DebugDiagnostic> getDiagnostics() {
            return diagnostics;
        }

        public void setDiagnostics(List<DebugDiagnostic> diagnostics) {
            this.diagnostics = diagnostics;
        }

        public DebugMissionRecord getMission() {
            return mission;
        }

        public void setMission(DebugMissionRecord mission) {
            this.mission = mission;
        }
    }
}
