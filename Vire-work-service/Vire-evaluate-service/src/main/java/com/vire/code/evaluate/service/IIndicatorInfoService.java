package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.vo.IndicatorInfoVo;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.form.IndicatorInfoEditForm;
import com.vire.code.evaluate.entity.model.IndicatorInfo;

import java.util.List;

/**
 * <p>
 * 指标信息 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorInfoService extends IService<IndicatorInfo> {

    /**
     * 指标查询搜索
     *
     * @param level 级别
     * @param key 关键词
     * @return 指标列表
     */
    List<IndicatorInfoVo> getAll(Integer level, String key);


    /**
     * 指标的新建
     *
     * @param form 参数
     */
    IndicatorInfo addIndicator(IndicatorInfoAddForm form);

    /**
     * 通过id删除指标
     *
     * @param id 指标id
     */
    void deleteIndicator(Integer id);

    /**
     * 编辑指标
     */
    void editIndicator(IndicatorInfoEditForm para);

    /**
     * 指标详情
     */
    IndicatorInfoVo detailById(Integer id);

    IndicatorInfo addName(IndicatorInfoAddForm para);

    void editIndicatorTarget(IndicatorInfoEditForm para);
}
