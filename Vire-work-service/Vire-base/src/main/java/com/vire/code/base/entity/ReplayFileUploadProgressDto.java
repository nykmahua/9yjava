package com.vire.code.base.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/22 17:45
 */
@Data
public class ReplayFileUploadProgressDto {
    private boolean complete;
    private boolean success;
    private String message;
    private long uploadSize;
    private long totalSize;
    private String fileName;

    public String getPercent() {
        if (totalSize == 0L) {
            return "0%";
        }
        return new BigDecimal(uploadSize).divide(new BigDecimal(totalSize))
                .setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
