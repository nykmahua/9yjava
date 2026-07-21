package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkInfo;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoInfoVO;
import com.vire.code.scenario.scenario.enums.FileOptionEnum;
import com.vire.code.scenario.scenario.mapper.ScenarioLinkInfoMapper;
import com.vire.code.scenario.scenario.service.IScenarioLinkInfoService;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.utils.BaseUtils;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定-链路设置表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 15:18:48
 */
@Service
public class ScenarioLinkInfoServiceImpl extends ServiceImpl<ScenarioLinkInfoMapper, ScenarioLinkInfo> implements IScenarioLinkInfoService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(String scenarioEditId, ScenarioLinkInfoEditRequest request) {
        ScenarioLinkInfo scenarioLinkInfo = BeanUtil.toBean(request,ScenarioLinkInfo.class);
        scenarioLinkInfo.setId(null);
        this.remove(new QueryWrapper<ScenarioLinkInfo>().lambda().eq(ScenarioLinkInfo::getScenarioId, scenarioLinkInfo.getScenarioId()));

        saveOrUpdate(scenarioLinkInfo);
        // TODO C++接口调用

        // 创建新空白文件覆盖
        String createFileRes = ScenarioNativeUtil.getInstance().ChangeDirOrFile(
                ScenarioCacheUtil.getNativeId(scenarioEditId),
                FileOptionEnum.CreateFile.ordinal(),
                "mmLink_9Y.txt",
                "mmLink_9Y.txt");
        LibResultUtil.validate(createFileRes);

        if (BaseUtils.isEmpty(request.getLinkInfoJson())) return;

        JSONObject jsonObject = JSON.parseObject(request.getLinkInfoJson());
        StringBuffer fileDataBuffer = new StringBuffer();
        JSONArray linkConfigArray = jsonObject.getJSONArray("linkConfig");
        for (int i = 0; i < linkConfigArray.size(); i++) {
            ScenarioLinkJsonBean linkConfig = linkConfigArray.getObject(i, ScenarioLinkJsonBean.class);
            List<Map<String, String>> linkTableData = linkConfig.getLinkTableData();
            List<Map<String, String>> platTableData = linkConfig.getPlatTableData();
            String fileData = appendLinkConfigData(platTableData, linkTableData);
            fileDataBuffer.append(fileData);
        }
        ScenarioNativeUtil.getInstance().EditFile(ScenarioCacheUtil.getNativeId(scenarioEditId), "mmLink_9Y.txt", fileDataBuffer.toString());
    }

    private String appendLinkConfigData(List<Map<String, String>> platTableData, List<Map<String, String>> linkTableData) {
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < platTableData.size(); i++) {
            Map<String, String> platTableMap =  platTableData.get(i);
            Map<String, String> eqTypeMap = linkTableData.get(i);
            for (int j = 0; j < platTableMap.size(); j++) {
                String platName1 = platTableMap.get("name" + j);
                String eqTypeName1 = eqTypeMap.get("name" + j);
                if (BaseUtils.isNotEmpty(platName1) && BaseUtils.isNotEmpty(eqTypeName1)) {
                    if (j != 0) {
                        buffer.append(",");
                    }
                    buffer.append(platName1).append(",").append(eqTypeName1);
                }
            }
            buffer.append("\n");
        }
        return buffer.toString();
    }

    @Override
    public ScenarioLinkInfoVO getInfoFromScenario(Long scenarioId, String scenarioEditId) {
        List<ScenarioLinkInfo> list = this.list(new QueryWrapper<ScenarioLinkInfo>().lambda().eq(ScenarioLinkInfo::getScenarioId, scenarioId));
        List<ScenarioLinkInfoVO> resultList = BeanUtil.copyToList(list,ScenarioLinkInfoVO.class);
        if (BaseUtils.isEmpty(resultList)) {
            return null;
        }
        ScenarioLinkInfoVO scenarioLinkInfoVO = resultList.get(0);
//        String linkInfoJson = scenarioLinkInfoVO.getLinkInfoJson();
//        if (BaseUtils.isEmpty(linkInfoJson)) {
//            return scenarioLinkInfoVO;
//        }
//
//        JSONObject jsonObject = JSON.parseObject(linkInfoJson);
//        JSONArray linkConfigArray = jsonObject.getJSONArray("linkConfig");
//        if (BaseUtils.isEmpty(linkConfigArray)) {
//            return scenarioLinkInfoVO;
//        }
//
//        String res = ScenarioNativeUtil.getInstance().GetFilePath(ScenarioCacheUtil.getNativeId(scenarioEditId), "mmLink_9Y.txt");
//        try {
//            LibResultUtil.handleStr(res);
//        } catch (Exception e) {
//            return null;
//        }
//        for (int i = 0; i < linkConfigArray.size(); i++) {
//            JSONObject linkConfig = linkConfigArray.getJSONObject(0);
//        }
//
//        if (BaseUtils.isEmpty(res)) return null;
//
//        String[] split = res.split("\n");
//        List<Map<String, String>> platTableData = new ArrayList<>();
//        List<Map<String, String>> linkTableData = new ArrayList<>();
//        for (String line : split) {
//            String[] items = line.split(",");
//            Map<String, String> platTableMap = new HashMap<>();
//            Map<String, String> linkTableMap = new HashMap<>();
//            linkTableMap.put("name", "交战规则");
//            for (int i = 0; i < items.length; i++) {
//                int keyPre = i / 2;
//                if (i % 2 == 0) {
//                    platTableMap.put("name" + keyPre, items[i]);
//                } else {
//                    linkTableMap.put("name" + keyPre, items[i]);
//                }
//            }
//            platTableData.add(platTableMap);
//            linkTableData.add(linkTableMap);
//        }
//
//        linkConfig.put("platTableData", platTableData);
//        linkConfig.put("linkTableData", linkTableData);
//
//        jsonObject.put("linkConfig", linkConfig);
//
//        scenarioLinkInfoVO.setLinkInfoJson(JSON.toJSONString(jsonObject));

        return scenarioLinkInfoVO;
    }

}
