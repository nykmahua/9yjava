package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.DSLBlock;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.base.feign.entity.vo.BehaviorParamInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamVO;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryVO;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.mapper.v2.NodeLibraryMapper;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.vire.code.behavior.utils.AnalysisBehaviorFileUtil.*;

/**
 * <p>
 * 节点库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Service
public class NodeLibraryServiceImpl extends ServiceImpl<NodeLibraryMapper, NodeLibrary> implements INodeLibraryService {

    @Resource
    private IBehaviorParamService behaviorParamService;

    @Override
    public NodeLibraryInfoVO getInfo(Long id) {
        NodeLibrary nodeLibrary = validateExist(id);
        NodeLibraryInfoVO nodeLibraryInfoVO = BeanUtil.toBean(nodeLibrary, NodeLibraryInfoVO.class);
        List<BehaviorParam> behaviorParamList = behaviorParamService.getInfo(nodeLibraryInfoVO.getId(),BehaviorParamBusinessTypeEnum.NODE.getBusinessType());
        List<BehaviorParamInfoVO> paramInfoList = BeanUtil.copyToList(behaviorParamList, BehaviorParamInfoVO.class);
        nodeLibraryInfoVO.setVariables(paramInfoList);

        String content = buildNodeScript(nodeLibrary, behaviorParamList);
        nodeLibraryInfoVO.setScript(content);
        return nodeLibraryInfoVO;
    }

    @Override
    public Long create(NodeLibrarySaveRequest request) {
        validateNameExist(request.getNodeName(),null,request.getGroupId());
        NodeLibrary nodeLibrary = BeanUtil.toBean(request,NodeLibrary.class);
        if (CollUtils.isNotEmpty(request.getTags())) {
            String tags = JSON.toJSONString(request.getTags());
            nodeLibrary.setTags(tags);
        }
        // 如果中文名称为空默认使用英文名称
        if (StrUtils.isBlank(request.getNodeNameCn())) {
            nodeLibrary.setNodeNameCn(request.getNodeName());
        }
        nodeLibrary.setUniqueId(UUID.randomUUID().toString());

        save(nodeLibrary);

        behaviorParamService.saveBehaviorParam(request.getVariables(),nodeLibrary.getId(), BehaviorParamBusinessTypeEnum.NODE.getBusinessType());
        return nodeLibrary.getId();
    }

    @Override
    public void update(NodeLibraryEditRequest request) {
        validateNameExist(request.getNodeName(),request.getId(),request.getGroupId());
        validateExist(request.getId());
        NodeLibrary nodeLibrary = BeanUtil.toBean(request,NodeLibrary.class);
        if (CollUtils.isNotEmpty(request.getTags())) {
            String tags = JSON.toJSONString(request.getTags());
            nodeLibrary.setTags(tags);
        }
        updateById(nodeLibrary);

        behaviorParamService.updateBehaviorParam(request.getVariables(),request.getId(),BehaviorParamBusinessTypeEnum.NODE.getBusinessType());
    }


    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public Map<Long, List<NodeLibraryVO>> selectMapByNodeTypeAndKeyword(String nodeType, String keyword) {
        List<NodeLibrary> nodeLibraryList = selectListByNodeTypeAndKeyword(nodeType, keyword);
        List<NodeLibraryVO> nodeLibraryVOList = buildNodeLibraryVO(nodeLibraryList);
        return CollUtils.groupBy(nodeLibraryVOList,NodeLibraryVO::getGroupId);
    }

    private List<NodeLibraryVO> buildNodeLibraryVO(List<NodeLibrary> nodeLibraryList) {
        List<Long> nodeLibraryIdList = CollUtils.mapToList(nodeLibraryList, NodeLibrary::getId);
        Map<Long, List<BehaviorParam>> behaviorParamMap = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(nodeLibraryIdList, BehaviorParamBusinessTypeEnum.NODE.getBusinessType());

        return nodeLibraryList.stream().map(item -> {
            NodeLibraryVO nodeLibraryVO = BeanUtil.toBean(item, NodeLibraryVO.class);
            if (behaviorParamMap.containsKey(nodeLibraryVO.getId())) {
                List<BehaviorParam> behaviorParams = behaviorParamMap.get(nodeLibraryVO.getId());
                List<BehaviorParamJSONVO> behaviorParamList = buildBehaviorParamJSONVO(behaviorParams);
                nodeLibraryVO.setVariables(behaviorParamList);
            }
            if (StrUtils.isNotBlank(item.getTags())) {
                List<String> tags = JSON.parseArray(item.getTags(), String.class);
                nodeLibraryVO.setTags(tags);
            }
            String content = previewNodeScript(item.getId());
            nodeLibraryVO.setOriginalScript(item.getScript());
            nodeLibraryVO.setScript(content);
            nodeLibraryVO.setNodeChineseName(item.getNodeNameCn());
            return nodeLibraryVO;
        }).collect(Collectors.toList());
    }

    private List<BehaviorParamJSONVO> buildBehaviorParamJSONVO(List<BehaviorParam> behaviorParams) {
        if (CollUtils.isEmpty(behaviorParams)) {
            return Collections.emptyList();
        }
        List<BehaviorParamJSONVO> result = new ArrayList<>();
        BehaviorParamJSONVO behaviorParamJSONVO;
        for (BehaviorParam behaviorParam : behaviorParams) {
            behaviorParamJSONVO = new BehaviorParamJSONVO();
            behaviorParamJSONVO.setType(behaviorParam.getParamType());
            behaviorParamJSONVO.setDeclaration(behaviorParam.getParamName());
            behaviorParamJSONVO.setValue(behaviorParam.getParamValue());
            behaviorParamJSONVO.setUnit(behaviorParam.getParamUnit());
            behaviorParamJSONVO.setIsExtern("1".equals(behaviorParam.getIsEditable()) ? "true" : "false");
            behaviorParamJSONVO.setMax("");
            behaviorParamJSONVO.setMin("");
            result.add(behaviorParamJSONVO);
        }
        return result;
    }

    @Override
    public String previewNodeScript(Long nodeId) {
        NodeLibrary nodeLibrary = validateExist(nodeId);
        List<BehaviorParam> behaviorParams = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(nodeLibrary.getId(), BehaviorParamBusinessTypeEnum.NODE.getBusinessType());
        return buildNodeScript(nodeLibrary,behaviorParams);
    }

    @Override
    public void deleteByGroupId(Long groupId) {
        LambdaQueryWrapper<NodeLibrary> queryWrapper = Wrappers.lambdaQuery(NodeLibrary.class)
                .eq(NodeLibrary::getGroupId, groupId);
        remove(queryWrapper);
    }

    private String buildNodeScript(NodeLibrary nodeLibrary, List<BehaviorParam> behaviorParams) {
        String script = nodeLibrary.getScript();
        if (StrUtils.isBlank(script)) {
            return null;
        }
        script = script.replace(BEHAVIOR_NAME_PLACEHOLDER,StrUtils.isNotBlank(nodeLibrary.getNodeName()) ? nodeLibrary.getNodeName() : "");
        script = script.replace(BEHAVIOR_NAME_CN_PLACEHOLDER,StrUtils.isNotBlank(nodeLibrary.getNodeNameCn()) ? nodeLibrary.getNodeNameCn() : "");
        String variables = "";
        if (CollUtils.isNotEmpty(behaviorParams)) {
            DSLBlock paramBlock = new DSLBlock();
            paramBlock.setName("script_variables");
            for (BehaviorParam behaviorParam : behaviorParams) {
                paramBlock.addField((behaviorParam.getIsEditable().equals("0") ? " " : "extern ") + behaviorParam.getParamType() + " " + behaviorParam.getParamName() + (StrUtils.isNotBlank(behaviorParam.getParamValue()) ? " = " + behaviorParam.getParamValue() + ";" : ";"));
            }
            variables = paramBlock.format(4);
        }
        if (!script.contains(PLACEHOLDER)) {
            return script;
        }
        return script.replace(PLACEHOLDER, variables);
    }

    private List<NodeLibrary> selectListByNodeTypeAndKeyword(String nodeType,String keyword) {
        LambdaQueryWrapper<NodeLibrary> queryWrapper = Wrappers.lambdaQuery(NodeLibrary.class)
                .eq(NodeLibrary::getNodeType, nodeType)
                .and(StrUtils.isNotBlank(keyword),item -> item.like(NodeLibrary::getNodeName,keyword).or().like(NodeLibrary::getTags,keyword));
        return list(queryWrapper);
    }


    private void validateNameExist(String name,Long id,Long groupId) {
        LambdaQueryWrapper<NodeLibrary> queryWrapper = Wrappers.lambdaQuery(NodeLibrary.class)
                .eq(NodeLibrary::getNodeName,name)
                .ne(ObjectUtil.isNotNull(id),NodeLibrary::getId,id)
                .eq(NodeLibrary::getGroupId,groupId);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("节点库名称已存在");
        }
    }

    @Override
    public NodeLibrary validateExist(Long id) {
        NodeLibrary nodeLibrary = getById(id);
        if (ObjectUtil.isNull(nodeLibrary)) {
            throw new ServiceException("节点库不存在");
        }
        return nodeLibrary;
    }

    @Override
    public Map<Long, NodeLibraryInfoVO> selectMapByIds(List<Long> nodeIdList) {
        if (CollUtils.isEmpty(nodeIdList)) {
            return Collections.emptyMap();
        }
        List<NodeLibrary> nodeLibraryList = listByIds(nodeIdList);
        List<Long> nodeLibraryIdList = CollUtils.mapToList(nodeLibraryList, NodeLibrary::getId);
        Map<Long, List<BehaviorParam>> behaviorParamMap = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(nodeLibraryIdList, BehaviorParamBusinessTypeEnum.NODE.getBusinessType());

        return CollUtils.listToMap(nodeLibraryList,NodeLibrary::getId,item -> {
            NodeLibraryInfoVO nodeLibraryInfoVO = BeanUtil.toBean(item, NodeLibraryInfoVO.class);
            if (behaviorParamMap.containsKey(nodeLibraryInfoVO.getId())) {
                List<BehaviorParam> behaviorParams = behaviorParamMap.get(nodeLibraryInfoVO.getId());
                List<BehaviorParamInfoVO> paramInfoList = BeanUtil.copyToList(behaviorParams, BehaviorParamInfoVO.class);
                nodeLibraryInfoVO.setVariables(paramInfoList);
            }
            return nodeLibraryInfoVO;
        });
    }
}
