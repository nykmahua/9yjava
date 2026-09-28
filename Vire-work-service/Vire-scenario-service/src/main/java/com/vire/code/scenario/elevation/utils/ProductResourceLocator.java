package com.vire.code.scenario.elevation.utils;

import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class ProductResourceLocator {

    private static final int MAX_PARENT_LEVELS = 12;

    public Path locateResourcesDirectory() {
        Path productRoot = findProductRoot(candidatePaths());
        if (productRoot == null) {
            throw new ServiceException("无法自动定位产品包resources目录");
        }
        return productRoot.resolve("resources").toAbsolutePath().normalize();
    }

    public Path locateGisTifDirectory() {
        return locateResourcesDirectory().resolve("gisTif").normalize();
    }

    public Path resolveStoragePath(String storagePath) {
        Path resourcesDirectory = locateResourcesDirectory();
        Path gisTifDirectory = resourcesDirectory.resolve("gisTif").normalize();
        Path resolved = resourcesDirectory.resolve(storagePath).toAbsolutePath().normalize();
        if (!resolved.startsWith(gisTifDirectory) || resolved.equals(gisTifDirectory)) {
            throw new ServiceException("高程文件存储路径非法");
        }
        return resolved;
    }

    public String toClientPath(Path path) {
        return path.toAbsolutePath().normalize().toString().replace('\\', '/');
    }

    static Path findProductRoot(Collection<Path> candidates) {
        for (Path candidate : candidates) {
            Path current = normalizeCandidate(candidate);
            for (int level = 0; current != null && level <= MAX_PARENT_LEVELS; level++) {
                if (isProductRoot(current)) {
                    return current.toAbsolutePath().normalize();
                }
                current = current.getParent();
            }
        }
        return null;
    }

    private List<Path> candidatePaths() {
        Set<Path> candidates = new LinkedHashSet<>();
        addPath(candidates, System.getProperty("user.dir"));
        addPath(candidates, System.getProperty("java.home"));

        try {
            URI location = ProductResourceLocator.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI();
            if ("file".equalsIgnoreCase(location.getScheme())) {
                candidates.add(Paths.get(location));
            }
        } catch (Exception ignored) {
            // 继续使用工作目录和Java运行目录定位产品包。
        }

        return new ArrayList<>(candidates);
    }

    private static void addPath(Set<Path> candidates, String path) {
        if (path == null || path.trim().isEmpty()) {
            return;
        }
        try {
            candidates.add(Paths.get(path));
        } catch (Exception ignored) {
            // 忽略无效候选路径。
        }
    }

    private static Path normalizeCandidate(Path candidate) {
        if (candidate == null) {
            return null;
        }
        Path normalized = candidate.toAbsolutePath().normalize();
        if (Files.isRegularFile(normalized)) {
            return normalized.getParent();
        }
        return normalized;
    }

    private static boolean isProductRoot(Path path) {
        return Files.isDirectory(path.resolve("resources"))
                && Files.isDirectory(path.resolve("services"));
    }
}
