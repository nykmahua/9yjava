package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkInfo;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkRule;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoVO;
import com.vire.code.scenario.scenario.enums.FileOptionEnum;
import com.vire.code.scenario.scenario.mapper.ScenarioLinkInfoMapper;
import com.vire.code.scenario.scenario.service.IScenarioLinkInfoService;
import com.vire.code.scenario.scenario.service.IScenarioLinkRuleService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.utils.BaseUtils;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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

    @Resource
    private IScenarioLinkRuleService scenarioLinkRuleService;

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
                "comm_relation.txt",
                "comm_relation.txt");
        LibResultUtil.validate(createFileRes);

        if (BaseUtils.isEmpty(request.getLinkInfoJson())) return;

        JSONObject jsonObject = JSON.parseObject(request.getLinkInfoJson());
        StringBuffer fileDataBuffer = new StringBuffer();
        JSONArray linkConfigArray = jsonObject.getJSONArray("linkConfig");
        for (int i = 0; i < linkConfigArray.size(); i++) {
            ScenarioLinkJsonBean linkConfig = linkConfigArray.getObject(i, ScenarioLinkJsonBean.class);
            List<Map<String, String>> linkTableData = linkConfig.getLinkTableData();
            List<Map<String, String>> platTableData = linkConfig.getPlatTableData();
            String fileData = appendLinkConfigData(platTableData, linkTableData, linkConfig.getLabel(), linkConfig.getLinkEditName());
            fileDataBuffer.append(fileData);
        }
        ScenarioNativeUtil.getInstance().EditFile(ScenarioCacheUtil.getNativeId(scenarioEditId), "comm_relation.txt", fileDataBuffer.toString());
    }

    private String appendLinkConfigData(List<Map<String, String>> platTableData,
                                        List<Map<String, String>> linkTableData,
                                        String label, String linkEditName) {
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
            buffer.append(",").append(label).append(",").append(linkEditName);
            buffer.append("\n");
        }
        return buffer.toString();
    }

    @Override
    public ScenarioLinkInfoVO getInfoFromScenario(Long scenarioId, String scenarioEditId) {
//        List<ScenarioLinkInfo> list = this.list(new QueryWrapper<ScenarioLinkInfo>().lambda().eq(ScenarioLinkInfo::getScenarioId, scenarioId));
//        List<ScenarioLinkInfoVO> resultList = BeanUtil.copyToList(list,ScenarioLinkInfoVO.class);
//        if (BaseUtils.isEmpty(resultList)) {
//            return null;
//        }
//        ScenarioLinkInfoVO scenarioLinkInfoVO = resultList.get(0);

        ScenarioLinkInfoVO scenarioLinkInfoVO = new ScenarioLinkInfoVO();
        scenarioLinkInfoVO.setScenarioId(scenarioId);

        // 取规则模板的表头数据
        List<ScenarioLinkRule> rules = scenarioLinkRuleService.list();
        Map<String, List<String>> ruleMap = new HashMap<>();
        for (ScenarioLinkRule rule : rules) {
            JSONArray ruleJsons = JSON.parseArray(rule.getRuleJson());
            JSONObject ruleJson = ruleJsons.getJSONObject(0);
            String ruleName = ruleJson.getString("label");
            JSONObject table = ruleJson.getJSONObject("table");
            JSONArray projectNames = table.getJSONArray("projectNames");
            List<String> names = new ArrayList<>();
            for (int i = 0; i < projectNames.size(); i++) {
                JSONObject projectName = projectNames.getJSONObject(i);
                String name = projectName.getString("name");
                names.add(name);
            }
            ruleMap.put(ruleName, names);
        }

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

        String res = ScenarioNativeUtil.getInstance().GetFilePath(ScenarioCacheUtil.getNativeId(scenarioEditId), "comm_relation.txt");
        try {
            LibResultUtil.handleStr(res);
        } catch (Exception e) {
            return null;
        }

        if (BaseUtils.isEmpty(res)) return null;

        JSONObject jsonObject = JSON.parseObject(res);
        String data = jsonObject.getString("data");

        String[] split = data.split("\n");

        Map<String, List<String>> configMap = new HashMap<>();
        for (String s : split) {
            String[] split1 = s.split(",");
            if (BaseUtils.isEmpty(split1)) continue;

            String name = split1[split1.length - 1];
            String ruleName = split1[split1.length - 2];
            if (!ruleMap.containsKey(ruleName)) continue;

            List<String> configs = configMap.getOrDefault(name, new ArrayList<>());
            configs.add(s);
            configMap.put(name, configs);
        }

        List<ScenarioLinkJsonBean> linkConfigs = new ArrayList();
        configMap.entrySet().forEach(entry -> {
            ScenarioLinkJsonBean linkConfig = new ScenarioLinkJsonBean();
            List<Map<String, String>> platTableData = new ArrayList<>();
            List<Map<String, String>> linkTableData = new ArrayList<>();
            String ruleName = "";
            for (String s : entry.getValue()) {
                String[] lineSplit = s.split(",");
                Map<String, String> platTableMap = new HashMap<>();
                Map<String, String> linkTableMap = new HashMap<>();
                linkTableMap.put("name", "交战规则");
                for (int i = 0; i < lineSplit.length; i++) {
                    if (i == lineSplit.length - 1) continue;
                    if (i == lineSplit.length - 2) {
                        ruleName = lineSplit[i];
                    }
                    int keyPre = i / 2;
                    if (i % 2 == 0) {
                        platTableMap.put("name" + keyPre, lineSplit[i]);
                    } else {
                        linkTableMap.put("name" + keyPre, lineSplit[i]);
                    }
                }
                platTableData.add(platTableMap);
                linkTableData.add(linkTableMap);

            }

            linkConfig.setPlatTableData(platTableData);
            linkConfig.setLinkTableData(linkTableData);
            linkConfig.setLabel(ruleName);
            linkConfig.setLinkEditName(entry.getKey());

            List<String> propertyNames = ruleMap.get(ruleName);

            List<Map<String,String>> platTableDataColumnList = new ArrayList<>();
            List<Map<String,String>> linkTableDataColumnList = new ArrayList<>();

            for (int i = 0; i < propertyNames.size(); i++) {
                Map<String,String> platTableDataColumn = new  HashMap<>();
                Map<String,String> linkTableDataColumn = new  HashMap<>();
                String name = propertyNames.get(i);

                platTableDataColumn.put("label",  name);
                linkTableDataColumn.put("label",  name);

                platTableDataColumn.put("prop",  "name" + i);
                linkTableDataColumn.put("prop",  "name" + i);

                platTableDataColumnList.add(platTableDataColumn);
                linkTableDataColumnList.add(linkTableDataColumn);
            }
            linkConfig.setPlatTableDataColumnList(platTableDataColumnList);
            linkConfig.setLinkTableDataColumnList(linkTableDataColumnList);
            linkConfigs.add(linkConfig);
        });
        JSONObject object = new JSONObject();
        object.put("linkConfig", linkConfigs);
        scenarioLinkInfoVO.setLinkInfoJson(JSON.toJSONString(object));
//        scenarioLinkInfoVO.setId(1L);
        return scenarioLinkInfoVO;
    }

}
