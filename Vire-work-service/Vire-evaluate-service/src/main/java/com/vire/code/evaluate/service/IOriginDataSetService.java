package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.form.PageQuery;
import com.vire.code.evaluate.entity.form.OriginDataSetConvertRequest;
import com.vire.code.evaluate.entity.form.OriginDataSetCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataSetModifyRequest;
import com.vire.code.evaluate.entity.model.OriginDataSet;
import com.vire.code.evaluate.entity.vo.OriginDataSetTableVo;
import com.vire.code.evaluate.entity.vo.OriginDataSetVo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * <p>
 * 原始数据集服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
public interface IOriginDataSetService extends IService<OriginDataSet> {

    List<OriginDataSetVo> getList();

    OriginDataSetVo getById(Long id);

    OriginDataSetTableVo getData(Long id, PageQuery pageQuery);

    Long create(OriginDataSetCreateRequest request);

    List<Long> importDataSet(InputStream is, String originFileName, String dataSetName) throws IOException;

    Integer convert(OriginDataSetConvertRequest request);

    void modify(Long id, OriginDataSetModifyRequest request);

    void remove(Long id);

}