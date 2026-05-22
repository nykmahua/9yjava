package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSearchRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorGroup;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.group.BehaviorGroupVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;
import com.vire.code.behavior.mapper.v2.BehaviorGroupMapper;
import com.vire.code.behavior.service.v2.IBehaviorGroupService;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为组服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Service
public class BehaviorGroupServiceImpl extends ServiceImpl<BehaviorGroupMapper, BehaviorGroup> implements IBehaviorGroupService {

    @Resource
    private IBehaviorLibraryService behaviorLibraryService;

    @Override
    public List<BehaviorGroupVO> tree(BehaviorGroupSearchRequest searchRequest) {
        // 1.获取行为组
        List<BehaviorGroup> list = list();
        // 2.获取行为库
        Map<Long,List<BehaviorLibraryVO>> behaviorLibraryMap = behaviorLibraryService.selectMapByKeyword(searchRequest.getKeyword());
        // 3.构建行为树
        return buildBehaviorGroupTree(list,behaviorLibraryMap);
    }

    @Override
    public Long create(BehaviorGroupSaveRequest request) {
        validateNameExist(request.getName(),null);
        BehaviorGroup behaviorGroup = BeanUtil.toBean(request,BehaviorGroup.class);
        String uniqueId = UUID.randomUUID().toString();
        behaviorGroup.setUniqueId(uniqueId);
        save(behaviorGroup);
        return behaviorGroup.getId();
    }

    @Override
    public void update(BehaviorGroupEditRequest request) {
        validateNameExist(request.getName(),request.getId());
        validateExist(request.getId());
        BehaviorGroup behaviorGroup = BeanUtil.toBean(request,BehaviorGroup.class);
        updateById(behaviorGroup);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
        // 删除行为库
        behaviorLibraryService.deleteByGroupId(id);
    }

    private List<BehaviorGroupVO> buildBehaviorGroupTree(List<BehaviorGroup> list,  Map<Long,List<BehaviorLibraryVO>> behaviorLibraryMap) {
        List<BehaviorGroupVO> behaviorGroupVOList = BeanUtil.copyToList(list, BehaviorGroupVO.class);
        for (BehaviorGroupVO behaviorGroupVO : behaviorGroupVOList) {
            if (!behaviorLibraryMap.containsKey(behaviorGroupVO.getId())) {
                continue;
            }
            List<BehaviorLibraryVO> behaviorLibraryList = behaviorLibraryMap.get(behaviorGroupVO.getId());
            behaviorGroupVO.setBehaviorLibraryList(behaviorLibraryList);
        }
        return behaviorGroupVOList;
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<BehaviorGroup> queryWrapper = Wrappers.lambdaQuery(BehaviorGroup.class)
                .eq(BehaviorGroup::getName,name)
                .ne(ObjectUtil.isNotNull(id),BehaviorGroup::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为组名称已存在");
        }
    }

    private BehaviorGroup validateExist(Long id) {
        BehaviorGroup behaviorGroup = getById(id);
        if (ObjectUtil.isNull(behaviorGroup)) {
            throw new ServiceException("行为组不存在");
        }
        return behaviorGroup;
    }
}
