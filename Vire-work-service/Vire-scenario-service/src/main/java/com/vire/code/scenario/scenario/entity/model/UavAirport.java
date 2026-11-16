package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SXD_UAV_AIRPORT")
public class UavAirport {
    @TableId(type = IdType.INPUT)
    private String id;
    private String name;
    private String nameEn;
    private String image;
    private String iataCode;
    private String terrainDirectory;
}
