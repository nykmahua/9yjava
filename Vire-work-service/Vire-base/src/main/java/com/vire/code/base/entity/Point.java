package com.vire.code.base.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Point {

    private BigDecimal latitude;

    private BigDecimal longitude;
}
