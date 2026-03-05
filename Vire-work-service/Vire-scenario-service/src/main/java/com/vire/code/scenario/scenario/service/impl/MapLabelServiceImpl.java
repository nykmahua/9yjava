package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.base.enums.OperatorTypeEnum;

import com.vire.code.base.utils.PathUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.*;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelEditRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSaveRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSearchRequest;
import com.vire.code.scenario.scenario.service.IMapLabelService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;

/**
 * <p>
 * 地图标注表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-02 09:55:24
 */
@Service
public class MapLabelServiceImpl implements IMapLabelService {

    private static final String MAL_LABEL_FILE = "map_label.json";

    @Override
    public JSONArray list(MapLabelSearchRequest request) {
        Path path = getMapLabelPath(request.getScenarioEditId());
        String mapLabelStr = FileUtil.readString(path.toAbsolutePath().toString(), Charset.defaultCharset());
        JSONArray jsonArray = JSONArray.parseArray(mapLabelStr);
        if (ObjectUtil.isNull(jsonArray) || StringUtils.isBlank(request.getKeyword())) {
            return jsonArray;
        }
        JSONArray resultJSONArray = new JSONArray();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            String name = jsonObject.getString("name");
            if (name.contains(request.getKeyword())) {
                resultJSONArray.add(jsonObject);
            }
        }
        return resultJSONArray;
    }

    @Override
    public JSONObject getInfo(String id,String scenarioEditId) {
        Path path = getMapLabelPath(scenarioEditId);
        String mapLabelStr = FileUtil.readString(path.toAbsolutePath().toString(), Charset.defaultCharset());
        JSONArray jsonArray = JSONArray.parseArray(mapLabelStr);
        JSONObject returnJsonObject = null;
        for (Object object : jsonArray) {
            JSONObject jsonObject = (JSONObject) object;
            String mapLabelId = jsonObject.get("id").toString();
            if (mapLabelId.equals(id)) {
                returnJsonObject = jsonObject;
                break;
            }
        }
        return returnJsonObject;
    }

    @Override
    public String create(MapLabelSaveRequest request) throws IOException {
        Path path = getMapLabelPath(request.getScenarioEditId());
        String id = IdUtil.fastSimpleUUID();
        writeMapLabelFile(path,id,request.getName(),request.getDescription(),request.getPointSet(), OperatorTypeEnum.CREATE.getOperator());
        return id;
    }


    @Override
    public void update(MapLabelEditRequest request) throws IOException {
        Path path = getMapLabelPath(request.getScenarioEditId());
        writeMapLabelFile(path,request.getId(),request.getName(),request.getDescription(),request.getPointSet(),OperatorTypeEnum.UPDATE.getOperator());
    }

    @Override
    public void delete(MapLabelDeleteRequest request) throws IOException {
        Path path = getMapLabelPath(request.getScenarioEditId());
        writeMapLabelFile(path,request.getId(),null,null,null,OperatorTypeEnum.DELETE.getOperator());
    }

    private void validateNameExist(String name,JSONArray jsonArray,String id) {
        if (ObjectUtil.isNull(jsonArray)) {
            return;
        }
        for (Object array : jsonArray) {
            JSONObject jsonObject = (JSONObject) array;
            String mapLabelId = jsonObject.get("id").toString();
            String mapLabelName = jsonObject.get("name").toString();

            if (mapLabelName.equals(name) && !mapLabelId.equals(id)) {
                throw new ServiceException("地图标注名称已存在");
            }
        }
    }

    private Path getMapLabelPath(String scenarioEditId) {
        String localCache = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        Path path = Paths.get(localCache, MAL_LABEL_FILE);
        PathUtil.createPath(path);
        return path;
    }

    private void writeMapLabelFile(Path path,String id, String name, String description,String pointSet,String operator) throws IOException {
        // 1.读取文件内容
        String mapLabelStr = FileUtil.readString(path.toAbsolutePath().toString(), Charset.defaultCharset());
        JSONArray jsonArray;
        if (StringUtils.isNotBlank(mapLabelStr)) {
            jsonArray = JSONArray.parseArray(mapLabelStr);
        } else {
            jsonArray = new JSONArray();
        }
        validateNameExist(name,jsonArray,id);

        if (OperatorTypeEnum.CREATE.getOperator().equals(operator)) {
            // 2.构建 JSON 数据
            JSONObject jsonObject = new JSONObject();
            jsonArray.add(jsonObject);
            jsonObject.put("id", id);
            jsonObject.put("name",name);
            jsonObject.put("description",description);
            jsonObject.put("point_set",pointSet);
        } else {
            Iterator<Object> iterator = jsonArray.iterator();
            while (iterator.hasNext()) {
                JSONObject jsonObject = (JSONObject)iterator.next();
                String mapLabelId = jsonObject.get("id").toString();
                if (!mapLabelId.equals(id)) {
                    continue;
                }
                if (OperatorTypeEnum.UPDATE.getOperator().equals(operator)) {
                    jsonObject.put("name",name);
                    jsonObject.put("description",description);
                    jsonObject.put("point_set",pointSet);
                } else if (OperatorTypeEnum.DELETE.getOperator().equals(operator)) {
                    iterator.remove();
                }
            }
        }


        // 3.写入文件
        Files.write(path,JSONObject.toJSONString(jsonArray).getBytes(StandardCharsets.UTF_8));
    }

}
