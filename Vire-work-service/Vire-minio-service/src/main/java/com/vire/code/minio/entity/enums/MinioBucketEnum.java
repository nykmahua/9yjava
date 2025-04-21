package com.vire.code.minio.entity.enums;

/**
 * @author vire
 * @description:
 * @date 2021/4/25 11:42
 */
public enum MinioBucketEnum {
    /**
     * 默认配置
     */
    MINIO("atss", "atss项目默认", ""),
    FILE("atss-file", "atss项目文件", ""),
    ICON("atss-icon", "atss项目图标", ""),
    THREE_MODEL("atss-3d-model", "atss的3d模型", ""),
    TWO_MODEL("atss-2d-model", "atss的2d模型", ""),
    MODEL_IMAGE("atss-model-image", "atss的模型图片", "");

    /**
     * 桶编码
     */
    private String code;

    /**
     * 桶中文名
     */
    private String msg;

    /**
     * 关联表
     */
    private String linkTable;

    MinioBucketEnum(String code, String msg, String linkTable) {
        this.code = code;
        this.msg = msg;
        this.linkTable = linkTable;
    }

    MinioBucketEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public String getLinkTable() {
        return linkTable;
    }

}
