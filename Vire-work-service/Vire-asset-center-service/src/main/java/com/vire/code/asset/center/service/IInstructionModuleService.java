package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.module.InstructionModuleAddForm;
import com.vire.code.asset.center.entity.form.module.InstructionModuleEditForm;
import com.vire.code.asset.center.entity.form.module.InstructionModuleSearchForm;
import com.vire.code.asset.center.entity.model.InstructionModule;
import com.vire.code.asset.center.entity.vo.module.InstructionModuleVO;


import java.util.List;

/**
 * <p>
 * 使用说明模块表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
public interface IInstructionModuleService extends IService<InstructionModule> {


    /**
     * 查询使用说明模块列表
     * @param instructionModuleSearchForm 查询条件
     * @return 使用说明模块列表
     */
    List<InstructionModuleVO> list(InstructionModuleSearchForm instructionModuleSearchForm);

    /**
     * 新增使用说明模块
     * @param instructionModuleAddForm 使用说明模块新增数据
     */
    void create(InstructionModuleAddForm instructionModuleAddForm);

    /**
     * 修改使用说明模块
     * @param instructionModuleEditForm 使用说明模块编辑数据
     */
    void update(InstructionModuleEditForm instructionModuleEditForm);

    /**
     * 删除使用说明模块
     * @param id ID
     */
    void delete(Long id);
}