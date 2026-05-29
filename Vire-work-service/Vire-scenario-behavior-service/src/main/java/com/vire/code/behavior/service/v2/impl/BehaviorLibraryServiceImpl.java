package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.constants.DefaultBehaviorPathConstant;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorValidateScriptRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.model.v2.BehaviorScriptFile;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;
import com.vire.code.base.feign.entity.vo.BehaviorParamInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkTree;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.mapper.v2.BehaviorLibraryMapper;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.service.v2.IBehaviorScriptFileService;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import com.vire.code.behavior.utils.BehaviorScriptUtils;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

import static com.vire.code.behavior.utils.AnalysisBehaviorFileUtil.SET_UP;

/**
 * <p>
 * 行为库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Slf4j
@Service
public class BehaviorLibraryServiceImpl extends ServiceImpl<BehaviorLibraryMapper, BehaviorLibrary> implements IBehaviorLibraryService {

    @Resource
    private IBehaviorNodeLinkService behaviorNodeLinkService;

    @Resource
    private BehaviorScriptUtils behaviorScriptUtils;

    @Resource
    private IBehaviorParamService behaviorParamService;

    @Resource
    private IBehaviorScriptFileService behaviorScriptFileService;




    @Override
    public BehaviorLibraryInfoVO getInfo(Long id) {
        BehaviorLibrary behaviorLibrary = validateExist(id);
        Map<Long, List<BehaviorNodeLinkInfoVO>> behaviorNodeLinkMap = behaviorNodeLinkService.selectMapByBehaviorIds(Collections.singletonList(behaviorLibrary.getId()));
        List<BehaviorLibraryVO> behaviorLibraryVOList = buildBehaviorLibraryVO(Collections.singletonList(behaviorLibrary), behaviorNodeLinkMap);
        if (CollUtils.isEmpty(behaviorLibraryVOList)) {
            return null;
        }
        BehaviorLibraryInfoVO bean = BeanUtil.toBean(behaviorLibraryVOList.get(0), BehaviorLibraryInfoVO.class);
        List<BehaviorParam> behaviorParams = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(id, BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());
        List<BehaviorParamInfoVO> behaviorParamInfoVOS = BeanUtil.copyToList(behaviorParams, BehaviorParamInfoVO.class);
        bean.setVariables(behaviorParamInfoVOS);
        bean.setOriginalScript(behaviorLibrary.getScript());
        return bean;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BehaviorLibrarySaveRequest request) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .eq(BehaviorLibrary::getBehaviorName,request.getBehaviorName())
                .eq(BehaviorLibrary::getGroupId,request.getGroupId());
        if (count(queryWrapper) > 0) {
            return null;
        }
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        if (CollUtils.isNotEmpty(request.getTags())) {
            behaviorLibrary.setTags(JSON.toJSONString(request.getTags()));
        }
        behaviorLibrary.setUniqueId(UUID.randomUUID().toString());
        // 初始化行为脚本
        initBehaviorScript(behaviorLibrary);
        save(behaviorLibrary);

        // 初始化脚本目录
        initDefaultBehaviorScriptFile(behaviorLibrary,request.getIsExportOperator());

        // 保存行为参数
        behaviorParamService.saveBehaviorParam(request.getVariables(),behaviorLibrary.getId(), BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());
        return behaviorLibrary.getId();
    }

    private void initBehaviorScript(BehaviorLibrary behaviorLibrary) {
        if (StrUtils.isNotBlank(behaviorLibrary.getScript())) {
            return;
        }
        DSLBlock block = new DSLBlock();
        block.setName("processor " + AnalysisBehaviorFileUtil.PROCESSOR_NAME_PLACEHOLDER + " WSF_SCRIPT_PROCESSOR");
        behaviorLibrary.setScript(block.format(0));
    }

    private void initDefaultBehaviorScriptFile(BehaviorLibrary behaviorLibrary,boolean isExportOperator) {
        // 导入操作跳过（导入时已经初始化文件目录）
        if (isExportOperator) {
            return;
        }
        boolean exist = behaviorScriptFileService.validateExist(behaviorLibrary.getId(),behaviorLibrary.getId(),BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());
        if (exist) {
            return;
        }

        // 行为名称包含中文使用 UUID 作为文件名称
        String fileName = behaviorLibrary.getBehaviorName();
        if (StrUtils.hasChinese(behaviorLibrary.getBehaviorName())) {
            fileName = UUID.randomUUID().toString();
        }
        String fullPath = DefaultBehaviorPathConstant.DEFAULT_BEHAVIOR_PATH + fileName + ".txt";
        String includeContent = "include_once " + fullPath;
        behaviorScriptFileService.create(fullPath,behaviorLibrary.getId(),behaviorLibrary.getId(),BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType(), null);
        behaviorScriptFileService.create(SET_UP,behaviorLibrary.getId(),behaviorLibrary.getId(),BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType(), includeContent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BehaviorLibraryEditRequest request) {
        validateNameExist(request.getBehaviorName(),request.getId(),request.getGroupId());
        validateExist(request.getId());
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        if (CollUtils.isNotEmpty(request.getTags())) {
            behaviorLibrary.setTags(JSON.toJSONString(request.getTags()));
        }
        updateById(behaviorLibrary);

        behaviorParamService.updateBehaviorParam(request.getVariables(),request.getId(),BehaviorParamBusinessTypeEnum.NODE.getBusinessType());
    }

    private void validateNameExist(String name,Long id,Long groupId) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .eq(BehaviorLibrary::getBehaviorName,name)
                .eq(BehaviorLibrary::getGroupId,groupId)
                .ne(ObjectUtil.isNotNull(id),BehaviorLibrary::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为库名称已存在");
        }
    }

    @Override
    public BehaviorLibrary validateExist(Long id) {
        BehaviorLibrary behaviorLibrary = getById(id);
        if (ObjectUtil.isNull(behaviorLibrary)) {
            throw new ServiceException("行为库不存在");
        }
        return behaviorLibrary;
    }

    @Override
    public void validateBehavior(BehaviorValidateScriptRequest validateScriptRequest) {

    }

    @Override
    public void deleteByGroupId(Long groupId) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .eq(BehaviorLibrary::getGroupId, groupId);
        remove(queryWrapper);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public List<BehaviorLibrary> selectListByKeyword(String keyword) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .and(StrUtils.isNotBlank(keyword),item -> item.like(BehaviorLibrary::getBehaviorName,keyword).or().like(BehaviorLibrary::getTags,keyword));
        return list(queryWrapper);
    }

    @Override
    public Map<Long, List<BehaviorLibraryVO>> selectMapByKeyword(String keyword) {
        List<BehaviorLibrary> behaviorLibraryList = selectListByKeyword(keyword);
        if (CollUtils.isEmpty(behaviorLibraryList)) {
            return Collections.emptyMap();
        }
        List<Long> behaviorIds = CollUtils.mapToList(behaviorLibraryList, BehaviorLibrary::getId);
        Map<Long,List<BehaviorNodeLinkInfoVO>> behaviorNodeLinkMap = behaviorNodeLinkService.selectMapByBehaviorIds(behaviorIds);

        List<BehaviorLibraryVO> behaviorLibraryVOList = buildBehaviorLibraryVO(behaviorLibraryList,behaviorNodeLinkMap);
        return CollUtils.groupBy(behaviorLibraryVOList,BehaviorLibraryVO::getGroupId);
    }

    private List<BehaviorLibraryVO> buildBehaviorLibraryVO(List<BehaviorLibrary> behaviorLibraryList,Map<Long,List<BehaviorNodeLinkInfoVO>> behaviorNodeLinkMap) {
        if (CollUtils.isEmpty(behaviorLibraryList)) {
            return Collections.emptyList();
        }
        List<BehaviorLibraryVO> result = new ArrayList<>();
        BehaviorLibraryVO behaviorLibraryVO;
        for (BehaviorLibrary behaviorLibrary : behaviorLibraryList) {
            List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList = behaviorNodeLinkMap.get(behaviorLibrary.getId());
            List<Long> nodeLinkIdList = CollUtils.mapToList(behaviorNodeLinkList, BehaviorNodeLinkInfoVO::getId);
            Map<Long, BehaviorScriptFile> behaviorScriptFileMap = behaviorScriptFileService.selectMapByBusinessIdAndBusinessType(nodeLinkIdList,BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType(),behaviorLibrary.getId());

            behaviorLibraryVO = convertBehaviorLibraryVO(behaviorLibrary);
            result.add(behaviorLibraryVO);

            behaviorLibraryVO.setBehaviorNodeLinkList(behaviorNodeLinkList);

            String behaviorJSON = buildBehaviorJSON(behaviorLibrary, behaviorNodeLinkList,behaviorScriptFileMap);
            behaviorLibraryVO.setBehaviorJSON(behaviorJSON);

//            BehaviorNodeLinkTree behaviorNodeLinkTree = buildBehaviorNodeLinkTree(behaviorNodeLinkList);
//            behaviorLibraryVO.setBehaviorNodeLinkTree(behaviorNodeLinkTree);
            List<WSFScript> script = buildBehaviorScript(behaviorLibrary);
            behaviorLibraryVO.setScript(script);

            List<String> tags = JSON.parseArray(behaviorLibrary.getTags(), String.class);
            behaviorLibraryVO.setTags(tags);
        }
        return result;
    }

    private BehaviorLibraryVO convertBehaviorLibraryVO(BehaviorLibrary behaviorLibrary) {
        BehaviorLibraryVO behaviorLibraryVO = new BehaviorLibraryVO();
        behaviorLibraryVO.setId(behaviorLibrary.getId());
        behaviorLibraryVO.setBehaviorName(behaviorLibrary.getBehaviorName());
        behaviorLibraryVO.setBehaviorType(behaviorLibrary.getBehaviorType());
        behaviorLibraryVO.setGroupId(behaviorLibrary.getGroupId());
        behaviorLibraryVO.setUniqueId(behaviorLibrary.getUniqueId());
        return behaviorLibraryVO;
    }

    private BehaviorNodeLinkTree buildBehaviorNodeLinkTree(List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList) {
        if (CollUtils.isEmpty(behaviorNodeLinkList)) {
            BehaviorNodeLinkTree behaviorNodeLinkTree = new BehaviorNodeLinkTree();
            behaviorNodeLinkTree.setNodeName("ROOT");
            behaviorNodeLinkTree.setNodeNameCn("ROOT");
            behaviorNodeLinkTree.setUniqueId(UUID.randomUUID().toString());
            return behaviorNodeLinkTree;
        }
        List<BehaviorNodeLinkTree> behaviorNodeLinkTrees = BeanUtil.copyToList(behaviorNodeLinkList, BehaviorNodeLinkTree.class);
        behaviorNodeLinkTrees = behaviorNodeLinkService.doBuildBehaviorNodeLinkTree(behaviorNodeLinkTrees);
        // 只会存在一个根节点
        return behaviorNodeLinkTrees.get(0);
    }


    private List<WSFScript> buildBehaviorScript(BehaviorLibrary behaviorLibrary) {
        return behaviorScriptUtils.previewScript(behaviorLibrary.getId());
    }

    private String buildBehaviorJSON(BehaviorLibrary behaviorLibrary,List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList,Map<Long, BehaviorScriptFile> behaviorScriptFileMap) {
        JSONObject behaviorJSON = new JSONObject();

        behaviorJSON.put("processorType",behaviorLibrary.getBehaviorType());
        behaviorJSON.put("processorName",behaviorLibrary.getBehaviorName());
        List<BehaviorParam> behaviorParams = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(behaviorLibrary.getId(), BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());

        JSONArray nodeArray = buildBehaviorNodeJSON(behaviorNodeLinkList,behaviorScriptFileMap,behaviorParams);
        behaviorJSON.put("nodes",nodeArray);

        return JSONObject.toJSONString(behaviorJSON);
    }

    private JSONArray buildBehaviorNodeJSON(List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList,Map<Long, BehaviorScriptFile> behaviorScriptFileMap,List<BehaviorParam> behaviorParams) {
        if (ObjectUtil.isNull(behaviorNodeLinkList)) {
            return new JSONArray();
        }
        JSONArray nodeArray = new JSONArray();
        JSONObject nodeJSON;
        for (BehaviorNodeLinkInfoVO behaviorNodeLink : behaviorNodeLinkList) {
            nodeJSON = new JSONObject();
            nodeArray.add(nodeJSON);
            nodeJSON.put("nodeName",behaviorNodeLink.getNodeName());
            nodeJSON.put("nodeChineseName",behaviorNodeLink.getNodeNameCn());
            nodeJSON.put("nodeType",behaviorNodeLink.getNodeType());
            nodeJSON.put("nodeId",behaviorNodeLink.getId());
            nodeJSON.put("parentId",behaviorNodeLink.getParentId());
            nodeJSON.put("order",behaviorNodeLink.getOrder());
            nodeJSON.put("originalScript",behaviorNodeLink.getScript());
            nodeJSON.put("scriptFileId","");
            if (behaviorScriptFileMap.containsKey(behaviorNodeLink.getId())) {
                BehaviorScriptFile behaviorScriptFile = behaviorScriptFileMap.get(behaviorNodeLink.getId());
                nodeJSON.put("scriptFileId",behaviorScriptFile.getId());
            }

            Long parentId = behaviorNodeLink.getParentId();
            if (parentId == 0L) {
                List<BehaviorParamInfoVO> behaviorParamInfos = BeanUtil.copyToList(behaviorParams, BehaviorParamInfoVO.class);
                buildBehaviorParam(nodeJSON,behaviorParamInfos);
            } else {
                buildBehaviorParam(nodeJSON,behaviorNodeLink.getVariables());
            }

        }
        nodeArray.sort(Comparator.comparing(o -> ((JSONObject)o).getInteger("order")));
        return nodeArray;
    }

    private void buildBehaviorParam(JSONObject nodeJSON, List<BehaviorParamInfoVO> variables) {
        if (CollUtils.isEmpty(variables)) {
            return;
        }
        JSONArray jsonArray = doBuildBehaviorParam(variables);

        nodeJSON.put("variables",jsonArray);
    }

    private JSONArray doBuildBehaviorParam(List<BehaviorParamInfoVO> variables) {
        JSONArray jsonArray = new JSONArray();
        JSONObject variablesJSON;
        for (BehaviorParamInfoVO variable : variables) {
            variablesJSON = new JSONObject();
            jsonArray.add(variablesJSON);
            variablesJSON.put("label",variable.getLabel() == null ? "" : variable.getLabel());
            variablesJSON.put("type",variable.getParamType());
            variablesJSON.put("declaration",variable.getParamName());
            variablesJSON.put("isExtern",("0").equals(variable.getIsEditable()) ? "false" : "true");
            variablesJSON.put("value",variable.getParamValue());
            variablesJSON.put("unit",variable.getParamUnit() == null ? "" : variable.getParamUnit());
            variablesJSON.put("min","");
            variablesJSON.put("max","");
        }
        return jsonArray;
    }
}
