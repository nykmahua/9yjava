package com.vire.code.instruction.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.instruction.entity.form.banner.InstructionBannerAddForm;
import com.vire.code.instruction.entity.form.banner.InstructionBannerEditForm;
import com.vire.code.instruction.entity.form.banner.InstructionBannerSearchForm;
import com.vire.code.instruction.entity.model.InstructionBanner;
import com.vire.code.instruction.entity.vo.banner.InstructionBannerVO;

import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 使用说明轮播图服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:21
 */
public interface IInstructionBannerService extends IService<InstructionBanner> {

    /**
     * 查询使用说明轮播图列表
     * @param instructionBannerSearchForm 查询条件
     * @return 使用说明轮播图列表
     */
    List<InstructionBannerVO> list(InstructionBannerSearchForm instructionBannerSearchForm);

    /**
     * 新增使用说明轮播图
     * @param instructionBannerAddForm 新增使用说明轮播图数据
     */
    void create(InstructionBannerAddForm instructionBannerAddForm);

    /**
     * 编辑使用说明轮播图
     * @param instructionBannerEditForm 编辑使用说明轮播图数据
     */
    void update(InstructionBannerEditForm instructionBannerEditForm);

    /**
     * 删除使用说明轮播图
     * @param id ID
     */
    void delete(Long id);
}