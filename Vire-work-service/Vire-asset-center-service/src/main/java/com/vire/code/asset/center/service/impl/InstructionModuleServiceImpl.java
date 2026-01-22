package com.vire.code.asset.center.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.asset.center.entity.form.module.InstructionModuleAddForm;
import com.vire.code.asset.center.entity.form.module.InstructionModuleEditForm;
import com.vire.code.asset.center.entity.form.module.InstructionModuleSearchForm;
import com.vire.code.asset.center.entity.model.InstructionModule;
import com.vire.code.asset.center.entity.vo.module.InstructionModuleVO;
import com.vire.code.asset.center.mapper.InstructionModuleMapper;
import com.vire.code.asset.center.service.IInstructionModuleService;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotBlank;
import java.util.List;


/**
 * <p>
 * 使用说明模块表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@Service
public class InstructionModuleServiceImpl extends ServiceImpl<InstructionModuleMapper, InstructionModule> implements IInstructionModuleService {

    @Override
    public List<InstructionModuleVO> list(InstructionModuleSearchForm instructionModuleSearchForm) {
        LambdaQueryWrapper<InstructionModule> queryWrapper = Wrappers.lambdaQuery(InstructionModule.class);
        List<InstructionModule> list = list(queryWrapper);
        return BeanUtil.copyToList(list, InstructionModuleVO.class);
    }

    @Override
    public void create(InstructionModuleAddForm instructionModuleAddForm) {
        validateNameExist(instructionModuleAddForm.getName(),null);
        InstructionModule instructionModule = BeanUtil.toBean(instructionModuleAddForm, InstructionModule.class);
        save(instructionModule);
    }


    @Override
    public void update(InstructionModuleEditForm instructionModuleEditForm) {
        validateNameExist(instructionModuleEditForm.getName(), instructionModuleEditForm.getId());
        InstructionModule instructionModule = BeanUtil.toBean(instructionModuleEditForm, InstructionModule.class);
        updateById(instructionModule);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    private void validateNameExist(@NotBlank(message = "模块名称不能为空") String name, Long id) {
        LambdaQueryWrapper<InstructionModule> queryWrapper = Wrappers.lambdaQuery(InstructionModule.class)
                .eq(InstructionModule::getName, name)
                .ne(ObjectUtil.isNotNull(id), InstructionModule::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("使用说明模块名称已存在");
        }
    }
}
