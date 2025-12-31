package com.vire.code.scenario.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.common.version.VersionAddForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionEditForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionSearchForm;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.mapper.VersionMapper;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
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

    protected List<Version> selectListByBusinessIdAndBusinessType(Long businessId,String businessType) {
        LambdaQueryWrapper<Version> queryWrapper = buildLambdaQueryWrapper(CollUtils.convert(businessId), businessType, null);
        return list(queryWrapper);
    }

    protected void validateExist(Long businessId,String businessType,String versionNumber) {
        LambdaQueryWrapper<Version> queryWrapper = buildLambdaQueryWrapper(CollUtils.convert(businessId), businessType, versionNumber);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前版本已存在");
        }
    }

    protected LambdaQueryWrapper<Version> buildLambdaQueryWrapper(List<Long> businessIdList,String businessType,String versionNumber) {
        if (CollUtils.isEmpty(businessIdList)) {
            throw new ServiceException("业务ID不能为空");
        }
        return Wrappers.lambdaQuery(Version.class)
                .in(Version::getBusinessId, businessIdList)
                .eq(Version::getBusinessType, businessType)
                .eq(StrUtils.isNotBlank(versionNumber),Version::getVersionNumber, versionNumber);
    }

    protected abstract void handler(Long versionId,Long businessId);

}
