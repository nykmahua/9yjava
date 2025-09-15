package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelParam;
import com.vire.code.scenario.module.entity.model.PlatParam;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.mapper.PlatParamMapper;
import com.vire.code.scenario.module.service.IPlatTypeService;
import com.vire.code.scenario.module.mapper.PlatTypeMapper;
import com.vire.code.scenario.module.utils.ScriptUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PlatTypeServiceImpl extends ServiceImpl<PlatTypeMapper, PlatType>
        implements IPlatTypeService {

    @Autowired
    private PlatParamMapper platParamMapper;

    @Override
    public List<PlatTypeVo> getList(String categoryLevel1, String categoryLevel2, String keyword) {
        LambdaQueryWrapper<PlatType> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query = query.like(PlatType::getName, keyword);
        }
        if (StringUtils.isNotBlank(categoryLevel1)) {
            query = query.eq(PlatType::getCategoryLevel1, categoryLevel1);
        }
        if (StringUtils.isNotBlank(categoryLevel2)) {
            query = query.eq(PlatType::getCategoryLevel2, categoryLevel2);
        }

        List<PlatTypeVo> platTypes = baseMapper.selectList(query).stream().map(e -> {
            PlatTypeVo vo = new PlatTypeVo();
            BeanUtils.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        return platTypes;
    }

    @Override
    public PlatTypeVo get(Long id) {
        PlatType platType = baseMapper.selectById(id);
        PlatTypeVo platTypeVo = new PlatTypeVo();
        BeanUtils.copyProperties(platType, platTypeVo);
        return platTypeVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public long create(PlatTypeCreateRequest request) {
        PlatType platType = new PlatType();
        BeanUtils.copyProperties(request, platType);
        baseMapper.insert(platType);
        createParams(request.getTemplate(), platType.getId());
        return platType.getId();
    }

    private void createParams(String template, long platTypeId) {
        if (StringUtils.isBlank(template)) {
            return;
        }

        List<PlatParam> params = platParamMapper.selectList(Wrappers.<PlatParam>lambdaQuery()
                .select(PlatParam::getName)
                .eq(PlatParam::getPlatTypeId, platTypeId
                )
        );

        Map<String, Boolean> paramMap = new HashMap<>();
        for (PlatParam param : params) {
            paramMap.put(param.getName(), true);
        }

        ScriptUtil.extractParams(template).stream().map(name -> {
            if (!paramMap.containsKey(name)) {
                PlatParam p = new PlatParam();
                p.setName(name);
                p.setPlatTypeId(platTypeId);
                return p;
            }
            return null;
        }).filter(Objects::nonNull).forEach(p -> platParamMapper.insert(p));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void modify(Long id, PlatTypeModifyRequest request) {
        PlatType platType = baseMapper.selectById(id);
        if (platType == null) {
            throw new ServiceException("平台类型不存在");
        }

        PlatType newPlatType = new PlatType();
        BeanUtils.copyProperties(request, newPlatType);
        newPlatType.setId(id);

        baseMapper.updateById(newPlatType);

        createParams(request.getTemplate(), platType.getId());
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




