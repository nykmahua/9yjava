package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.form.ConverterCreateRequest;
import com.vire.code.evaluate.entity.form.ConverterModifyRequest;
import com.vire.code.evaluate.entity.model.Converter;
import com.vire.code.evaluate.entity.vo.ConverterVo;

import java.util.List;

/**
 * <p>
 * 数据转换器服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:21:06
 */
public interface IConverterService extends IService<Converter> {

    List<ConverterVo> getList();

    ConverterVo getById(Long id);

    Long create(ConverterCreateRequest request);

    void modify(Long id, ConverterModifyRequest request);

    void remove(Long id);

}