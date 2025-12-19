package com.vire.code.scenario.scenario.entity.dto;

import cn.hutool.core.collection.CollectionUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/9 14:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReplayFileInfoDto {


    /**
     * 文件格式, evt, aer, log, scv
     */
    private String fileType;

    /**
     * 文件ID
     */
    private Long fileId;

    /**
     * 文件ID列表 TODO做多列
     */
    private List<FileInfo> files;

    public ReplayFileInfoDto(String fileType, Long fileId) {
        this.fileType = fileType;
        this.fileId = fileId;
    }

    @AllArgsConstructor
    @Data
    public static class FileInfo {
        private String fileName;

        private Long fileId;

        public FileInfo() {
        }
    }

    public Set<Long> getFileIdSet() {
        Set<Long> fileIdSet = new HashSet<>();
        if (Objects.nonNull(this.fileId)) {
            fileIdSet.add(this.fileId);
        }

        if (CollectionUtil.isNotEmpty(files)) {
            for (FileInfo fileInfo : files) {
                if (Objects.nonNull(fileInfo.getFileId())) {
                    fileIdSet.add(fileInfo.getFileId());
                }
            }
        }
        return fileIdSet;
    }
}
