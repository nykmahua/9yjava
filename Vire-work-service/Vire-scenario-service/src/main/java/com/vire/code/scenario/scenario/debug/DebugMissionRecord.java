package com.vire.code.scenario.scenario.debug;

public class DebugMissionRecord {
    private String id;
    private String command;
    private String workingDirectory;
    private String startup;
    private String ideConfName;
    private int xioReceivePort;
    private String state;
    private Integer exitCode;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getWorkingDirectory() {
        return workingDirectory;
    }

    public void setWorkingDirectory(String workingDirectory) {
        this.workingDirectory = workingDirectory;
    }

    public String getStartup() {
        return startup;
    }

    public void setStartup(String startup) {
        this.startup = startup;
    }

    public String getIdeConfName() {
        return ideConfName;
    }

    public void setIdeConfName(String ideConfName) {
        this.ideConfName = ideConfName;
    }

    public int getXioReceivePort() {
        return xioReceivePort;
    }

    public void setXioReceivePort(int xioReceivePort) {
        this.xioReceivePort = xioReceivePort;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Integer getExitCode() {
        return exitCode;
    }

    public void setExitCode(Integer exitCode) {
        this.exitCode = exitCode;
    }
}
