package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.mapper.ParaModuleJsonMapper;
import com.vire.code.scenario.module.service.IParaModuleJsonService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/7 10:57
 */
@Service
public class ParaModuleJsonServiceImpl extends ServiceImpl<ParaModuleJsonMapper, ParaModuleJson> implements IParaModuleJsonService {

    @Override
    public ParaModuleJson getByModuleId(Long moduleId) {
        LambdaQueryWrapper<ParaModuleJson> eq = new LambdaQueryWrapper<ParaModuleJson>().eq(ParaModuleJson::getModuleId, moduleId)
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE);
        return getOne(eq);
    }

    @Override
    public List<ParaModuleJson> listByModuleIds(Collection<Long> modelIds) {
        LambdaQueryWrapper<ParaModuleJson> queryWrapper = new LambdaQueryWrapper<ParaModuleJson>()
                .in(ParaModuleJson::getModuleId, modelIds)
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE);
        return list(queryWrapper);
    }

    @Override
    public void deleteByLibraryUniqueId(String uniqueId) {
        LambdaQueryWrapper<ParaModuleJson> queryWrapper = Wrappers.lambdaQuery(ParaModuleJson.class)
                .eq(ParaModuleJson::getLibraryUniqueId, uniqueId);
        remove(queryWrapper);
    }
}
