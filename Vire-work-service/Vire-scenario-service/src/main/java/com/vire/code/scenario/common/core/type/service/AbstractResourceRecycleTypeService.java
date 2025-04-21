package com.vire.code.scenario.common.core.type.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.enums.ResourceTypeEnum;
import com.vire.code.scenario.module.service.IResourceService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 15:03
 */
public abstract class AbstractResourceRecycleTypeService extends AbstractRecycleTypeService {

    private final int TYPE;

    public AbstractResourceRecycleTypeService(int type) {
        this.TYPE = type;
    }

    @Override
    public int getType() {
        return TYPE;
    }

    @Override
    public Map<Long, String> searchSourceName(String keyword) {
        int resourceType;
        if (RecycleEnum.THREE_DIMENSION_MODEL.getCode() == TYPE) {
            resourceType = ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode();
        } else if (ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode() == TYPE) {
            resourceType = ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode();
        } else {
            resourceType = ResourceTypeEnum.LITERATURE.getCode();
        }
        LambdaQueryWrapper<Resource> queryWrapper = new LambdaQueryWrapper<Resource>()
                .select(Resource::getId, Resource::getName)
                .eq(Resource::getIsDelete, CommonConstants.TRUE)
                .eq(Resource::getType, resourceType)
                .like(Resource::getName, keyword);
        return getResourceService().list(queryWrapper).stream()
                .collect(Collectors.toMap(Resource::getId, Resource::getName, (a1, a2) -> a2));
    }

    @Override
    public Map<Long, String> getSourceName(List<Long> sourceIdList) {
        if (CollectionUtil.isEmpty(sourceIdList)) {
            return Collections.emptyMap();
        }
        int resourceType;
        if (RecycleEnum.THREE_DIMENSION_MODEL.getCode() == TYPE) {
            resourceType = ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode();
        } else if (ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode() == TYPE) {
            resourceType = ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode();
        } else {
            resourceType = ResourceTypeEnum.LITERATURE.getCode();
        }
        LambdaQueryWrapper<Resource> queryWrapper = new LambdaQueryWrapper<Resource>()
                .select(Resource::getId, Resource::getName)
                .eq(Resource::getIsDelete, CommonConstants.TRUE)
                .eq(Resource::getType, resourceType)
                .in(Resource::getId, sourceIdList);
        return getResourceService().list(queryWrapper).stream()
                .collect(Collectors.toMap(Resource::getId, Resource::getName, (a1, a2) -> a2));
    }

    @Override
    public Map<Long, String> getUserName(List<Long> userIdList) {
        if (CollectionUtil.isEmpty(userIdList)) {
            return Collections.emptyMap();
        }

        return ResultHandleUtil.handle(() -> getUserFeign().userNameMap(userIdList), "获取用户信息失败");
    }

    @Override
    public void clear(Long sourceId) {
        getResourceService().clearPhysically(sourceId);
    }

    @Override
    public void recover(Long sourceId) {
        getResourceService().recover(sourceId);
    }

    abstract IResourceService getResourceService();
}
