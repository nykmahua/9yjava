package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为库参数表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-06 17:03:34
 */
public interface IBehaviorParamService extends IService<BehaviorParam> {


    /**
     * 保存行为参数
     * @param variables 参数
     * @param businessId 业务 ID
     * @param businessType 业务类型
     */
    void saveBehaviorParam(List<BehaviorParam> variables, Long businessId, String businessType);

    /**
     * 查询参数列表
     * @param id 业务 ID
     * @param businessType 业务类型
     * @return 参数列表
     */
    List<BehaviorParam> selectBehaviorParamByBusinessIdAndBusinessType(Long id, String businessType);


    /**
     * 查询参数 Map
     * @param businessIdList 业务 ID 集合
     * @param businessType 业务类型
     * @return 参数 Map
     */
    Map<Long,List<BehaviorParam>> selectBehaviorParamByBusinessIdAndBusinessType(List<Long> businessIdList,String businessType);

    /**
     * 查询参数集合
     * @param id 业务 ID
     * @param businessType 业务类型
     * @return 参数集合
     */
    List<BehaviorParam> getInfo(Long id, String businessType);

    /**
     * 保存行为参数
     * @param variables 参数
     * @param businessId 业务 ID
     * @param businessType 业务类型
     */
    void updateBehaviorParam(List<BehaviorParam> variables,Long businessId, String businessType);

    /**
     * 删除参数数据
     * @param businessIds 业务 ID
     * @param businessType 业务类型
     */
    void deleteByBusinessIdAndBusinessType(List<Long> businessIds, String businessType);
}
