package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.module.entity.form.PlatComponentParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatComponent;
import com.vire.code.scenario.module.entity.model.PlatComponentParam;
import com.vire.code.scenario.module.entity.vo.PlatComponentParamVo;
import com.vire.code.scenario.module.mapper.PlatComponentMapper;
import com.vire.code.scenario.module.mapper.PlatComponentParamMapper;
import com.vire.code.scenario.module.service.IPlatComponentParamService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlatComponentParamServiceImpl extends ServiceImpl<PlatComponentParamMapper, PlatComponentParam>
        implements IPlatComponentParamService {

    @Autowired
    private PlatComponentMapper platComponentMapper;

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
        PlatComponent platComponent = platComponentMapper.selectById(request.getComponentId());
        if (platComponent == null) {
            throw new ServiceException("平台组件不存在");
        }

        PlatComponentParam platComponentParam = new PlatComponentParam();
        BeanUtils.copyProperties(request, platComponentParam);
        platComponentParam.setUuid(IdUtil.uuid());
        platComponentParam.setComponentUuid(platComponent.getUuid());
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

        baseMapper.updateById(newPlatComponentParam);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




