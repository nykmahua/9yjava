package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.evaluate.entity.form.OriginDataInfoCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataInfoModifyRequest;
import com.vire.code.evaluate.entity.form.OriginDataQueryRequest;
import com.vire.code.evaluate.entity.model.OriginDataInfo;
import com.vire.code.evaluate.entity.vo.OriginDataInfoVo;

import java.util.List;

/**
 * <p>
 * 原始数据项信息服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
public interface IOriginDataInfoService extends IService<OriginDataInfo> {

    List<OriginDataInfoVo> getList(Long dataSetId);

    OriginDataInfoVo getById(Long id);

    Long create(OriginDataInfoCreateRequest request);

    void modify(Long id, OriginDataInfoModifyRequest request);

    void remove(Long id);

}