/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.common.controller;

import io.swagger.annotations.Api;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@RestController
@Api(tags = "静态资源接口", value = "静态资源接口")
@RequestMapping("/static-resource")
public class StaticResourceController {

    @Value("${static-resource}")
    private String staticResource;

    @GetMapping("/{path}")
    public void getResource(@PathVariable String path, HttpServletResponse response) throws IOException {
        Path basePath = Paths.get(staticResource).toAbsolutePath().normalize();
        Path targetPath = basePath.resolve(path).normalize();

        if (!targetPath.startsWith(basePath)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (!Files.exists(targetPath) || !Files.isRegularFile(targetPath)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = Files.probeContentType(targetPath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        boolean previewable =
                contentType.startsWith("image/") ||
                        contentType.startsWith("video/") ||
                        contentType.equals("application/pdf");

        String fileName = FilenameUtils.getName(targetPath.toString());
        if (!previewable) {
            String encoded = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename=" + encoded);
        }

        long fileSize = Files.size(targetPath);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(contentType);
        response.setContentLengthLong(fileSize);

        try (FileChannel in = FileChannel.open(targetPath, StandardOpenOption.READ)) {
            WritableByteChannel out = Channels.newChannel(response.getOutputStream());
            long position = 0;
            while (position < fileSize) {
                long transferred = in.transferTo(position, fileSize - position, out);
                if (transferred <= 0) {
                    break;
                }
                position += transferred;
            }
        }
    }

}
