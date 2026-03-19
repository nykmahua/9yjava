package com.vire.code.evaluate.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.entity.convert.IConverterConvert;
import com.vire.code.evaluate.entity.form.ConverterCreateRequest;
import com.vire.code.evaluate.entity.form.ConverterModifyRequest;
import com.vire.code.evaluate.entity.model.Converter;
import com.vire.code.evaluate.entity.vo.ConverterVo;
import com.vire.code.evaluate.mapper.ConverterMapper;
import com.vire.code.evaluate.service.IConverterService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 数据转换器服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:21:06
 */
@Service
public class ConverterServiceImpl extends ServiceImpl<ConverterMapper, Converter> implements IConverterService {

    @Autowired
    private IConverterConvert converterConvert;

    @Override
    public List<ConverterVo> getList() {
        LambdaQueryWrapper<Converter> query = Wrappers.<Converter>lambdaQuery();

        List<Converter> converterList = baseMapper.selectList(query);
        List<ConverterVo> converterVoList = converterList.stream()
                .map(e -> converterConvert.toVo(e))
                .collect(Collectors.toList());

        return converterVoList;
    }

    @Override
    public ConverterVo getById(Long id) {
        Converter converter = baseMapper.selectById(id);
        if (converter == null) {
            throw new ServiceException("数据转换器不存在");
        }

        ConverterVo converterVo = converterConvert.toVo(converter);
        return converterVo;
    }

    @Override
    public Long create(ConverterCreateRequest request) {
        validateNameExist(request.getName(),null);
        Converter converter = converterConvert.toEntity(request);
        baseMapper.insert(converter);
        return converter.getId();
    }

    private void validateNameExist(String name, Long id) {
        LambdaQueryWrapper<Converter> queryWrapper = Wrappers.lambdaQuery(Converter.class)
                .eq(Converter::getName, name)
                .ne(ObjectUtil.isNotNull(id), Converter::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称已存在");
        }
    }

    @Override
    public void modify(Long id, ConverterModifyRequest request) {
        validateNameExist(request.getName(),id);
        requireExists(id);
        Converter converter = converterConvert.toEntity(request);
        converter.setId(id);
        baseMapper.updateById(converter);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<Converter> query = Wrappers.<Converter>lambdaQuery()
                .eq(Converter::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("数据转换器不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
