package com.vire.code.behavior.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.behavior.BehaviorCategoryEditRequest;
import com.vire.code.behavior.entity.model.BehaviorCategory;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-27 17:12:12
 */
public interface IBehaviorCategoryService extends IService<BehaviorCategory> {


    /**
     * 修改行为树
     * @param editRequest 修改数据
     */
    void update(BehaviorCategoryEditRequest editRequest);
}