package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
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
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    private static final String FREQUENCY_PREFIX = "frequency=";
    private static final String POWER_PREFIX = "power=";
    private static final String BANDWIDTH_PREFIX = "bandwidth=";

    @Resource
    private IScenarioLinkRuleService scenarioLinkRuleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(String scenarioEditId, ScenarioLinkInfoEditRequest request) {
        JSONArray linkConfigArray = null;
        if (BaseUtils.isNotEmpty(request.getLinkInfoJson())) {
            JSONObject jsonObject = JSON.parseObject(request.getLinkInfoJson());
            linkConfigArray = jsonObject.getJSONArray("linkConfig");
            if (linkConfigArray == null) linkConfigArray = new JSONArray();
            ensureCommunicationTypeIncludes(scenarioEditId, linkConfigArray);
        }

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

        StringBuffer fileDataBuffer = new StringBuffer();
        for (int i = 0; i < linkConfigArray.size(); i++) {
            ScenarioLinkJsonBean linkConfig = linkConfigArray.getObject(i, ScenarioLinkJsonBean.class);
            List<Map<String, String>> linkTableData = linkConfig.getLinkTableData();
            List<Map<String, String>> platTableData = linkConfig.getPlatTableData();
            String fileData = appendLinkConfigData(platTableData, linkTableData, linkConfig.getLabel(), linkConfig.getLinkEditName());
            fileDataBuffer.append(fileData);
        }
        ScenarioNativeUtil.getInstance().EditFile(ScenarioCacheUtil.getNativeId(scenarioEditId), "comm_relation.txt", fileDataBuffer.toString());
    }

    private void ensureCommunicationTypeIncludes(String scenarioEditId, JSONArray linkConfigArray) {
        Set<String> communicationTypes = getCommunicationTypes(linkConfigArray);
        if (communicationTypes.isEmpty()) return;

        Path projectPath = Paths.get(ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId));
        Path includeFilePath = projectPath.resolve(Constants.SCENARIO_LINK_LIB_DIR_NAME);
        if (!Files.isRegularFile(includeFilePath)) {
            throw new ServiceException("想定未生成模型库引用文件，请先关联模型库");
        }

        try {
            List<String> includeLines = Files.readAllLines(includeFilePath, StandardCharsets.UTF_8);
            List<Path> libraryPaths = getLinkedLibraryPaths(projectPath, includeLines);
            boolean changed = false;
            for (String communicationType : communicationTypes) {
                Path communicationFile = findCommunicationFile(libraryPaths, communicationType);
                if (communicationFile == null) {
                    throw new ServiceException("关联模型库中不存在通信类型文件：" + communicationType + ".txt");
                }

                String relativePath = projectPath.relativize(communicationFile).toString().replace(File.separatorChar, '/');
                String includeLine = "include_once " + relativePath;
                boolean exists = includeLines.stream().anyMatch(line -> includeLine.equalsIgnoreCase(line.trim()));
                if (!exists) {
                    includeLines.add(includeLine);
                    changed = true;
                }
            }
            if (changed) {
                Files.write(includeFilePath, includeLines, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new ServiceException("写入通信类型引用失败：" + e.getMessage());
        }
    }

    private Set<String> getCommunicationTypes(JSONArray linkConfigArray) {
        Set<String> communicationTypes = new LinkedHashSet<>();
        if (linkConfigArray == null) return communicationTypes;

        for (int i = 0; i < linkConfigArray.size(); i++) {
            ScenarioLinkJsonBean linkConfig = linkConfigArray.getObject(i, ScenarioLinkJsonBean.class);
            if (linkConfig.getLinkTableData() == null) continue;
            for (Map<String, String> linkData : linkConfig.getLinkTableData()) {
                if (linkData == null) continue;
                for (String value : linkData.values()) {
                    if (value != null && value.trim().matches("(?i)^[a-z0-9-]+_COMM$")) {
                        communicationTypes.add(value.trim());
                    }
                }
            }
        }
        return communicationTypes;
    }

    private List<Path> getLinkedLibraryPaths(Path projectPath, List<String> includeLines) {
        List<Path> libraryPaths = new ArrayList<>();
        for (String line : includeLines) {
            String trimmedLine = line.trim();
            if (!trimmedLine.startsWith("file_path ")) continue;

            String libraryPathValue = trimmedLine.substring("file_path ".length()).trim();
            Path libraryPath = projectPath.resolve(libraryPathValue).normalize();
            if (libraryPath.startsWith(projectPath) && Files.isDirectory(libraryPath)) {
                libraryPaths.add(libraryPath);
            }
        }
        return libraryPaths;
    }

    private Path findCommunicationFile(List<Path> libraryPaths, String communicationType) throws IOException {
        String fileName = communicationType + ".txt";
        for (Path libraryPath : libraryPaths) {
            Path communicationDirectory = libraryPath.resolve("comms");
            if (!Files.isDirectory(communicationDirectory)) continue;

            try (java.util.stream.Stream<Path> files = Files.list(communicationDirectory)) {
                Path communicationFile = files
                        .filter(Files::isRegularFile)
                        .filter(file -> file.getFileName().toString().equalsIgnoreCase(fileName))
                        .findFirst()
                        .orElse(null);
                if (communicationFile != null) return communicationFile;
            }
        }
        return null;
    }

    private List<Path> getLinkedLibraryPaths(String scenarioEditId) {
        Path projectPath = Paths.get(ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId));
        Path includeFilePath = projectPath.resolve(Constants.SCENARIO_LINK_LIB_DIR_NAME);
        if (!Files.isRegularFile(includeFilePath)) return new ArrayList<>();

        try {
            List<String> includeLines = Files.readAllLines(includeFilePath, StandardCharsets.UTF_8);
            return getLinkedLibraryPaths(projectPath, includeLines);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private void fillCommunicationParameters(Map<String, String> linkTableMap,
                                             List<Path> libraryPaths,
                                             Map<String, Map<String, String>> parameterCache) {
        if (BaseUtils.isNotEmpty(linkTableMap.get("frequency"))
                && BaseUtils.isNotEmpty(linkTableMap.get("power"))
                && BaseUtils.isNotEmpty(linkTableMap.get("bandwidth"))) {
            return;
        }

        for (int index = 0; ; index++) {
            String key = "name" + index;
            if (!linkTableMap.containsKey(key)) return;

            String communicationType = linkTableMap.get(key);
            if (BaseUtils.isEmpty(communicationType)) continue;

            Map<String, String> parameters = parameterCache.computeIfAbsent(
                    communicationType, type -> readCommunicationParameters(libraryPaths, type));
            if (parameters.isEmpty()) continue;

            parameters.forEach((name, value) -> {
                if (BaseUtils.isEmpty(linkTableMap.get(name))) {
                    linkTableMap.put(name, value);
                }
            });
            return;
        }
    }

    private Map<String, String> readCommunicationParameters(List<Path> libraryPaths, String communicationType) {
        Map<String, String> parameters = new HashMap<>();
        try {
            Path communicationFile = findCommunicationFile(libraryPaths, communicationType);
            if (communicationFile == null) return parameters;

            boolean inTransmitter = false;
            for (String line : Files.readAllLines(communicationFile, StandardCharsets.UTF_8)) {
                String trimmedLine = line.trim();
                if ("transmitter".equalsIgnoreCase(trimmedLine)) {
                    inTransmitter = true;
                    continue;
                }
                if ("end_transmitter".equalsIgnoreCase(trimmedLine)) break;
                if (!inTransmitter) continue;

                putCommunicationParameter(parameters, trimmedLine, "frequency");
                putCommunicationParameter(parameters, trimmedLine, "power");
                putCommunicationParameter(parameters, trimmedLine, "bandwidth");
            }
        } catch (IOException ignored) {
            // 读取不到模型参数时保持原有返回结果，不影响链路关系回显。
        }
        return parameters;
    }

    private void putCommunicationParameter(Map<String, String> parameters, String line, String parameterName) {
        String content = line.split("#", 2)[0].trim();
        String[] parts = content.split("\\s+");
        if (parts.length >= 2 && parameterName.equalsIgnoreCase(parts[0])) {
            parameters.put(parameterName, parts[1]);
        }
    }

    private String appendLinkConfigData(List<Map<String, String>> platTableData,
                                        List<Map<String, String>> linkTableData,
                                        String label, String linkEditName) {
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < platTableData.size(); i++) {
            Map<String, String> platTableMap =  platTableData.get(i);
            Map<String, String> eqTypeMap = linkTableData.get(i);
            appendLinkRelation(buffer, platTableMap, eqTypeMap, label, linkEditName, false);
            appendLinkRelation(buffer, platTableMap, eqTypeMap, label, linkEditName, true);
        }
        return buffer.toString();
    }

    private void appendLinkRelation(StringBuffer buffer,
                                    Map<String, String> platTableMap,
                                    Map<String, String> linkTableMap,
                                    String label, String linkEditName,
                                    boolean reverse) {
        List<String> relationParts = new ArrayList<>();
        for (int index = 0; ; index++) {
            String key = "name" + index;
            if (!platTableMap.containsKey(key) && !linkTableMap.containsKey(key)) break;

            String platformName = platTableMap.get(key);
            String linkTypeName = linkTableMap.get(key);
            if (BaseUtils.isNotEmpty(platformName) && BaseUtils.isNotEmpty(linkTypeName)) {
                relationParts.add(platformName);
                relationParts.add(linkTypeName);
            }
        }
        if (relationParts.isEmpty()) return;

        if (reverse) {
            for (int index = relationParts.size() - 2; index >= 0; index -= 2) {
                appendRelationPart(buffer, relationParts.get(index), relationParts.get(index + 1));
            }
        } else {
            for (int index = 0; index < relationParts.size(); index += 2) {
                appendRelationPart(buffer, relationParts.get(index), relationParts.get(index + 1));
            }
        }
        buffer.append(",").append(label).append(",").append(linkEditName);
        // 链路参数属于通信组件模型，暂不写入 comm_relation.txt。
        // appendLinkParameters(buffer, linkTableMap);
        buffer.append("\n");
    }

    private void appendRelationPart(StringBuffer buffer, String platformName, String linkTypeName) {
        if (buffer.length() > 0 && buffer.charAt(buffer.length() - 1) != '\n') buffer.append(",");
        buffer.append(platformName).append(",").append(linkTypeName);
    }

    private void appendLinkParameters(StringBuffer buffer, Map<String, String> linkTableMap) {
        String frequency = linkTableMap.get("frequency");
        String power = linkTableMap.get("power");
        String bandwidth = linkTableMap.get("bandwidth");
        if (BaseUtils.isEmpty(frequency) || BaseUtils.isEmpty(power) || BaseUtils.isEmpty(bandwidth)) return;

        buffer.append(",").append(FREQUENCY_PREFIX).append(frequency).append("MHz");
        buffer.append(",").append(POWER_PREFIX).append(power).append("W");
        buffer.append(",").append(BANDWIDTH_PREFIX).append(bandwidth).append("MHz");
    }

    private boolean hasLinkParameters(String[] columns) {
        return columns.length >= 5
                && columns[columns.length - 3].startsWith(FREQUENCY_PREFIX)
                && columns[columns.length - 2].startsWith(POWER_PREFIX)
                && columns[columns.length - 1].startsWith(BANDWIDTH_PREFIX);
    }

    private int getLinkMetadataStartIndex(String[] columns) {
        return columns.length - (hasLinkParameters(columns) ? 5 : 2);
    }

    private String getParameterValue(String column, String prefix, String unit) {
        String value = column.substring(prefix.length()).trim();
        if (value.toLowerCase().endsWith(unit.toLowerCase())) {
            value = value.substring(0, value.length() - unit.length()).trim();
        }
        return value;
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

        List<Path> linkedLibraryPaths = getLinkedLibraryPaths(scenarioEditId);
        Map<String, Map<String, String>> communicationParameterCache = new HashMap<>();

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
        String data;
        try {
            data = LibResultUtil.handleStr(res);
        } catch (Exception e) {
            return null;
        }

        if (BaseUtils.isEmpty(data)) return null;

        String[] split = data.split("\n");

        Map<String, List<String>> configMap = new HashMap<>();
        for (String s : split) {
            String[] split1 = s.split(",");
            if (split1.length < 2) continue;

            int metadataStartIndex = getLinkMetadataStartIndex(split1);
            if (metadataStartIndex < 0) continue;
            String ruleName = split1[metadataStartIndex];
            String name = split1[metadataStartIndex + 1];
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
                int metadataStartIndex = getLinkMetadataStartIndex(lineSplit);
                Map<String, String> platTableMap = new HashMap<>();
                Map<String, String> linkTableMap = new HashMap<>();
                linkTableMap.put("name", "交战规则");
                for (int i = 0; i < metadataStartIndex; i++) {
                    int keyPre = i / 2;
                    if (i % 2 == 0) {
                        platTableMap.put("name" + keyPre, lineSplit[i]);
                    } else {
                        linkTableMap.put("name" + keyPre, lineSplit[i]);
                    }
                }
                ruleName = lineSplit[metadataStartIndex];
                if (hasLinkParameters(lineSplit)) {
                    linkTableMap.put("frequency", getParameterValue(lineSplit[lineSplit.length - 3], FREQUENCY_PREFIX, "MHz"));
                    linkTableMap.put("power", getParameterValue(lineSplit[lineSplit.length - 2], POWER_PREFIX, "W"));
                    linkTableMap.put("bandwidth", getParameterValue(lineSplit[lineSplit.length - 1], BANDWIDTH_PREFIX, "MHz"));
                }
                fillCommunicationParameters(linkTableMap, linkedLibraryPaths, communicationParameterCache);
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
