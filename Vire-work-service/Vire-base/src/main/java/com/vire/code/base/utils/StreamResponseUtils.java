package com.vire.code.base.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.function.BatchQueryFunction;
import com.vire.code.exception.ServiceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class StreamResponseUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static final int DEFAULT_PAGE_SIZE = 100;

    public static final int DEFAULT_MAX_PAGE = 10000;

    public static <T> ResponseEntity<StreamingResponseBody> buildStreamResponse(BatchQueryFunction<T> batchQueryFunction) {
        return buildStreamResponse(batchQueryFunction,DEFAULT_PAGE_SIZE,DEFAULT_MAX_PAGE);
    }

    public static <T> ResponseEntity<StreamingResponseBody> buildStreamResponse(BatchQueryFunction<T> batchQueryFunction,
                                                                                int pageSize,
                                                                                int maxPage) {
        StreamingResponseBody responseBody = outputStream -> {
            try (PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(outputStream, StandardCharsets.UTF_8),
                    true
            )) {
                int currentPage = 1;
                while (currentPage <= maxPage) {
                    List<T> dataList = null;
                    try {
                        dataList = batchQueryFunction.query(currentPage,pageSize);
                    }catch (Exception e) {
                        e.printStackTrace();
                        throw new ServiceException("第" + currentPage + "页查询失败");
                    }
                    if (CollUtils.isEmpty(dataList)) {
                        break;
                    }
                    writer.write(OBJECT_MAPPER.writeValueAsString(dataList));
                    currentPage++;
                    writer.flush();
                }
            }
        };
        HttpHeaders headers = buildNoCacheHeaders();
        return ResponseEntity.ok().headers(headers).body(responseBody);
    }

    public static HttpHeaders buildNoCacheHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Cache-Control","no-cache, no-store, must-revalidate");
        headers.set("Pragma","no-cache");
        headers.set("Expires","0");
        headers.set("Content-Encoding","identity");
        headers.setContentType(MediaType.TEXT_PLAIN);
        return headers;
    }
}
