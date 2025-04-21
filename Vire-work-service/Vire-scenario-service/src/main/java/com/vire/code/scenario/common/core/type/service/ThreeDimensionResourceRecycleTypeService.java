package com.vire.code.scenario.common.core.type.service;

import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.scenario.module.service.IResourceService;
import com.vire.code.base.feign.InnerUserFeign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 17:43
 */
@Component
public class ThreeDimensionResourceRecycleTypeService extends AbstractResourceRecycleTypeService {

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private InnerUserFeign userFeign;

    public ThreeDimensionResourceRecycleTypeService() {
        super(RecycleEnum.THREE_DIMENSION_MODEL.getCode());
    }

    @Override
    IResourceService getResourceService() {
        return resourceService;
    }

    @Override
    InnerUserFeign getUserFeign() {
        return userFeign;
    }
}
