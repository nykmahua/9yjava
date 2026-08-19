package com.vire.code.scenario.scenario.event;

public class OperationDataCsvChangedEvent {

    private final long replayId;

    public OperationDataCsvChangedEvent(long replayId) {
        this.replayId = replayId;
    }

    public long getReplayId() {
        return replayId;
    }
}
