package com.vire.code.scenario.scenario.debug;

import com.vire.code.scenario.scenario.debug.DebugModels.BridgeStateResponse;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugBreakpointGroup;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugStackFrame;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugVariable;

import java.io.Closeable;
import java.util.List;

public interface DebugBridgeSession extends Closeable {

    BridgeStateResponse initialize(String sessionId,
                                   String scenarioRoot,
                                   String startup,
                                   int xioReceivePort,
                                   List<DebugBreakpointGroup> breakpoints);

    BridgeStateResponse setBreakpoints(String filePath, List<Integer> lines);

    BridgeStateResponse command(String command);

    BridgeStateResponse state();

    List<DebugVariable> variables();

    List<DebugStackFrame> callStack();

    BridgeStateResponse stop();
}
