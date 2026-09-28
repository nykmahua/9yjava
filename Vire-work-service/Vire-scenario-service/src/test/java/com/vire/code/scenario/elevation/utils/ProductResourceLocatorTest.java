package com.vire.code.scenario.elevation.utils;

import com.vire.code.exception.ServiceException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

class ProductResourceLocatorTest {

    @TempDir
    Path tempDirectory;

    @Test
    void shouldFindProductRootFromServiceDirectory() throws IOException {
        Path productRoot = tempDirectory.resolve("product");
        Path serviceDirectory = productRoot.resolve("services/server/scenario");
        Files.createDirectories(serviceDirectory);
        Files.createDirectories(productRoot.resolve("resources"));

        Path result = ProductResourceLocator.findProductRoot(Arrays.asList(serviceDirectory));

        Assertions.assertEquals(productRoot.toAbsolutePath().normalize(), result);
    }

    @Test
    void shouldFindProductRootFromBundledJdkDirectory() throws IOException {
        Path productRoot = tempDirectory.resolve("moved-product");
        Path javaHome = productRoot.resolve("dependencies/soft-env/jdk");
        Files.createDirectories(javaHome);
        Files.createDirectories(productRoot.resolve("services"));
        Files.createDirectories(productRoot.resolve("resources"));

        Path result = ProductResourceLocator.findProductRoot(Arrays.asList(javaHome));

        Assertions.assertEquals(productRoot.toAbsolutePath().normalize(), result);
    }

    @Test
    void shouldRejectStoragePathOutsideGisTifDirectory() throws IOException {
        Path productRoot = tempDirectory.resolve("product-with-invalid-path");
        Files.createDirectories(productRoot.resolve("services/server/scenario"));
        Files.createDirectories(productRoot.resolve("resources"));

        String originalUserDirectory = System.getProperty("user.dir");
        try {
            System.setProperty("user.dir", productRoot.resolve("services/server/scenario").toString());
            ProductResourceLocator locator = new ProductResourceLocator();

            Assertions.assertThrows(ServiceException.class,
                    () -> locator.resolveStoragePath("scenario-data"));
        } finally {
            System.setProperty("user.dir", originalUserDirectory);
        }
    }
}
