package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceRelImport {

    /**
     * 部队力量关系ID
     */
    @ExcelTitle(column = 0, name = "部队力量关系ID")
    private String id;

    /**
     * 部队装备ID
     */
    @ExcelTitle(column = 1, name = "部队装备ID")
    private String forceId;

    /**
     * 人员实力ID
     */
    @ExcelTitle(column = 2, name = "人员实力ID")
    private String personnelId;

    /**
     * 驻地信息ID
     */
    @ExcelTitle(column = 3, name = "驻地信息ID")
    private String locationId;
}
