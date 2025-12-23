package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.version.VersionAddForm;
import com.vire.code.scenario.core.entity.form.version.VersionEditForm;
import com.vire.code.scenario.core.entity.form.version.VersionSearchForm;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.mapper.VersionMapper;
import com.vire.code.scenario.core.service.IVersionService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 版本表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */
public abstract class AbstractVersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements IVersionService {


    @Override
    public List<VersionVO> selectVersionVOList(VersionSearchForm versionSearchForm) {
        List<Version> versionList = selectListByBusinessIdAndBusinessType(versionSearchForm.getBusinessId(), versionSearchForm.getBusinessType());
        return BeanUtil.copyToList(versionList,VersionVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(VersionAddForm versionAddForm) {
        validateExist(versionAddForm.getBusinessId(), versionAddForm.getBusinessType(), versionAddForm.getVersionNumber());
        Version version = BeanUtil.toBean(versionAddForm, Version.class);
        save(version);
        handler(version.getId(),version.getBusinessId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(VersionEditForm versionEditForm) {
        validateExist(versionEditForm.getBusinessId(), versionEditForm.getBusinessType(), versionEditForm.getVersionNumber());
        Version version = BeanUtil.toBean(versionEditForm, Version.class);
        updateById(version);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long versionId) {
        removeById(versionId);
    }

    @Override
    public Long initial(Long businessId, String businessType) {
        Version version = new Version();
        version.setBusinessId(businessId);
        version.setBusinessType(businessType);
        version.setVersionNumber("V1.0");
        save(version);
        return version.getId();
    }

    private List<Version> selectListByBusinessIdAndBusinessType(Long businessId,String businessType) {
        LambdaQueryWrapper<Version> queryWrapper = Wrappers.lambdaQuery(Version.class)
                .eq(Version::getBusinessId, businessId)
                .eq(Version::getBusinessType, businessType);
        return list(queryWrapper);
    }

    private void validateExist(Long businessId,String businessType,String versionNumber) {
        LambdaQueryWrapper<Version> queryWrapper = Wrappers.lambdaQuery(Version.class)
                .eq(Version::getBusinessId, businessId)
                .eq(Version::getBusinessType, businessType)
                .eq(Version::getVersionNumber, versionNumber);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前版本已存在");
        }
    }

    protected abstract void handler(Long versionId,Long businessId);

}
