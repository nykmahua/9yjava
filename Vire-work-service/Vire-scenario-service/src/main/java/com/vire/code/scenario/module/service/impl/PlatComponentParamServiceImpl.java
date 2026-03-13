package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.PlatComponentParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatComponentParam;
import com.vire.code.scenario.module.entity.vo.PlatComponentParamVo;
import com.vire.code.scenario.module.service.IPlatComponentParamService;
import com.vire.code.scenario.module.mapper.PlatComponentParamMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PlatComponentParamServiceImpl extends ServiceImpl<PlatComponentParamMapper, PlatComponentParam>
        implements IPlatComponentParamService {

    @Override
    public List<PlatComponentParamVo> getList(Long componentId, String keyword) {
        LambdaQueryWrapper<PlatComponentParam> query = Wrappers.<PlatComponentParam>lambdaQuery().eq(PlatComponentParam::getComponentId, componentId);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatComponentParam::getName, keyword);
        }

        List<PlatComponentParamVo> platComponentParams = baseMapper.selectList(query).stream().map(e -> {
            PlatComponentParamVo vo = new PlatComponentParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platComponentParams;
    }

    @Override
    public PlatComponentParamVo get(Long id) {
        PlatComponentParam platComponentParam = baseMapper.selectById(id);
        PlatComponentParamVo platComponentParamVo = new PlatComponentParamVo();
        BeanUtils.copyProperties(platComponentParam, platComponentParamVo);
        return platComponentParamVo;
    }

    @Override
    public long create(PlatComponentParamCreateRequest request) {
        PlatComponentParam platComponentParam = new PlatComponentParam();
        BeanUtils.copyProperties(request, platComponentParam);
        baseMapper.insert(platComponentParam);
        return platComponentParam.getId();
    }

    @Override
    public void modify(Long id, PlatComponentParamModifyRequest request) {
        PlatComponentParam platComponentParam = baseMapper.selectById(id);
        if (platComponentParam == null) {
            throw new ServiceException("平台类型组件参数不存在");
        }

        PlatComponentParam newPlatComponentParam = new PlatComponentParam();
        BeanUtils.copyProperties(request, newPlatComponentParam);
        newPlatComponentParam.setId(id);
        newPlatComponentParam.setIsEdit(CommonConstants.TRUE.toString());
        baseMapper.updateById(newPlatComponentParam);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Map<Long, List<PlatComponentParam>> selectMapByPlatformComponentId(List<Long> componentIdList,String isEdit) {
        List<PlatComponentParam> platComponentParamList = selectListByComponentId(componentIdList,isEdit);
        return CollUtils.groupBy(platComponentParamList,PlatComponentParam::getComponentId);
    }

    public List<PlatComponentParam> selectListByComponentId(List<Long> componentIdList,String isEdit) {
        LambdaQueryWrapper<PlatComponentParam> queryWrapper = Wrappers.lambdaQuery(PlatComponentParam.class)
                .eq(StringUtils.isNotBlank(isEdit),PlatComponentParam::getIsEdit, isEdit)
                .in(PlatComponentParam::getComponentId, componentIdList);
        return list(queryWrapper);
    }

}




