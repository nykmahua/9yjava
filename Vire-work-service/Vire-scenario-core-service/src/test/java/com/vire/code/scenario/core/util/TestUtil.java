package com.vire.code.scenario.core.util;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

public class TestUtil {

    public static String getPath(String path) {
        URL url = TestUtil.class.getClassLoader().getResource(path);
        try {
            assert url != null;
            return Paths.get(url.toURI()).toAbsolutePath().toString();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public static String readString(String path) {
        String filePath = getPath(path);
        try {
            return IOUtils.toString(Paths.get(filePath).toUri(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
