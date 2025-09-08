package com.vire.code.evaluate.service;

import com.vire.code.evaluate.entity.form.OperatorInfoModifyForm;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.entity.form.OperatorInfoAddForm;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 算子信息 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
public interface IOperatorInfoService extends IService<OperatorInfo> {
    /**
     * 新增算子
     *
     * @param para 算子参数
     * @return
     */
    OperatorInfo addOperator(OperatorInfoAddForm para);

    void modifyOperator(int id, OperatorInfoModifyForm para);

    /**
     * 根据名称搜索算子
     *
     * @param key 搜索关键词，可为空
     */
    List<OperatorInfoVo> getAll(String key);

    /**
     * 根据id删除算子
     *
     * @param id 算子id
     * @return 是否删除成功
     */
    void deleteOperatorById(Integer id);
}
