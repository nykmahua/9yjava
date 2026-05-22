package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.enums.BehaviorNodeTypeEnum;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorScriptFile;
import com.vire.code.behavior.entity.vo.v2.behavior.file.BehaviorScriptFileInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.file.BehaviorScriptFileTreeVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorNodeVO;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.mapper.v2.BehaviorScriptFileMapper;
import com.vire.code.behavior.service.v2.IBehaviorScriptFileService;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.vire.code.behavior.utils.AnalysisBehaviorFileUtil.SET_UP;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-12 10:24:53
 */
@Service
public class BehaviorScriptFileServiceImpl extends ServiceImpl<BehaviorScriptFileMapper, BehaviorScriptFile> implements IBehaviorScriptFileService {

    @Override
    public Long create(BehaviorScriptFileSaveRequest request) {
        validateNameExist(request.getName(),request.getParentId(),null);
        BehaviorScriptFile behaviorScriptFile = BeanUtil.toBean(request,BehaviorScriptFile.class);
        save(behaviorScriptFile);
        return behaviorScriptFile.getId();
    }

    @Override
    public void update(BehaviorScriptFileEditRequest request) {
        validateNameExist(request.getName(),request.getParentId(),request.getId());
        validateExist(request.getId());
        BehaviorScriptFile behaviorScriptFile = BeanUtil.toBean(request,BehaviorScriptFile.class);
        updateById(behaviorScriptFile);
    }

    private void validateNameExist(String name,Long parentId,Long id) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getName,name)
                .eq(BehaviorScriptFile::getParentId,parentId)
                .ne(ObjectUtil.isNotNull(id),BehaviorScriptFile::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为树脚本文件名称已存在");
        }
    }

    private BehaviorScriptFile validateExist(Long id) {
        BehaviorScriptFile behaviorScriptFile = getById(id);
        if (ObjectUtil.isNull(behaviorScriptFile)) {
            throw new ServiceException("行为树脚本文件表(未被引用的脚本)不存在");
        }
        return behaviorScriptFile;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BehaviorScriptFile behaviorScriptFile, AnalysisBehaviorFileUtil.BehaviorScript behaviorScript) {
        String content = behaviorScript.getContent();
        behaviorScriptFile.setScript(content);
        updateById(behaviorScriptFile);
    }

    @Override
    public Map<String, BehaviorScriptFileInfoVO> selectMapFileByBehaviorId(Long behaviorId) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getDirection, "1");
        List<BehaviorScriptFile> behaviorScriptFiles = list(queryWrapper);
        List<BehaviorScriptFileInfoVO> infoS = BeanUtil.copyToList(behaviorScriptFiles, BehaviorScriptFileInfoVO.class);
        return CollUtils.listToMap(infoS,BehaviorScriptFileInfoVO::getFullPath,Function.identity());
    }

    @Override
    public List<BehaviorNodeVO> buildBehaviorNodeVO(Long behaviorId) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId);
        List<BehaviorScriptFile> behaviorScriptFiles = list(queryWrapper);
        if (CollUtils.isEmpty(behaviorScriptFiles)) {
            return Collections.emptyList();
        }
        List<BehaviorScriptFileTreeVO> treeVOS = BeanUtil.copyToList(behaviorScriptFiles, BehaviorScriptFileTreeVO.class);
        return buildBehaviorNodeVO(treeVOS);
    }

    @Override
    public List<BehaviorScriptFile> selectListByBehaviorId(Long behaviorId) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId);
        List<BehaviorScriptFile> behaviorScriptFiles = list(queryWrapper);
        return behaviorScriptFiles;
    }

    @Override
    public List<BehaviorScriptFile> selectListByBehaviorIdAndBusinessType(Long behaviorId, String businessType) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getBusinessType,businessType);
        return list(queryWrapper);
    }

    @Override
    public Long getRootNodeId(Long behaviorId, Long businessId, String businessType) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getBusinessId, businessId)
                .eq(BehaviorScriptFile::getDirection,"1")
                .eq(BehaviorScriptFile::getBusinessType, businessType);
        BehaviorScriptFile scriptFile = getOne(queryWrapper);
        if (ObjectUtil.isNull(scriptFile)) {
            throw new ServiceException("根节点不存在");
        }
        return scriptFile.getId();
    }

    @Override
    public void deleteByBehaviorIdAndBusinessType(Long behaviorId) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getBusinessType, BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());
        remove(queryWrapper);
    }

    @Override
    public BehaviorScriptFile getSetupBehaviorScriptFile(Long behaviorId) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getName, SET_UP)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId);
        return getOne(queryWrapper);
    }

    @Override
    public BehaviorScriptFile getByFullPathAndBehaviorId(String includePath, Long behaviorId) {
        if (StrUtils.isBlank(includePath)) {
            return null;
        }
        // 去掉首尾斜杠,按/拆分所有层级
        String path = StrUtils.trim(includePath, '/');
        path = path.replace("\\","/");
        List<String> nameList = Arrays.asList(path.split("/"));
        if (nameList.isEmpty()) {
            return null;
        }

        Long parentId = 0L;
        BehaviorScriptFile current = null;
        // 2.逐级往下找
        for (String nodeName : nameList) {
            LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                    .eq(BehaviorScriptFile::getName, nodeName)
                    .eq(BehaviorScriptFile::getBehaviorId,behaviorId)
                    .eq(BehaviorScriptFile::getParentId,parentId);
            // 查询当前层级节点
            current = getOne(queryWrapper);
            if (current == null) {
                return null;
            }
            parentId = current.getId();
        }
        return current;
    }

    @Override
    public boolean validateExist(Long behaviorId, Long businessId, String businessType) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getBusinessId, businessId)
                .eq(BehaviorScriptFile::getBusinessType, businessType);
        return count(queryWrapper) > 0;
    }

    @Override
    public void validateAndCreate(Integer parentNodeType, String nodeName, Long nodeLinkId, Long behaviorId,String scriptFileId) {
        // 文件 ID 为空说明是新增节点，解析目录并创建该文件
        if (StrUtils.isBlank(scriptFileId)) {
            // nodeName 包含中文使用 UUID 作为文件名称
            if (StrUtils.hasChinese(nodeName)) {
                nodeName = UUID.randomUUID().toString();
            }
            String fullPath = BehaviorNodeTypeEnum.getFullPath(parentNodeType,nodeName);
            create(fullPath,behaviorId,nodeLinkId,BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType(), null);
            return;
        }
        // 否则说明已存在该文件，更改业务ID 即可
        BehaviorScriptFile behaviorScriptFile = new BehaviorScriptFile();
        behaviorScriptFile.setId(Long.valueOf(scriptFileId));
        behaviorScriptFile.setBusinessId(nodeLinkId);
        updateById(behaviorScriptFile);
    }

    @Override
    public Map<Long, BehaviorScriptFile> selectMapByBusinessIdAndBusinessType(List<Long> businessIdList, String businessType, Long behaviorId) {
        if (CollUtils.isEmpty(businessIdList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId, behaviorId)
                .eq(BehaviorScriptFile::getBusinessType, businessType)
                .in(BehaviorScriptFile::getBusinessId, businessIdList)
                .eq(BehaviorScriptFile::getDirection,"1"); // 只查询文件
        List<BehaviorScriptFile> behaviorScriptFiles = list(queryWrapper);
        return CollUtils.listToMap(behaviorScriptFiles,BehaviorScriptFile::getBusinessId);
    }

    @Override
    public void removeNotUseScriptFile(List<Long> useScriptFileId,Long behaviorId, String businessType) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getBehaviorId,behaviorId)
                .eq(BehaviorScriptFile::getBusinessType,businessType);

        // 使用文件 ID为空，则删除所有数据
        if (CollUtils.isEmpty(useScriptFileId)) {
            remove(queryWrapper);
            return;
        }
        List<BehaviorScriptFile> behaviorScriptFiles = selectListByBehaviorId(behaviorId);
        Map<Long, BehaviorScriptFile> behaviorScriptFileMap = CollUtils.listToMap(behaviorScriptFiles, BehaviorScriptFile::getId);
        // 使用文件 ID不为空，则找出所有父级数据
        Set<Long> useScriptFileIds = getAllUseScriptFileIds(useScriptFileId,behaviorScriptFileMap);
        queryWrapper.notIn(BehaviorScriptFile::getId,useScriptFileIds);
        remove(queryWrapper);
    }

    private Set<Long> getAllUseScriptFileIds(List<Long> targetIds, Map<Long, BehaviorScriptFile> nodeMap) {
        Set<Long> resultIds = new HashSet<>(targetIds);
        for (Long targetId : targetIds) {
            Long currId = targetId;
            // 向上遍历
            while (currId != null && currId != 0) {
                BehaviorScriptFile node = nodeMap.get(currId);
                if (node == null) {
                    break;
                }
                resultIds.add(node.getId());
                currId = node.getParentId();
            }
        }
        return resultIds;
    }

    @Override
    public void create(String fullPath,Long behaviorId, Long businessId, String businessType,String script) {
        if (StrUtils.isBlank(fullPath)) {
            return;
        }
        // 去掉首尾的斜杠,避免空段
        fullPath = fullPath.trim().replaceAll("^/+|/+$","");
        fullPath = fullPath.replace("\\","/");
        // 按斜杠切割
        List<String> pathSegments = Arrays.asList(fullPath.split("/"));
        if (CollUtils.isEmpty(pathSegments)) {
            throw new ServiceException("路径格式错误");
        }
        Long currentParentId = 0L;

        for (int i = 0; i < pathSegments.size(); i++) {
            String segmentName = pathSegments.get(i);
            // 判断是否为最后一段(文件)
            boolean isLastSegment = (i == pathSegments.size() - 1);
            // 处理前段节点，返回节点ID
            currentParentId = handleSegment(segmentName,currentParentId,isLastSegment,behaviorId,businessId,businessType,script);
        }
    }

    private Long handleSegment(String segmentName, Long parentId, boolean isFile,Long behaviorId,Long businessId,String businessType,String script) {
        LambdaQueryWrapper<BehaviorScriptFile> queryWrapper = Wrappers.lambdaQuery(BehaviorScriptFile.class)
                .eq(BehaviorScriptFile::getParentId, parentId)
                .eq(BehaviorScriptFile::getName, segmentName)
                .eq(BehaviorScriptFile::getBehaviorId,behaviorId);
        BehaviorScriptFile existNode = getOne(queryWrapper);
        if (existNode != null) {
            return existNode.getId();
        }
        // 不存在,创建新节点
        BehaviorScriptFile behaviorScriptFile = new BehaviorScriptFile();
        behaviorScriptFile.setParentId(parentId);
        behaviorScriptFile.setName(segmentName);
        behaviorScriptFile.setDirection(isFile ? "1" : "0");
        behaviorScriptFile.setBusinessId(businessId);
        behaviorScriptFile.setBusinessType(businessType);
        behaviorScriptFile.setBehaviorId(behaviorId);
        behaviorScriptFile.setScript(script);
        save(behaviorScriptFile);
        return behaviorScriptFile.getId();
    }

    private List<BehaviorNodeVO> buildBehaviorNodeVO(List<BehaviorScriptFileTreeVO> treeVOS) {
        List<BehaviorNodeVO> result = new ArrayList<>();
        traverTree(treeVOS,"",result);
        return result;
    }

    private void traverTree(List<BehaviorScriptFileTreeVO> nodes, String parentPath, List<BehaviorNodeVO> result) {
        if (CollUtils.isEmpty(nodes)) {
            return;
        }
        for (BehaviorScriptFileTreeVO node : nodes) {
            // 1.拼接当前节点的路径
            String currentPath;
            if (parentPath.isEmpty()) {
                currentPath = node.getName();
            } else {
                currentPath = parentPath + "/" + node.getName();
            }
            // 2.判断是否为文件节点(非目录)
            if (!"1".equals(node.getDirection())) {
                BehaviorNodeVO behaviorNodeVO = new BehaviorNodeVO();
                behaviorNodeVO.setFullPath(currentPath);
                behaviorNodeVO.setScript(node.getScript());
                result.add(behaviorNodeVO);
            }
            traverTree(node.getChildren(),currentPath,result);
        }
    }


    private List<BehaviorScriptFileTreeVO> getChildren(BehaviorScriptFileTreeVO parent, List<BehaviorScriptFileTreeVO> list) {
        return list.stream()
                .filter(node -> parent.getId().equals(node.getParentId()))
                .peek(child -> child.setChildren(getChildren(child,list)))
                .collect(Collectors.toList());
    }


}
