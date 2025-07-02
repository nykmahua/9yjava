package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassificationTarget;
import com.vire.code.evaluate.mapper.IndicatorSystemClassificationTargetMapper;
import com.vire.code.evaluate.service.IIndicatorSystemClassificationTargetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * <p>
 * 指标体系分类信息表 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IndicatorSystemClassificationTargetServiceImpl extends ServiceImpl<IndicatorSystemClassificationTargetMapper, IndicatorSystemClassificationTarget> implements IIndicatorSystemClassificationTargetService {



    @Override
    public boolean add(IndicatorSystemClassificationAddForm para) {
        IndicatorSystemClassificationTarget classification = new IndicatorSystemClassificationTarget();
        BeanUtil.copyProperties(para, classification);
        return save(classification);
    }

}
