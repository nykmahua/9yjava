package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * <p>
 *  minio一般文件存放
 * </p>
 */
@ApiModel("minio一般文件存放")
public class MinioFileCommonVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updatedTime;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("文件原始名称")
    private String originalName;

    @ApiModelProperty("文件扩展名")
    private String extension;

    @ApiModelProperty("文件大小")
    private Long size;

    @ApiModelProperty("桶名称")
    private String bucketName;

    @ApiModelProperty("文件桶路径")
    private String minioPath;

    @ApiModelProperty("文件全路径")
    private String fullPath;

    @ApiModelProperty("文件可访问地址")
    private String fileUrl;

    public Long getId() {
        return id;
    }

    public MinioFileCommonVo setId(Long id) {
        this.id = id;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public MinioFileCommonVo setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public MinioFileCommonVo setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public MinioFileCommonVo setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public MinioFileCommonVo setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public String getOriginalName() {
        return originalName;
    }

    public MinioFileCommonVo setOriginalName(String originalName) {
        this.originalName = originalName;
        return this;
    }

    public String getExtension() {
        return extension;
    }

    public MinioFileCommonVo setExtension(String extension) {
        this.extension = extension;
        return this;
    }

    public Long getSize() {
        return size;
    }

    public MinioFileCommonVo setSize(Long size) {
        this.size = size;
        return this;
    }

    public String getBucketName() {
        return bucketName;
    }

    public MinioFileCommonVo setBucketName(String bucketName) {
        this.bucketName = bucketName;
        return this;
    }

    public String getMinioPath() {
        return minioPath;
    }

    public MinioFileCommonVo setMinioPath(String minioPath) {
        this.minioPath = minioPath;
        return this;
    }

    public String getFullPath() {
        return fullPath;
    }

    public MinioFileCommonVo setFullPath(String fullPath) {
        this.fullPath = fullPath;
        return this;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public MinioFileCommonVo setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
        return this;
    }

    @Override
    public String toString() {
        return "MinioFileCommonVo{" +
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
