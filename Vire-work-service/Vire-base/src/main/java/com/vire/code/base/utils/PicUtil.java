package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/4 8:40
 */
public class PicUtil {

    private static final List<String> COMMON_PIC_SUFFIX_LIST = Arrays.asList("jpg", "png");
    private static final String COMMON_PIC_SUFFIX_TIPS = "[" + String.join(",", COMMON_PIC_SUFFIX_LIST) + "]";
    private static final List<String> COMMON_3D_SUFFIX_LIST = Arrays.asList("gltf", "glb");
    private static final String COMMON_3D_SUFFIX_TIPS = "[" + String.join(",", COMMON_3D_SUFFIX_LIST) + "]";
    private static final List<String> COMMON_REPLAY_FILE_SUFFIX_LIST = Arrays.asList("aer", "evt", "log", "csv");
    private static final String COMMON_REPLAY_FILE_SUFFIX_TIPS = "[" + String.join(",", COMMON_REPLAY_FILE_SUFFIX_LIST) + "]";
    private static final List<String> COMMON_MODEL_SCENARIO_FILE_SUFFIX_LIST = Arrays.asList("zip");
    private static final String COMMON_MODEL_SCENARIO_FILE_SUFFIX_TIPS = "[" + String.join(",", COMMON_MODEL_SCENARIO_FILE_SUFFIX_LIST) + "]";

    /**
     * 检查是否常用的图片格式
     *
     * @param resourceName
     * @return 图片的后缀
     */
    public static String isValidPicName(String resourceName) {
        if (StringUtils.isBlank(resourceName)) {
            throw new ServiceException("当前图片名称为空");
        }

        String tmpPicName = resourceName.trim();
        String[] split = tmpPicName.split("\\.");
        if (split.length == 1) {
            throw new ServiceException("无法获取到二维图片文件的后缀, 文件名称:" + tmpPicName);
        }
        String suffix = split[split.length - 1];
        suffix = suffix.toLowerCase();
        if (!COMMON_PIC_SUFFIX_LIST.contains(suffix)) {
            throw new ServiceException(String.format("二维图片格式不满足要求, 二维图片名称:%s, 支持格式:%s",
                    resourceName, COMMON_PIC_SUFFIX_TIPS));
        }
        return suffix;
    }

    public static String isValid3DModelName(String resourceName) {
        if (StringUtils.isBlank(resourceName)) {
            throw new ServiceException("当前三维模型名称为空");
        }

        String tmpPicName = resourceName.trim();
        String[] split = tmpPicName.split("\\.");
        if (split.length == 1) {
            throw new ServiceException("无法获取到三维模型文件的后缀, 文件名称:" + tmpPicName);
        }
        String suffix = split[split.length - 1];
        suffix = suffix.toLowerCase();
        if (!COMMON_3D_SUFFIX_LIST.contains(suffix)) {
            throw new ServiceException(String.format("三维模型格式不满足要求, 三维模型名称:%s, 支持格式:%s",
                    resourceName, COMMON_3D_SUFFIX_TIPS));
        }
        return suffix;
    }


    public static String isValidReplayFileName(String resourceName) {
        if (StringUtils.isBlank(resourceName)) {
            throw new ServiceException("当前图片名称为空");
        }

        String tmpPicName = resourceName.trim();
        String[] split = tmpPicName.split("\\.");
        if (split.length == 1) {
            return "other";
//            throw new ServiceException("无法获取到文件的后缀, 文件名称:" + tmpPicName);
        }
        String suffix = split[split.length - 1];
        return suffix.toLowerCase();
    }

    public static String getNameWithSuffix(String resourceName, String fileName) {
        String[] split = resourceName.split("\\.");
        if (split.length > 1) {
            return resourceName;
        }

        // 从fileName中解析出后缀
        String[] fileSplit = fileName.split("\\.");
        if (fileSplit.length == 1) {
            throw new ServiceException("无法获取到文件的后缀, 文件名称:" + fileName);
        }
        return resourceName + "." + fileSplit[fileSplit.length - 1].toLowerCase();
    }


    public static String getNameWithoutSuffix(String resourceName) {
        if (StringUtils.isBlank(resourceName)) {
            throw new ServiceException("当前名称为空");
        }

        String tmpPicName = resourceName.trim();
        String[] split = tmpPicName.split("\\.");
        if (split.length == 1) {
            return tmpPicName;
        }
        StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i <= split.length - 2; i++) {
            nameBuilder.append(split[i]);
            if (i != split.length - 2) {
                nameBuilder.append(".");
            }
        }
        return nameBuilder.toString();
    }

    public static String getSuffix(String resourceName) {
        if (StringUtils.isBlank(resourceName)) {
            throw new ServiceException("当前三维模型名称为空");
        }

        String tmpPicName = resourceName.trim();
        String[] split = tmpPicName.split("\\.");
        if (split.length == 1) {
            throw new ServiceException("无法获取到文件的后缀, 文件名称:" + tmpPicName);
        }
        String suffix = split[split.length - 1];
        suffix = suffix.toLowerCase();
        return suffix;
    }
}
