package com.vire.code.asset.center.room3d.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.model.PortLibrary;
import com.vire.code.asset.center.room3d.bean.AnalysisResult;


import com.vire.code.asset.center.room3d.bean.Point;
import com.vire.code.asset.center.room3d.bean.vo.InputPointVo;
import com.vire.code.asset.center.room3d.bean.vo.TargetPointVo;
import com.vire.code.asset.center.room3d.service.SpatialAnalyzer;
import com.vire.code.asset.center.room3d.service.SpatialQueryService;
import com.vire.code.asset.center.room3d.sql.Spatial2DQueryHelper;
import com.vire.code.asset.center.service.IAirportLibraryService;
import com.vire.code.asset.center.service.IPortLibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SpatialQueryServiceImpl implements SpatialQueryService {


    @Autowired
    private IAirportLibraryService airportLibraryService;

    @Autowired
    private IPortLibraryService iPortLibraryService;

    @Autowired
    private SpatialAnalyzer analyzer;

    @Override
    public List<TargetPointVo> queryPortsByCoordinates(InputPointVo inputPoint) {

        //1.确定输入范围
        //如果输入坐标点的个数是1则 确定圆半径，默认200km，如果输入点的个数大于1 则不是圆，圆半径为null
        Double radius = inputPoint.getInputPoint().size() == 1 ? (inputPoint.getRadius() == null || inputPoint.getRadius() == 0.0) ? 200 : inputPoint.getRadius() / 1000 : null;

        //2.得到范围内的大概目标
        double[] params = Spatial2DQueryHelper.generate2DSQLCondition(inputPoint.getInputPoint(), radius);

        LambdaQueryWrapper<PortLibrary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.between(PortLibrary::getLongitude, params[0], params[1])
                .between(PortLibrary::getLatitude, params[2], params[3]);

        List<PortLibrary> libraries = iPortLibraryService.list(queryWrapper);

        //3.确定范围内准确的目标
        //3.1创建 返回的结果
        List<TargetPointVo> analysisResults = new ArrayList<>();
        //3.2 从粗的范围内，找到准确的目标
        for (PortLibrary portLibrary : libraries) {
                //解析
                AnalysisResult analyze = analyzer.analyze(inputPoint.getInputPoint(),
                        new Point( portLibrary.getPortName(),portLibrary.getLongitude().doubleValue(), portLibrary.getLatitude().doubleValue(), null)
                        , inputPoint.getHeight()
                        , radius);
                if (analyze.isInside()) {
                    TargetPointVo targetPointVo = new TargetPointVo(portLibrary.getLongitude().doubleValue(), portLibrary.getLatitude().doubleValue(), null, portLibrary.getPortName());
                    targetPointVo.setAnalysisResult(analyze);
                    analysisResults.add(targetPointVo);
                }
        }

        return analysisResults;

    }

    @Override
    public List<TargetPointVo> queryAirportsByCoordinates(InputPointVo inputPoint) {

        //1.确定输入范围
        //如果输入点的个数是1则 确定圆半径，默认200km，如果输入点的个数大于1 则不是圆，圆半径为null
        Double radius = inputPoint.getInputPoint().size() == 1 ? (inputPoint.getRadius() == null || inputPoint.getRadius() == 0.0) ? 200 : inputPoint.getRadius() / 1000 : null;

        //2.得到范围内的大概目标
        double[] params = Spatial2DQueryHelper.generate2DSQLCondition(inputPoint.getInputPoint(), radius);

        LambdaQueryWrapper<AirportLibrary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.between(AirportLibrary::getLongitude, params[0], params[1])
                .between(AirportLibrary::getLatitude, params[2], params[3]);

        List<AirportLibrary> airportLibraries = airportLibraryService.list(queryWrapper);

        //3.确定范围内准确的目标
        //3.1创建 返回的结果
        List<TargetPointVo> analysisResults = new ArrayList<>();
        //3.2 从粗的范围内，找到准确的目标
        for (AirportLibrary airportLibrary : airportLibraries) {
            //解析
            AnalysisResult analyze = analyzer.analyze(inputPoint.getInputPoint(),
                    new Point(airportLibrary.getAirportName(),airportLibrary.getLongitude().doubleValue(), airportLibrary.getLatitude().doubleValue(), airportLibrary.getAltitude() == null ? 0.0 : airportLibrary.getAltitude().doubleValue())
                    , inputPoint.getHeight()
                    , radius);

            //在区域内保存返回给web
            if (analyze.isInside()) {
                TargetPointVo targetPointVo = new TargetPointVo(airportLibrary.getLongitude().doubleValue(), airportLibrary.getLatitude().doubleValue(), airportLibrary.getAltitude() == null ? 0.0 : airportLibrary.getAltitude().doubleValue(), airportLibrary.getAirportName());
                targetPointVo.setAnalysisResult(analyze);
                analysisResults.add(targetPointVo);
            }
        }

        return analysisResults;
    }

}
