package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationMoveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassificationTarget;
import com.vire.code.evaluate.entity.vo.IndicatorSystemVo;

import java.util.Map;

/**
 * <p>
 * 指标体系分类信息表 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorSystemClassificationTargetService extends IService<IndicatorSystemClassificationTarget> {


    boolean add(IndicatorSystemClassificationAddForm para);
}
