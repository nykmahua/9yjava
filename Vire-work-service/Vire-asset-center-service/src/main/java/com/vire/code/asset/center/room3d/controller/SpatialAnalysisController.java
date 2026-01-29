package com.vire.code.asset.center.room3d.controller;



import com.vire.code.asset.center.room3d.bean.vo.InputPointVo;
import com.vire.code.asset.center.room3d.bean.vo.TargetPointVo;
import com.vire.code.asset.center.room3d.service.SpatialQueryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Api(tags = "坐标寻点空间分析", value = "坐标寻点空间分析")
@RequestMapping("/spatialAnalysis")
public class SpatialAnalysisController {

    @Autowired
    private SpatialQueryService spatialQueryService;


    /**
     * 查询区域内的港口
     * 使用说明：
     * 本接口支持 平面查询，2d凸面查询，3d空间查询
     *  平面查询： 传参不传 altitude海拔、height高度会投影成一个平面
     *  凸面查询： 传经纬海拔，传参不传 height高度，会根据选点的经纬海拔，生成一个凸面
     *  3d空间查询： 传经纬海拔，生成3d模型的高度，首先会建一个不规则凸面，凸面根据高度进行拉伸成3d图形
     * 注：传入1个点时会生成圆，圆半径不传默认是200km，传入高度会生成3d的圆柱体
     *    传入2个点时会生成对角矩形，传入高度时会生成3d的立方体，若 传圆半径，圆半径不会生效
     *    传入3个点或三个点以上时，会根据点绘制面，传入高度，会根据面进行拉伸生成3d图形 ，若 传圆半径，圆半径不会生效
     * @return 港口列表
     */
    @ApiOperation(value = "根据坐标点获取港口数据")
    @PostMapping("/ports")
    public Result<List<TargetPointVo>> queryPorts(
            @RequestBody InputPointVo inputPoint) {
        if(inputPoint.getHeight() != null && inputPoint.getHeight() < 0){
            throw new IllegalArgumentException("空间高度不能为负值");
        }
        if(inputPoint.getRadius() != null && inputPoint.getRadius() < 0){
            throw new IllegalArgumentException("圆半径不能为负数");
        }
        List<TargetPointVo> ports = spatialQueryService.queryPortsByCoordinates(inputPoint);
        return Result.success(ports);
    }

    /**
     * 查询区域内的机场
     * 使用说明：
     * 本接口支持 平面查询，2d凸面查询，3d空间查询
     *  平面查询： 传参不传 altitude海拔、height高度会投影成一个平面
     *  凸面查询： 传经纬海拔，传参不传 height高度，会根据选点的经纬海拔，生成一个凸面
     *  3d空间查询： 传经纬海拔，生成3d模型的高度，首先会建一个不规则凸面，凸面根据高度进行拉伸成3d图形
     * 注：传入1个点时会生成圆，圆半径不传默认是200km，传入高度会生成3d的圆柱体
     *    传入2个点时会生成对角矩形，传入高度时会生成3d的立方体，若 传圆半径，圆半径不会生效
     *    传入3个点或三个点以上时，会根据点绘制面，传入高度，会根据面进行拉伸生成3d图形 ，若 传圆半径，圆半径不会生效
     * @param inputPoint 坐标点列表
     * @return 机场列表
     */
    @ApiOperation(value = "根据坐标点获取机场数据")
    @PostMapping("/airports")
    public Result<List<TargetPointVo>> queryAirports(
            @RequestBody InputPointVo inputPoint) {

        if(inputPoint.getHeight() != null && inputPoint.getHeight() < 0){
            throw new IllegalArgumentException("空间高度不能为负值");
        }
        if(inputPoint.getRadius() != null && inputPoint.getRadius() < 0){
            throw new IllegalArgumentException("圆半径不能为负数");
        }
        List<TargetPointVo> analysisResults = spatialQueryService.queryAirportsByCoordinates(inputPoint);
        return Result.success(analysisResults);
    }

}
