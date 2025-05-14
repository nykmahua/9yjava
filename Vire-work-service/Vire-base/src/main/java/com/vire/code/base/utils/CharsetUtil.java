package com.vire.code.base.utils;

import lombok.SneakyThrows;

import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/19 16:22
 */
public class CharsetUtil {

    @SneakyThrows
    public static String decodeStringDefault(byte[] content, Charset charset) {
        String decoded = decodeString(content, charset);
        if (decoded != null) {
            return decoded;
        }
        decoded = decodeString(content);
        if (decoded != null) {
            return decoded;
        }
        return decodeStringSafe(content, charset);
    }

    @SneakyThrows
    public static String decodeString(byte[] content) {
        List<CharsetDecoder> decoderList = Stream.of("UTF-8", "GB18030")
                .map(e -> Charset.forName(e).newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT))
                .collect(Collectors.toList());
        ByteBuffer buffer = ByteBuffer.wrap(content);
        for (CharsetDecoder decoder : decoderList) {
            buffer.rewind();
            try {
                return decoder.decode(buffer).toString();
            } catch (Exception ignored) {
                //无效，继续下一个
            }
        }
        return null;
    }

    //包含控制字符或 � 即认为乱码
    public static boolean isValid(String str) {
        return !str.matches("[\\x00-\\x1F]+") && !str.contains("\uFFFD");
    }

    /**
     * 成功返回字符串，失败返回null
     */
    public static String decodeString(byte[] bytes, Charset charset) {
        try {
            return charset.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (Exception e) {
            return null;
        }
    }

    @SneakyThrows
    public static String decodeStringSafe(byte[] bytes, Charset charset) {
        return charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .replaceWith("?")
                .decode(ByteBuffer.wrap(bytes))
                .toString();
    }


    @SneakyThrows
    public static void main(String[] args) {
        String s = "你好1234中文乱码测试";
        System.out.println("isValid() = " + isValid(s));
        System.out.println(decodeString(s.getBytes(StandardCharsets.UTF_8)));
        System.out.println(decodeString(s.getBytes("GBK")));
        System.out.println(decodeString(s.getBytes("GB18030")));
    }
}
