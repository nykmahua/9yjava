package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.module.entity.model.RecentAccessParaModule;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 17:22
 */
public interface IRecentAccessModuleService extends IService<RecentAccessParaModule> {

    void addAccess(RecentAccessAddReq req);

    void deleteAccess(Long userId, List<Long> moduleIds);

    /**
     * 获取当前用户最近访问模型记录
     * @param userId
     * @return
     */
    List<ParaModuleVo> selectRecentList(Long userId);

    /**
     * 请求用户最近访问记录
     * @param userId
     */
    void clearRecentAccess(Long userId);
}
