package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationMoveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassification;
import com.vire.code.evaluate.entity.vo.IndicatorSystemClassificationVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.mapper.IndicatorSystemClassificationMapper;
import com.vire.code.evaluate.service.IIndicatorSystemClassificationService;
import com.vire.code.evaluate.service.IIndicatorSystemService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class IndicatorSystemClassificationServiceImpl extends ServiceImpl<IndicatorSystemClassificationMapper, IndicatorSystemClassification>
        implements IIndicatorSystemClassificationService {
    @Autowired
    private IIndicatorSystemService systemService;


    @Override
    public boolean existsById(Integer id) {
        IndicatorSystemClassification classification = getById(id);
        return classification != null;
    }

    @Override
    public Integer add(IndicatorSystemClassificationAddForm para) {

        Long userId = LoginUtil.currentUserId();

        Integer count = lambdaQuery().eq(IndicatorSystemClassification::getName, para.getName()).eq(IndicatorSystemClassification::getUserId, userId).count();
        if (count > 0) {
            throw new EeServiceException("存在同名指标体系");
        }
        IndicatorSystemClassification classification = new IndicatorSystemClassification();
        BeanUtil.copyProperties(para, classification);

        classification.setUserId(userId);
        save(classification);

        return classification.getId();
    }

    @Override
    public Map<String, Object> listAllByTree(String key) {
        //TODO 可能需要修改结构

        //体系结构分类包含父子层级关系，指标体系通过分类id关联层级关系
        HashMap<String, Object> map = new HashMap<>();

        //获取所有体系分类
        Long userId = LoginUtil.currentUserId();
        List<IndicatorSystemClassification> classificationList = list(
                new QueryWrapper<IndicatorSystemClassification>().lambda()
                        .eq(IndicatorSystemClassification::getUserId, userId));
        List<IndicatorSystemClassificationVo> classificationVoList = BeanUtil.copyToList(classificationList, IndicatorSystemClassificationVo.class);
        map.put("classifications", classificationVoList);

        //获取所有指标体系
        LambdaQueryWrapper<IndicatorSystem> queryWrapper = new LambdaQueryWrapper<IndicatorSystem>()
                //模糊查询
                .like(StringUtils.isNotBlank(key), IndicatorSystem::getName, key)
                // 不查询出来复制的数据
                .eq(IndicatorSystem::getIsCopy, 0)
                .eq(IndicatorSystem::getUserId, LoginUtil.currentUserId());
        List<IndicatorSystem> systemList = systemService.list(queryWrapper);
        List<IndicatorSystemVo> systemVoList = BeanUtil.copyToList(systemList, IndicatorSystemVo.class);
        map.put("systems", systemVoList);

        return map;
    }

    @Override
    public void moveClassification(IndicatorSystemClassificationMoveForm para) {
        //校验分类存在
        Integer parentId = para.getParentId();
        IndicatorSystemClassification byId = getById(parentId);
        if (byId == null) {
            throw new EeServiceException("父级分类不存在");
        }

        //移动指标体系
        if (para.getSystemId() != null) {
            systemService.lambdaUpdate().set(IndicatorSystem::getClassificationId, para.getParentId())
                    .eq(IndicatorSystem::getId, para.getSystemId())
                    .update();
        }
        //移动指标体系分类
        if (para.getClassificationId() != null) {
            lambdaUpdate().set(IndicatorSystemClassification::getParentId, para.getClassificationId())
                    .eq(IndicatorSystemClassification::getId, para.getClassificationId())
                    .update();
        }
    }


}
