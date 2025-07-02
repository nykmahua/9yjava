package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationMoveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassification;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标体系分类信息表 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorSystemClassificationService extends IService<IndicatorSystemClassification> {


    /**
     * 是否存在指标体系分类
     * @param id 指标体系分类id
     * @return 是否成功
     */
    boolean existsById(Integer id);

    /**
     * 新增指标体系分类
     * @param para 指标体系分类参数
     * @return 是否成功
     */
    boolean add(IndicatorSystemClassificationAddForm para);

    /**
     * 查询指标体系分类列表树结构
     * @param key 搜索关键词
     */
    Map<String,Object> listAllByTree(String key);

    /**
     * 移动指标体系或分类到其他分类
     */
    void moveClassification(IndicatorSystemClassificationMoveForm para);



}
