package com.vire.code.scenario.common.core.type.service;

import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.scenario.module.service.IResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 17:43
 */
@Component
public class LiteratureResourceRecycleTypeService extends AbstractResourceRecycleTypeService {

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private InnerUserFeign userFeign;

    public LiteratureResourceRecycleTypeService() {
        super(RecycleEnum.LITERATURE.getCode());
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
