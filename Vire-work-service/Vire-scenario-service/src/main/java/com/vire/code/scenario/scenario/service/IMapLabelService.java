package com.vire.code.scenario.scenario.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelEditRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSaveRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSearchRequest;

import java.io.IOException;

/**
 * <p>
 * 地图标注表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-02 09:55:24
 */
public interface IMapLabelService{

    /**
     * 查询地图标注所有数据
     * @param searchRequest 查询条件
     * @return 地图标注数据
     */
    JSONArray list(MapLabelSearchRequest searchRequest);

    /**
     * 地图标注详情
     * @param id ID
     * @return 地图标注详情
     */
    JSONObject getInfo(String id,String scenarioEditId);

    /**
     * 新增地图标注数据
     * @param request 新增数据
     * @return id
     */
    String create(MapLabelSaveRequest request) throws IOException;

    /**
     * 修改地图标注数据
     * @param request 修改数据
     */
    void update(MapLabelEditRequest request) throws IOException;

    /**
     * 删除地图标注数据
     * @param request 请求数据
     */
    void delete(MapLabelDeleteRequest request) throws IOException;


}
