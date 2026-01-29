package com.vire.code.asset.center.room3d.service;


import com.vire.code.asset.center.room3d.bean.vo.InputPointVo;
import com.vire.code.asset.center.room3d.bean.vo.TargetPointVo;

import java.util.List;

public interface SpatialQueryService {

    List<TargetPointVo> queryPortsByCoordinates(InputPointVo inputPoint);

    List<TargetPointVo> queryAirportsByCoordinates(InputPointVo inputPoint);
}
