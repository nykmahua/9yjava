package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSearchRequest;
import com.vire.code.scenario.module.entity.model.ModelVersion;
import com.vire.code.scenario.module.entity.vo.ModelVersionVO;
import com.vire.code.scenario.module.mapper.ModelVersionMapper;
import com.vire.code.scenario.module.service.IModelVersionService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;

import java.util.List;

/**
 * <p>
 * 模型库版本表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-13 15:39:09
 */
@Service
public class ModelVersionServiceImpl extends ServiceImpl<ModelVersionMapper, ModelVersion> implements IModelVersionService {


    @Override
    public List<ModelVersionVO> list(ModelVersionSearchRequest searchRequest) {
        LambdaQueryWrapper<ModelVersion> queryWrapper = Wrappers.<ModelVersion>lambdaQuery()
                .eq(ModelVersion::getModelLibraryId,searchRequest.getLibraryId());
        List<ModelVersion> modelVersionList = list(queryWrapper);
        return BeanUtil.copyToList(modelVersionList,ModelVersionVO.class);
    }

    @Override
    public ModelVersion validateExist(Long id) {
        ModelVersion modelVersion = getById(id);
        if (ObjectUtil.isNull(modelVersion)) {
            throw new ServiceException("模型库版本表不存在");
        }
        return modelVersion;
    }

    @Override
    public Integer selectCountByLibraryId(Long libraryId) {
        LambdaQueryWrapper<ModelVersion> queryWrapper = Wrappers.lambdaQuery(ModelVersion.class)
                .eq(ModelVersion::getModelLibraryId, libraryId);
        return count(queryWrapper);
    }

    @Override
    public Boolean validateNameExist(String versionName,Long libraryId) {
        LambdaQueryWrapper<ModelVersion> queryWrapper = Wrappers.lambdaQuery(ModelVersion.class)
                .eq(ModelVersion::getModelLibraryId, libraryId)
                .eq(ModelVersion::getVersionName, versionName);
        return count(queryWrapper) > 0;
    }

    @Override
    public Long initialModelVersion(Long libraryId, String localPath) {
        ModelVersion modelVersion = new ModelVersion();
        modelVersion.setModelLibraryId(libraryId);
        modelVersion.setVersionName("v1");
        modelVersion.setLocalPath(localPath);
        save(modelVersion);
        return modelVersion.getId();
    }

}
