package com.vire.code.scenario.plugin.util.plugin;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Slf4j
public class PluginManager {

    private final String engineDir;

    private final EngineManager engineManager;

    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Data
    public static class InstallResult {
        private PluginInfo pluginInfo;
        private List<String> installedFiles;
        private List<String> grammarFiles;
        private List<String> modelConfigFiles;
        private List<String> modelSystemConfigFiles;
    }

    public PluginManager(@NotNull EngineManager engineManager) {
        this.engineDir = engineManager.getRoot();
        this.engineManager = engineManager;
    }

    public InstallResult install(InputStream input, String pluginId) throws IOException {
        stopEngine();
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ignored) {
        }
        InstallResult result = savePlugin(input, pluginId);
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ignored) {
        }
        startEngine();
        return result;
    }

    @Data
    private static class EngineModelSystem {
        private Map<String, String> types;
    }

    private InstallResult savePlugin(InputStream input, String pluginId) throws IOException {
        List<String> createdFiles = new ArrayList<>();

        List<String> grammarFiles = new ArrayList<>();
        List<String> modelConfigFiles = new ArrayList<>();
        PluginInfo pluginInfo = null;

        ZipInputStream zis = new ZipInputStream(input);
        ZipEntry zipEntry;
        while ((zipEntry = zis.getNextEntry()) != null) {
            String name = zipEntry.getName();
            if (zipEntry.isDirectory()) {
                continue;
            }
            boolean appendPluginId = true;
            String targetDir = "wsf_plugins";
            if (StringUtils.startsWith(name, "grammar")) {
                targetDir = "grammar";
                name = FilenameUtils.getName(name);
                appendPluginId = false;
            }

            Path pluginPath;
            if (appendPluginId) {
                pluginPath = Paths.get(targetDir, pluginId, name);
            } else {
                pluginPath = Paths.get(targetDir, name);
            }

            File pluginFile = new File(engineDir, pluginPath.toString());
            new File(pluginFile.getParent()).mkdirs();
            FileOutputStream fos = new FileOutputStream(pluginFile);
            IOUtils.copy(zis, fos);
            fos.flush();
            fos.close();
            zis.closeEntry();

            if (targetDir.equals("grammar")) {
                grammarFiles.add(pluginFile.getAbsolutePath());
            } else if (StringUtils.startsWith(name, "model_config")) {
                modelConfigFiles.add(pluginFile.getAbsolutePath());
            } else if (StringUtils.equals(name, "plugin.json")) {
                pluginInfo = objectMapper.readValue(pluginFile, PluginInfo.class);
            }

            createdFiles.add(pluginPath.toString());
        }

        if (pluginInfo != null) {
            EngineModelSystem engineModelSystem;
            File modelSysMapFile = new File(engineDir, "DefaultModelSysMapConfig.json");
            if (modelSysMapFile.exists()) {
                try {
                    engineModelSystem = objectMapper.readValue(modelSysMapFile, EngineModelSystem.class);
                } catch (IOException e) {
                    log.error("DefaultModelSysMapConfig.json反序列化失败", e);
                    engineModelSystem = new EngineModelSystem();
                    engineModelSystem.types = new HashMap<>();
                }
            } else {
                engineModelSystem = new EngineModelSystem();
                engineModelSystem.types = new HashMap<>();
            }

            Map<String, String> types = pluginInfo.getTypes();
            if (types != null && !types.isEmpty()) {
                for (String type : types.keySet()) {
                    String modelSystem = types.get(type);
                    engineModelSystem.types.put(type, modelSystem);
                }
            }

            objectMapper.writeValue(modelSysMapFile, engineModelSystem);
        }

        InstallResult result = new InstallResult();
        result.setPluginInfo(pluginInfo);
        result.installedFiles = createdFiles;
        result.grammarFiles = grammarFiles;
        result.modelConfigFiles = modelConfigFiles;

        return result;
    }

    public List<String> uninstall(List<String> paths) throws IOException {
        return uninstall(paths, true);
    }

    public List<String> uninstall(List<String> paths, boolean removeEmptyDir) throws IOException {
        stopEngine();
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ignored) {
        }

        paths.sort((p1, p2) -> p2.length() - p1.length());
        List<String> deletedFiles = new ArrayList<>();
        for (String pathStr : paths) {
            Path path = Paths.get(engineDir, pathStr);
            File f = path.toFile();
            if (f.exists()) {
                FileUtils.forceDelete(f);
            }
            if (removeEmptyDir) {
                File parentDir = path.getParent().toFile();
                if (parentDir.exists()) {
                    File[] subFiles = parentDir.listFiles();
                    if (subFiles != null && subFiles.length == 0) {
                        FileUtils.deleteDirectory(parentDir);
                    }
                }
            }
            deletedFiles.add(pathStr);
        }
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ignored) {
        }
        startEngine();
        return deletedFiles;
    }

    public void startEngine() {
        System.out.println("Starting engine ...");
        engineManager.startEngine();
    }

    public void stopEngine() {
        System.out.println("Stopping engine ...");
        engineManager.stopEngine();
    }

}
