package com.vire.code.behavior.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.behavior.entity.form.BehaviorTreeScriptEditNameForm;
import com.vire.code.behavior.entity.form.behavior.BehaviorCategoryEditRequest;
import com.vire.code.behavior.entity.model.BehaviorCategory;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import com.vire.code.behavior.mapper.BehaviorCategoryMapper;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.behavior.service.IBehaviorCategoryService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-27 17:12:12
 */
@Service("behaviorCategoryServiceImplV2")
public class BehaviorCategoryServiceImpl extends ServiceImpl<BehaviorCategoryMapper, BehaviorCategory> implements IBehaviorCategoryService {


    @Resource
    private BehaviorCategoryService behaviorCategoryService; // 旧版服务


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BehaviorCategoryEditRequest editRequest) {
        BehaviorCategory behaviorCategory = BeanUtil.toBean(editRequest, BehaviorCategory.class);
        updateById(behaviorCategory);

        // 如果是分类节点，结束
        if (BehaviorCategoryNodeTypeEnum.CATEGORY.name().toUpperCase().equals(editRequest.getNodeType())) {
            return;
        }

        BehaviorTreeScriptEditNameForm behaviorTreeScriptEditNameForm = BeanUtil.toBean(editRequest, BehaviorTreeScriptEditNameForm.class);
        behaviorCategoryService.editBehaviorTreeAndName(behaviorTreeScriptEditNameForm);
    }


    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<BehaviorCategory> queryWrapper = Wrappers.lambdaQuery(BehaviorCategory.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称已存在");
        }
    }

    private BehaviorCategory validateExist(Long id) {
        BehaviorCategory behaviorCategory = getById(id);
        if (ObjectUtil.isNull(behaviorCategory)) {
            throw new ServiceException("不存在");
        }
        return behaviorCategory;
    }
}
