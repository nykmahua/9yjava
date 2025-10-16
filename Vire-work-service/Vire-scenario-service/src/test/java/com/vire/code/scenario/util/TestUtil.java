package com.vire.code.scenario.util;

import java.net.URISyntaxException;
import java.net.URL;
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

}
