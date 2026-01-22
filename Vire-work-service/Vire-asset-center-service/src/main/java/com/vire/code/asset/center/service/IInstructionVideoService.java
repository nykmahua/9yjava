package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.video.InstructionVideoAddForm;
import com.vire.code.asset.center.entity.form.video.InstructionVideoEditForm;
import com.vire.code.asset.center.entity.form.video.InstructionVideoSearchForm;
import com.vire.code.asset.center.entity.model.InstructionVideo;
import com.vire.code.asset.center.entity.vo.video.InstructionVideoVO;

import java.util.List;

/**
 * <p>
 * 使用说明视频表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
public interface IInstructionVideoService extends IService<InstructionVideo> {

    /**
     * 查询使用说明视频列表
     * @param instructionVideoSearchForm 查询条件
     * @return 使用说明视频列表
     */
    List<InstructionVideoVO> list(InstructionVideoSearchForm instructionVideoSearchForm);

    /**
     * 新增使用说明视频
     * @param instructionVideoAddForm 使用说明视频新增数据
     */
    void create(InstructionVideoAddForm instructionVideoAddForm);

    /**
     * 编辑使用说明视频
     * @param instructionVideoEditForm 使用说明视频编辑数据
     */
    void update(InstructionVideoEditForm instructionVideoEditForm);

    /**
     * 删除使用说明视频
     * @param id ID
     */
    void delete(Long id);
}