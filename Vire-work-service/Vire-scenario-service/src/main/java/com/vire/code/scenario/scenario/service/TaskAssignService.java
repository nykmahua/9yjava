package com.vire.code.scenario.scenario.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.enums.BehaviorNodeTypeEnum;
import com.vire.code.base.enums.BehaviorTypeEnum;
import com.vire.code.base.enums.OperatorTypeEnum;
import com.vire.code.base.feign.BehaviorFeignClient;
import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorParamInfoVO;
import com.vire.code.base.feign.entity.vo.MAtomicActionSchemeDo;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.utils.URLUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.dto.BehaviorTree;
import com.vire.code.scenario.scenario.entity.dto.BehaviorTreeWithPhaseDto;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioBehavior;
import com.vire.code.scenario.scenario.entity.vo.BehaviorTreeWithPhaseVo;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskAssignService {

    @Autowired
    private BehaviorFeignClient behaviorFeignClient;

    @Autowired
    private IScenarioBehaviorService scenarioBehaviorService;

    public static final String VAR_BLOCK_REGEX = "(?s)script_variables.*?end_script_variables";

    /**
     * 获取所有的任务行为树
     *
     * @return
     */
    public Map<String, List<BehaviorTreeWithPhaseVo>> allPlatformBehaviorPhases(String scenarioEditId) {
        String result = ScenarioNativeUtil.getInstance().GetPlatsBehaviorTreeLC(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<BehaviorTreeWithPhaseDto> phaseVos = LibResultUtil.handleList(result, BehaviorTreeWithPhaseDto.class);
        phaseVos = Objects.isNull(phaseVos) ? new ArrayList<>() : phaseVos;
        Map<String, List<BehaviorTreeWithPhaseVo>> target = new HashMap<>();
        for (BehaviorTreeWithPhaseDto dto : phaseVos) {
            List<BehaviorTreeWithPhaseVo> behaviorTree = dto.getPlatBehaviorTree();
            behaviorTree = Objects.isNull(behaviorTree) ? new ArrayList<>() : behaviorTree;
            behaviorTree = behaviorTree.stream().peek(a -> {
                a.setStartTime(dealTimeSection(a.getStartTime()));
                a.setEndTime(dealTimeSection(a.getEndTime()));
            }).filter(a -> Objects.nonNull(a.getStartTime()) && Objects.nonNull(a.getEndTime())).collect(Collectors.toList());
            target.put(dto.getPlatName(), behaviorTree);
        }
        return target;
    }

    /**
     *
     * @param scenarioEditId
     * @param platformName
     * @return
     */
    public List<BehaviorTreeWithPhaseVo> platformBehaviorTrees(String scenarioEditId, String platformName, String processName) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);

        ScenarioBehavior scenarioBehavior = scenarioBehaviorService.getScenarioBehavior(scenarioId,platformName,processName);
        if (ObjectUtil.isNull(scenarioBehavior)) {
            return Collections.emptyList();
        }

        BehaviorTreeWithPhaseVo behaviorTreeWithPhaseVo = new BehaviorTreeWithPhaseVo();
        behaviorTreeWithPhaseVo.setBehaviorJSON(scenarioBehavior.getBehaviorJson());
        behaviorTreeWithPhaseVo.setActionJson(scenarioBehavior.getBehaviorJson());
        behaviorTreeWithPhaseVo.setProcessorName(processName);
        behaviorTreeWithPhaseVo.setPlatName(platformName);
        behaviorTreeWithPhaseVo.setStartTime(scenarioBehavior.getStartTime());
        behaviorTreeWithPhaseVo.setEndTime(scenarioBehavior.getEndTime());
        return Collections.singletonList(behaviorTreeWithPhaseVo);
//
//        String result = ScenarioNativeUtil.getInstance().GetSinglePlatBTreeEditLC(ScenarioCacheUtil.getNativeId(scenarioEditId), platformName, processName);
//        List<BehaviorTree> behaviorTrees = LibResultUtil.handleList(result, BehaviorTree.class);
//
//        return behaviorTrees.stream().map(behaviorTree -> {
//            BehaviorTreeWithPhaseVo behaviorTreeWithPhaseVo = new BehaviorTreeWithPhaseVo();
//            behaviorTreeWithPhaseVo.setSchemeType(behaviorTree.getSchemeType());
//            behaviorTreeWithPhaseVo.setProcessorName(behaviorTree.getBehaviorTreeName());
//            behaviorTreeWithPhaseVo.setStartTime(behaviorTree.getStartTime());
//            behaviorTreeWithPhaseVo.setEndTime(behaviorTree.getEndTime());
//            behaviorTreeWithPhaseVo.setPlatName(platformName);
//            behaviorTreeWithPhaseVo.setActionJson(transferToActionJson(behaviorTree));
//            behaviorTreeWithPhaseVo.setBehaviorJSON(transferToActionJson(behaviorTree));
//            return behaviorTreeWithPhaseVo;
//        }).collect(Collectors.toList());
    }

    /**
     * 将引擎获取的behaviorTree转换为前端可识别的actionJson
     *
     * @param behaviorTree
     * @return
     */
    private String transferToActionJson(BehaviorTree behaviorTree) {
        String behaviorTreeName = behaviorTree.getBehaviorTreeName();
        List<BehaviorTree.BehaviorNode> behaviorNodes = behaviorTree.getBehaviorTreeNode();
        List<JSONObject> rootVariable = behaviorTree.getScriptVariable();
        int order = 1;
        JSONObject data = new JSONObject();
        data.put("processorName", behaviorTreeName);
        JSONArray nodes = new JSONArray();
        data.put("nodes", nodes);
        for (BehaviorTree.BehaviorNode node : behaviorNodes) {
            JSONObject tmp = new JSONObject();
            tmp.put("nodeId", node.getId());
            tmp.put("parentId", "root".equals(node.getType()) ? "root" : node.getParentId());

            tmp.put("nodeType", CommonConstants.behaviorNodeTypeMap.get(node.getType()));
            tmp.put("order", order++);
            tmp.put("nodeIndex", 1);

            tmp.put("nodeName", node.getName());
            tmp.put("nodeChineseName", node.getChineseName());
            if ("root".equals(node.getType())) {
                tmp.put("variables", rootVariable);
            } else {
                tmp.put("variables", node.getScriptVariable());
            }

            nodes.add(tmp);
        }
        return data.toJSONString();
    }

    private String dealTimeSection(String timeSec) {
        if (Objects.isNull(timeSec)) {
            return null;
        }
        String trim = timeSec.trim();
        String[] split = trim.split("\\s");
        if (split.length > 1) {
            String timeValue = split[0];
            long timeValueLong = Long.parseLong(timeValue);
            String timeUnit = split[1];
            String timeFinal = CommonConstants.timeUnitMap.get(timeUnit);
            if ("h".equals(timeFinal)) {
                return timeValueLong * 3600 + "";
            } else if ("m".equals(timeFinal)) {
                return timeValueLong * 60 + "";
            } else {
                return timeValueLong + "";
            }
        } else if (split.length == 1) {
            return split[0];
        } else {
            return null;
        }
    }

    public void reAssign(String scenarioEditId, TaskReAssignForm taskReAssignForm) {
        JSONObject data = new JSONObject();
        data.put("startTime", taskReAssignForm.getStartTime() + " s");
        data.put("endTime", taskReAssignForm.getEndTime() + " s");
        data.put("platformName", taskReAssignForm.getPlatformName());
        data.put("processorName", taskReAssignForm.getBehaviorTreeName());
        String result = ScenarioNativeUtil.getInstance().EditPlatsBehaviorTreeLC(ScenarioCacheUtil.getNativeId(scenarioEditId), JSON.toJSONString(data));
        LibResultUtil.validate(result);
    }

    public void updateTask(String scenarioEditId, TaskEditBehaviorTreeForm editBehaviorTreeForm) {
        List<TaskEditBehaviorTreeForm.NodeEdit> nodes = editBehaviorTreeForm.getNodes();
        if (CollectionUtil.isNotEmpty(nodes)) {
            nodes.forEach(a -> a.setNodeType(CommonConstants.behaviorNodeTypeMap2.get(a.getNodeType())));
        }
        String result = ScenarioNativeUtil.getInstance().EditBehaviorTreeLC(ScenarioCacheUtil.getNativeId(scenarioEditId), JSON.toJSONString(editBehaviorTreeForm));
        LibResultUtil.validate(result);
    }

    public void deleteTask(String scenarioEditId, TaskDeleteForm taskDeleteForm) {
        String result = ScenarioNativeUtil.getInstance().DeleteProcessorLC(ScenarioCacheUtil.getNativeId(scenarioEditId), taskDeleteForm.getPlatformName(), taskDeleteForm.getBehaviorTreeName());
        LibResultUtil.validate(result);
    }

    public void taskAssign(String scenarioEditId, TaskAssignForm taskAssignForm) {
        if (ObjectUtil.isNull(taskAssignForm.getBehaviorId()) && StrUtils.isBlank(taskAssignForm.getProcessorName())) {
            throw new ServiceException("参数错误");
        }
        BehaviorLibraryInfoVO behaviorLibraryInfoVO = null;
        String processorName = taskAssignForm.getProcessorName();
        if (ObjectUtil.isNotNull(taskAssignForm.getBehaviorId())) {
            behaviorLibraryInfoVO = ResultHandleUtil.handle(() -> behaviorFeignClient.getInfo(taskAssignForm.getBehaviorId()), ErrorConstants.BEHAVIOR_FEIGN_ERROR_MESSAGE);
            processorName = behaviorLibraryInfoVO.getBehaviorName();
        }
        processorName = processorName.toLowerCase();

        String behaviorParam = buildBehaviorParam(taskAssignForm.getStartTime(),taskAssignForm.getEndTime(),taskAssignForm.getActionJson(),taskAssignForm.getPlatformName(),processorName,behaviorLibraryInfoVO);
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        scenarioBehaviorService.saveOrUpdateScenarioBehavior(scenarioId,taskAssignForm.getPlatformName(),processorName,taskAssignForm.getActionJson(),taskAssignForm.getStartTime(),taskAssignForm.getEndTime());

        String result;
        if (ObjectUtil.isNotNull(taskAssignForm.getBehaviorId())) {
            result = ScenarioNativeUtil.getInstance().AddTask(ScenarioCacheUtil.getNativeId(scenarioEditId), behaviorParam);
        } else {
            result = ScenarioNativeUtil.getInstance().EditTaskParam(ScenarioCacheUtil.getNativeId(scenarioEditId),behaviorParam);
        }
        LibResultUtil.validate(result);
    }

    private String buildBehaviorParam(Long startTime,Long endTime, String actionJson,String platformName,String processName,BehaviorLibraryInfoVO behaviorLibraryInfoVO) {

        Map<String,String> variableMap = buildBehaviorVariableMap(actionJson,behaviorLibraryInfoVO);

        JSONObject data = new JSONObject();
        List<WSFScript> wsfScripts;

        // 新增时传
        if (ObjectUtil.isNotNull(behaviorLibraryInfoVO) && CollUtils.isNotEmpty(behaviorLibraryInfoVO.getScript())) {
            wsfScripts = CollUtils.filterToList(behaviorLibraryInfoVO.getScript(),item -> !item.getFileName().equals("setup.txt"));
            List<WSFScript> setupWSFScript = CollUtils.filterToList(behaviorLibraryInfoVO.getScript(),item -> item.getFileName().equals("setup.txt"));
            String script = setupWSFScript.get(0).getScript();
            data.put("procText",wsfScripts);
            data.put("setup",script);
        }

        data.put("startTime", startTime + " s");
        data.put("endTime", endTime + " s");
        data.put("platformName",platformName);
        data.put("variables",variableMap);
        data.put("processorName", ObjectUtil.isNotNull(behaviorLibraryInfoVO) ? behaviorLibraryInfoVO.getBehaviorName() : processName);
        data.put("behaviorType", 4);


        return JSON.toJSONString(data);
    }

    public void batchTaskAssign(String scenarioEditId, BatchTaskAssignForm taskAssignForm) {
        BehaviorLibraryInfoVO behaviorLibraryInfoVO = ResultHandleUtil.handle(() -> behaviorFeignClient.getInfo(taskAssignForm.getBehaviorId()), ErrorConstants.BEHAVIOR_FEIGN_ERROR_MESSAGE);
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        for (String platName : taskAssignForm.getPlatformNameList()) {
            scenarioBehaviorService.saveOrUpdateScenarioBehavior(scenarioId,platName,behaviorLibraryInfoVO.getBehaviorName(),taskAssignForm.getActionJson(),taskAssignForm.getStartTime(),taskAssignForm.getEndTime());
            String behaviorParam = buildBehaviorParam(taskAssignForm.getStartTime(), taskAssignForm.getEndTime(), taskAssignForm.getActionJson(), platName,behaviorLibraryInfoVO.getBehaviorName().toLowerCase(), behaviorLibraryInfoVO);
            String result = ScenarioNativeUtil.getInstance().AddTask(ScenarioCacheUtil.getNativeId(scenarioEditId), behaviorParam);
            LibResultUtil.validate(result);
        }
    }

    private List<WSFScript> buildWSFScript(List<WSFScript> script, Map<String, String> variableMap) {
        if (CollUtils.isEmpty(script)) {
            return script;
        }
        // 1.获取 setup 找到顶级节点
        List<WSFScript> setupWSFScripts = CollUtils.filterToList(script, item -> item.getFileName().equals("setup.txt"));
        if (CollUtils.isEmpty(setupWSFScripts)) {
            throw new ServiceException("setup文件未找到");
        }
        WSFScript wsfScript = setupWSFScripts.get(0);
        String setupContent = wsfScript.getScript();
        String[] split = setupContent.split(" ");
        String rootFileName = split[1];
        rootFileName = rootFileName.replace("\\","/");
        String[] fileSplit = rootFileName.split("/");
        loopRecursion(script,variableMap,fileSplit[fileSplit.length - 1]);
        return script;
    }

    private void loopRecursion(List<WSFScript> script, Map<String, String> variableMap, String rootFileName) {
        if (CollUtils.isEmpty(script)) {
            return;
        }
        for (WSFScript wsfScript : script) {
            String fileName = wsfScript.getFileName();
            String content = wsfScript.getScript();
            if (fileName.equals(rootFileName)) {
                String replaceScript = variableMap.get("root");
                content = content.replaceAll(VAR_BLOCK_REGEX,replaceScript);
                wsfScript.setScript(content);
            } else if (variableMap.containsKey(fileName)) {
                String replaceScript = variableMap.get(fileName);
                content = content.replaceAll(VAR_BLOCK_REGEX,replaceScript);
                wsfScript.setScript(content);
            }
            List<WSFScript> children = wsfScript.getChildren();
            loopRecursion(children,variableMap,rootFileName);
        }
    }


    private Map<String, String> buildBehaviorVariableMap(String actionJson, BehaviorLibraryInfoVO behaviorLibraryInfoVO) {
//        List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList = behaviorLibraryInfoVO.getBehaviorNodeLinkList();
//        Map<Long, List<BehaviorParamInfoVO>> behaviorNodeLinkParamMap = CollUtils.listToMap(behaviorNodeLinkList, BehaviorNodeLinkInfoVO::getId, BehaviorNodeLinkInfoVO::getVariables);
        Map<String,String> resultMap = new HashMap<>();
        JSONObject jsonObject = JSON.parseObject(actionJson);
        JSONArray nodes = jsonObject.getJSONArray("nodes");
        for (Object node : nodes) {
            JSONObject nodeJSON = (JSONObject) node;
            String parentId = nodeJSON.getString("parentId");
            JSONArray variables = nodeJSON.getJSONArray("variables");
            Long nodeId = nodeJSON.getLong("nodeId");
            Integer nodeType = nodeJSON.getInteger("nodeType");
            if (variables == null || variables.isEmpty()) {
                continue;
            }
            String variableStr = buildVariable(variables);
            if ("root".equals(parentId)) {
                resultMap.put("root",variableStr);
                continue;
            }
            if (!nodeJSON.containsKey("nodeName")) {
                continue;
            }
            String nodeName = nodeJSON.getString("nodeName");
            resultMap.put(nodeName,variableStr);
        }
        return resultMap;
    }

    private String buildVariable(JSONArray variables) {
        if (ObjectUtil.isNull(variables) || variables.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("script_variables").append("\n").append("  ");
        for (Object variable : variables) {
            JSONObject varJSON = (JSONObject) variable;
            String declaration = varJSON.getString("declaration");

            String value = varJSON.getString("value");
            if (StrUtils.isBlank(value)) {
                continue;
            }
            sb.append(declaration).append(" = ").append(value).append(";\n");
        }
        sb.append("end_script_variables");
        return sb.toString();
    }

    public void batchDeleteTask(String scenarioEditId, BatchTaskDeleteForm taskDeleteForm) {
        for (String platName : taskDeleteForm.getPlatformNameList()) {
            Map<String, List<BehaviorTreeWithPhaseVo>> stringListMap = allPlatformBehaviorPhases(scenarioEditId);
            List<BehaviorTreeWithPhaseVo> behaviorTreeWithPhaseVos = stringListMap.get(platName);
            if (!CollectionUtils.isEmpty(behaviorTreeWithPhaseVos)) {
                for (BehaviorTreeWithPhaseVo behaviorTreeWithPhaseVo : behaviorTreeWithPhaseVos) {
                    String processorName = behaviorTreeWithPhaseVo.getProcessorName();
                    String result = ScenarioNativeUtil.getInstance().DeleteProcessorLC(ScenarioCacheUtil.getNativeId(scenarioEditId), platName, processorName);
                    LibResultUtil.validate(result);
                }
            }
        }
    }
}
