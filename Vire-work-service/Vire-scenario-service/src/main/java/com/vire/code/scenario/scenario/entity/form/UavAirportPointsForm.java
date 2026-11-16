package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.vo.UavAirportVO;
import lombok.Data;

import java.util.List;

@Data
public class UavAirportPointsForm {
    private List<UavAirportVO.Point> points;
}
