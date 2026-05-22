package com.vire.code.scenario.scenario.debug;

import com.vire.code.scenario.scenario.debug.DebugModels.DebugBreakpointGroup;

import java.util.ArrayList;
import java.util.List;

public class DebugMessage {
    private String type;
    private String filePath;
    private List<Integer> lines = new ArrayList<>();
    private List<DebugBreakpointGroup> breakpoints = new ArrayList<>();
    private String command;
    private Boolean runner = Boolean.FALSE;

    public Boolean getRunner() {
        return runner;
    }

    public void setRunner(Boolean runner) {
        this.runner = runner;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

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

    public List<DebugBreakpointGroup> getBreakpoints() {
        return breakpoints;
    }

    public void setBreakpoints(List<DebugBreakpointGroup> breakpoints) {
        this.breakpoints = breakpoints;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }
}
