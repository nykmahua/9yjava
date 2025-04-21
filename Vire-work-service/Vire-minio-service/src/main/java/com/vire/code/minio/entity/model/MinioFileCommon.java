package com.vire.code.minio.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * <p>
 *  minio一般文件存放
 * </p>
 */
@TableName("minio_file_common")
public class MinioFileCommon implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("original_name")
    private String originalName;

    @TableField("extension")
    private String extension;

    @TableField("size")
    private Long size;

    /**
     * 桶名称
     */
    @TableField("bucket_name")
    private String bucketName;

    @TableField("minio_path")
    private String minioPath;

    @TableField("full_path")
    private String fullPath;

    public Long getId() {
        return id;
    }

    public MinioFileCommon setId(Long id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public MinioFileCommon setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public MinioFileCommon setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public MinioFileCommon setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public MinioFileCommon setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public String getOriginalName() {
        return originalName;
    }

    public MinioFileCommon setOriginalName(String originalName) {
        this.originalName = originalName;
        return this;
    }

    public String getExtension() {
        return extension;
    }

    public MinioFileCommon setExtension(String extension) {
        this.extension = extension;
        return this;
    }

    public Long getSize() {
        return size;
    }

    public MinioFileCommon setSize(Long size) {
        this.size = size;
        return this;
    }

    public String getBucketName() {
        return bucketName;
    }

    public MinioFileCommon setBucketName(String bucketName) {
        this.bucketName = bucketName;
        return this;
    }

    public String getMinioPath() {
        return minioPath;
    }

    public MinioFileCommon setMinioPath(String minioPath) {
        this.minioPath = minioPath;
        return this;
    }

    public String getFullPath() {
        return fullPath;
    }

    public MinioFileCommon setFullPath(String fullPath) {
        this.fullPath = fullPath;
        return this;
    }

    @Override
    public String toString() {
        return "MinioFileCommon{" +
                "id=" + id +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                ", createdBy='" + createdBy + '\'' +
                ", updatedBy='" + updatedBy + '\'' +
                ", originalName='" + originalName + '\'' +
                ", extension='" + extension + '\'' +
                ", size=" + size +
                ", bucketName='" + bucketName + '\'' +
                ", minioPath='" + minioPath + '\'' +
                ", fullPath='" + fullPath + '\'' +
                '}';
    }
}
