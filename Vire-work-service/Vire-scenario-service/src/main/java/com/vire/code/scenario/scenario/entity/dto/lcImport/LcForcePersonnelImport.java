package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForcePersonnelImport {

    /**
     * 人员编制ID
     */
    @ExcelTitle(column = 0, name = "人员编制ID")
    private String id;

    /**
     * 编制人数
     */
    @ExcelTitle(column = 1, name = "编制人数")
    private String personnelCount;

    /**
     * 实有人数
     */
    @ExcelTitle(column = 2, name = "实有人数")
    private String currentlyCount;

    /**
     * 侦查情报业务人数
     */
    @ExcelTitle(column = 3, name = "侦查情报业务人数")
    private String intelligenceCount;
}
