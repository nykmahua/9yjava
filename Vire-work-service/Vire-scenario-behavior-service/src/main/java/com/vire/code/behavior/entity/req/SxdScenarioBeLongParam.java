package com.vire.code.behavior.entity.req;

import lombok.Data;

import java.util.List;


@Data
public class SxdScenarioBeLongParam {

    //作战企图
    private String goal;

    //主键
    private String id;

    //备注
    private String remark;

    //想定ID
    private String scenarioId;

    //缩写名称
    private String shortName;

    //模拟类别(红方、蓝方、绿方、白方)
    private String side;

    //属方名称(国籍)
    private String sideName;

    //组织集合
    private List<SxdOrganizationParam> organizationList;
}
