package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.utils.ZipUtil;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.mapper.v2.BehaviorLibraryMapper;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import com.vire.code.behavior.utils.BehaviorScriptUtils;
import com.vire.code.behavior.utils.LocalCacheUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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



    @Override
    public BehaviorLibraryInfoVO getInfo(Long id) {
        BehaviorLibrary behaviorLibrary = validateExist(id);
        return BeanUtil.toBean(behaviorLibrary,BehaviorLibraryInfoVO.class);
    }

    @Override
    public Long create(BehaviorLibrarySaveRequest request) {
        validateNameExist(request.getBehaviorName(),null,request.getGroupId());
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        save(behaviorLibrary);

        // 保存行为参数
        behaviorParamService.saveBehaviorParam(request.getVariables(),behaviorLibrary.getId(), BehaviorParamBusinessTypeEnum.BEHAVIOR.getBusinessType());
        return behaviorLibrary.getId();
    }

    @Override
    public void update(BehaviorLibraryEditRequest request) {
        validateNameExist(request.getBehaviorName(),request.getId(),request.getGroupId());
        validateExist(request.getId());
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        updateById(behaviorLibrary);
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
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public List<BehaviorLibrary> selectListByKeyword(String keyword) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .like(StrUtils.isNotBlank(keyword), BehaviorLibrary::getBehaviorName, keyword);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, List<BehaviorLibraryVO>> selectMapByKeyword(String keyword) {
        List<BehaviorLibrary> behaviorLibraryList = selectListByKeyword(keyword);
        if (CollUtils.isEmpty(behaviorLibraryList)) {
            return Collections.emptyMap();
        }
        List<Long> behaviorIds = CollUtils.mapToList(behaviorLibraryList, BehaviorLibrary::getId);
        Map<Long,List<BehaviorNodeLink>> behaviorNodeLinkMap = behaviorNodeLinkService.selectMapByBehaviorIds(behaviorIds);

        List<BehaviorLibraryVO> behaviorLibraryVOList = buildBehaviorLibraryVO(behaviorLibraryList,behaviorNodeLinkMap);
        return CollUtils.groupBy(behaviorLibraryVOList,BehaviorLibraryVO::getGroupId);
    }

    private List<BehaviorLibraryVO> buildBehaviorLibraryVO(List<BehaviorLibrary> behaviorLibraryList,Map<Long,List<BehaviorNodeLink>> behaviorNodeLinkMap) {
        if (CollUtils.isEmpty(behaviorLibraryList)) {
            return Collections.emptyList();
        }
        List<BehaviorLibraryVO> result = new ArrayList<>();
        BehaviorLibraryVO behaviorLibraryVO;
        for (BehaviorLibrary behaviorLibrary : behaviorLibraryList) {
            List<BehaviorNodeLink> behaviorNodeLinkList = behaviorNodeLinkMap.get(behaviorLibrary.getId());

            behaviorLibraryVO = BeanUtil.toBean(behaviorLibrary,BehaviorLibraryVO.class);
            result.add(behaviorLibraryVO);

            String behaviorJSON = buildBehaviorJSON(behaviorLibrary,behaviorNodeLinkList);
            behaviorLibraryVO.setBehaviorJSON(behaviorJSON);

            BehaviorNodeLinkVO behaviorNodeLinkVO = buildBehaviorNodeLinkVO(behaviorLibrary);
            behaviorLibraryVO.setBehaviorNodeLink(behaviorNodeLinkVO);

            List<WSFScript> script = buildBehaviorScript(behaviorLibrary);
            behaviorLibraryVO.setScript(script);
        }
        return result;
    }

    private List<WSFScript> buildBehaviorScript(BehaviorLibrary behaviorLibrary) {
        return behaviorScriptUtils.previewScript(behaviorLibrary.getId());
    }

    private BehaviorNodeLinkVO buildBehaviorNodeLinkVO(BehaviorLibrary behaviorLibrary) {
        // TODO 暂不处理
        return null;
    }

    private String buildBehaviorJSON(BehaviorLibrary behaviorLibrary,List<BehaviorNodeLink> behaviorNodeLinkList) {
        JSONObject behaviorJSON = new JSONObject();

        behaviorJSON.put("processorType",behaviorLibrary.getBehaviorType());
        behaviorJSON.put("processorName",behaviorLibrary.getBehaviorName());

        JSONArray nodeArray = buildBehaviorNodeJSON(behaviorNodeLinkList);
        behaviorJSON.put("nodes",nodeArray);

        return JSONObject.toJSONString(behaviorJSON);
    }

    private JSONArray buildBehaviorNodeJSON(List<BehaviorNodeLink> behaviorNodeLinkList) {
        if (ObjectUtil.isNull(behaviorNodeLinkList)) {
            return new JSONArray();
        }
        JSONArray nodeArray = new JSONArray();
        JSONObject nodeJSON;
        for (BehaviorNodeLink behaviorNodeLink : behaviorNodeLinkList) {
            nodeJSON = new JSONObject();
            nodeArray.add(nodeJSON);
            nodeJSON.put("nodeName",behaviorNodeLink.getNodeName());
            nodeJSON.put("nodeChineseName",behaviorNodeLink.getNodeNameCn());
            nodeJSON.put("nodeType",behaviorNodeLink.getNodeType());
            nodeJSON.put("nodeId",behaviorNodeLink.getId());
            nodeJSON.put("parentId",behaviorNodeLink.getParentId());
            nodeJSON.put("order",behaviorNodeLink.getSort());

//            if (StrUtils.isNotBlank(behaviorNodeLink.getVariables())) {
//                // 避免 JSON.toJSONString 后多个转义字符,转回数据
//                nodeJSON.put("variables",JSONArray.parseArray(behaviorNodeLink.getVariables()));
//            }
            nodeJSON.put("rawContent",behaviorNodeLink.getExtraScript());
        }
        return nodeArray;
    }
}
