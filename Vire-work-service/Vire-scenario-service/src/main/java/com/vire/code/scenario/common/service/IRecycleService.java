package com.vire.code.scenario.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.scenario.common.entity.form.RecycleSearchForm;
import com.vire.code.scenario.common.entity.model.Recycle;
import com.vire.code.scenario.common.entity.vo.RecycleVo;

import java.util.Date;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:21
 */
public interface IRecycleService extends IService<Recycle> {

    /**
     * 搜索回收站的记录
     * @param form
     * @return
     */
    PageResult<RecycleVo> search(RecycleSearchForm form);

    /**
     * 添加回收站记录
     * @param form
     */
    void add(RecycleAddForm form);

    void addBatch(List<RecycleAddForm> forms);

    /**
     * 清除回收站记录
     * @param recycleId
     */
    void clear(Long recycleId);

    /**
     * 恢复回收站记录
     * @param recycleId
     */
    void recover(Long recycleId);

    /**
     * 批量清除
     * @param ids
     */
    List<String> batchClear(List<Long> ids);

    /**
     * 批量恢复
     * @param ids
     */
    List<String> batchRecover(List<Long> ids);

    /**
     * 清除指定类型的所有回收站记录
     * @param type
     * @return 清除失败的回收站记录名
     */
    List<String> clearAll(int type);

    List<String> recoverAll(int type);

    void deleteExpiredPermanently(Date expireDate);

}
