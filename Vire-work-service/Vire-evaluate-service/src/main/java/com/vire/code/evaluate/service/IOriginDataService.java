package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.common.ResultPage;
import com.vire.code.evaluate.entity.form.OriginDataCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataModifyRequest;
import com.vire.code.evaluate.entity.form.OriginDataQueryRequest;
import com.vire.code.evaluate.entity.model.OriginData;
import com.vire.code.evaluate.entity.vo.OriginDataVo;

/**
 * <p>
 * 原始数据服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
public interface IOriginDataService extends IService<OriginData> {

    ResultPage<OriginDataVo> getList(Long dataSetId, Long dataInfoId, OriginDataQueryRequest request);

    OriginDataVo getById(Long id);

    Long create(OriginDataCreateRequest request);

    void modify(Long id, OriginDataModifyRequest request);

    void remove(Long id);

}