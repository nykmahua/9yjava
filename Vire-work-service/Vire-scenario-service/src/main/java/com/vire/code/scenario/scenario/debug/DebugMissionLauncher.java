package com.vire.code.scenario.scenario.debug;

import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class DebugMissionLauncher {

    private final String ewxBinPath;
    private final String logServerHost;
    private final int logServerPort;

    public DebugMissionLauncher(String ewxBinPath, String logServerHost, int logServerPort) {
        this.ewxBinPath = ewxBinPath;
        this.logServerHost = StringUtils.defaultIfBlank(logServerHost, "localhost");
        this.logServerPort = logServerPort <= 0 ? 18888 : logServerPort;
    }

    public DebugLaunch start(String sessionId, String scenarioRoot, String startupFile,Boolean runner) throws IOException {
        int xioPort = allocateUdpPort();
        String ideConfName = debugIdeConfName(startupFile);
        Path ideConfPath = Paths.get(scenarioRoot, ideConfName);
        Files.write(ideConfPath, buildDebugSettings(xioPort).getBytes(StandardCharsets.UTF_8));



        Process process = null;
        List<String> command = new ArrayList<>();

        // 仿真运行时不启动
        if (!runner) {
            Path missionPath = Paths.get(ewxBinPath, "DASIM.Mission");
            command = Arrays.asList(
                    missionPath.toAbsolutePath().toString(),
                    "-log-server-host",
                    logServerHost,
                    "-log-server-port",
                    String.valueOf(logServerPort),
                    startupFile,
                    ideConfName
            );
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(new File(scenarioRoot));
            builder.redirectErrorStream(true);
            process = builder.start();
        } else {
            Path startupFilePath = Paths.get(scenarioRoot, startupFile);
            List<String> lines = Files.readAllLines(startupFilePath);
            StringBuilder sb = new StringBuilder("include_once " + ideConfName + "\n");
            for (String line : lines) {
                sb.append(line).append("\n");
            }
            Files.write(startupFilePath,sb.toString().getBytes(StandardCharsets.UTF_8));
        }

        DebugMissionRecord record = new DebugMissionRecord();
        record.setId(sessionId + "-debug-" + UUID.randomUUID().toString().replace("-", ""));
        record.setCommand(StringUtils.join(command, " "));
        record.setWorkingDirectory(scenarioRoot);
        record.setStartup(startupFile);
        record.setIdeConfName(ideConfName);
        record.setXioReceivePort(xioPort);
        record.setState("running");

        return new DebugLaunch(record, process);
    }

    public static String buildDebugSettings(int xioReceivePort) {
        return "############## Debugger Settings ##############\n"
                + "# Generated from Wizard-compatible script debug settings.\n"
                + "xio_interface\n"
                + "   unicast 127.0.0.1\n"
                + "   send_port " + xioReceivePort + "\n"
                + "   pause_for_connection no\n"
                + "   debug off\n"
                + "   verbose on\n"
                + "end_xio_interface\n"
                + "realtime\n"
                + "minimum_mover_timestep 0 s\n";
    }

    public static String debugIdeConfName(String startupFile) {
        return new File(startupFile).getName() + ".ide_conf";
    }

    static int allocateUdpPort() throws IOException {
        try (DatagramSocket socket = new DatagramSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        }
    }

    public static class DebugLaunch {
        private final DebugMissionRecord record;
        private final Process process;

        DebugLaunch(DebugMissionRecord record, Process process) {
            this.record = record;
            this.process = process;
        }

        public DebugMissionRecord getRecord() {
            return record;
        }

        public Process getProcess() {
            return process;
        }
    }
}
