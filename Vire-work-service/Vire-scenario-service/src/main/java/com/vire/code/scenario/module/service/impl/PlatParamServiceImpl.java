package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.PlatParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatParam;
import com.vire.code.scenario.module.entity.vo.PlatParamVo;
import com.vire.code.scenario.module.service.IPlatParamService;
import com.vire.code.scenario.module.mapper.PlatParamMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PlatParamServiceImpl extends ServiceImpl<PlatParamMapper, PlatParam>
        implements IPlatParamService {

    @Override
    public List<PlatParamVo> getList(Long platTypeId, String keyword) {
        LambdaQueryWrapper<PlatParam> query = Wrappers.<PlatParam>lambdaQuery().eq(PlatParam::getPlatTypeId, platTypeId);
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatParam::getName, keyword);
        }

        List<PlatParamVo> platParams = baseMapper.selectList(query).stream().map(e -> {
            PlatParamVo vo = new PlatParamVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platParams;
    }

    @Override
    public PlatParamVo get(Long id) {
        PlatParam platParam = baseMapper.selectById(id);
        PlatParamVo platParamVo = new PlatParamVo();
        BeanUtils.copyProperties(platParam, platParamVo);
        return platParamVo;
    }

    @Override
    public long create(PlatParamCreateRequest request) {
        PlatParam platParam = new PlatParam();
        BeanUtils.copyProperties(request, platParam);
        baseMapper.insert(platParam);
        return platParam.getId();
    }

    @Override
    public void modify(Long id, PlatParamModifyRequest request) {
        PlatParam platParam = baseMapper.selectById(id);
        if (platParam == null) {
            throw new ServiceException("平台类型参数不存在");
        }

        PlatParam newPlatParam = new PlatParam();
        BeanUtils.copyProperties(request, newPlatParam);
        newPlatParam.setId(id);

        baseMapper.updateById(newPlatParam);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Map<Long, List<PlatParam>> selectMapByPlatTypeId(List<Long> platformTypeIdList) {
        if (CollUtils.isEmpty(platformTypeIdList)) {
            return Collections.emptyMap();
        }
        List<PlatParam> platParamList = selectListByPlatTypeId(platformTypeIdList);
        return CollUtils.groupBy(platParamList,PlatParam::getPlatTypeId);
    }

    @Override
    public List<PlatParam> selectListByPlatTypeId(Long id) {
        return selectListByPlatTypeId(Collections.singletonList(id));
    }

    public List<PlatParam> selectListByPlatTypeId(List<Long> platformTypeIdList) {
        LambdaQueryWrapper<PlatParam> queryWrapper = Wrappers.lambdaQuery(PlatParam.class)
                .in(PlatParam::getPlatTypeId, platformTypeIdList);
        return list(queryWrapper);
    }

}




