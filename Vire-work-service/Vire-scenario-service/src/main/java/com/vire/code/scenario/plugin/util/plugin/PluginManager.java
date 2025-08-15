package com.vire.code.scenario.plugin.util.plugin;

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
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class PluginManager {

    private final String engineDir;

    private final EngineManager engineManager;

    public PluginManager(@NotNull EngineManager engineManager) {
        this.engineDir = engineManager.getRoot();
        this.engineManager = engineManager;
    }

    public List<String> install(InputStream input, String pluginId) throws IOException {
        stopEngine();
        List<String> installPaths = savePlugin(input, pluginId);
        startEngine();
        return installPaths;
    }

    private List<String> savePlugin(InputStream input, String pluginId) throws IOException {
        List<String> createdFiles = new ArrayList<>();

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

            createdFiles.add(pluginPath.toString());
        }

        return createdFiles;
    }

    public List<String> uninstall(List<String> paths) throws IOException {
        return uninstall(paths, true);
    }

    public List<String> uninstall(List<String> paths, boolean removeEmptyDir) throws IOException {
        stopEngine();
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
