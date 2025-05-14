package com.vire.code.behavior.entity.req;

import lombok.Data;

@Data
public class SxdOrganizationParam {

    //主键
    private String id;

    //纬度
    private Double latitude;

    //经度
    private Double longitude;

    //属方阵营
    private String organizaName;

    //部队名称拼音
    private String organizaPinyin;

    //父id
    private String parentId;

    //组织级别: 1军委 2战区 3集团军  4旅  5营  6连  7排
    private Integer organizaLevel;


    //军种 00无数据，01陆军，02海军，03空军，04火箭军，05军事航天部
    private String organizaType;

    private String xtNum;

    private String wrNum;

}
