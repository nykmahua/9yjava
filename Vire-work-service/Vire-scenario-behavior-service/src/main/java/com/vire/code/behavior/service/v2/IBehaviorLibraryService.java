package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.behavior.entity.form.v2.behavior.library.*;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为库服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
public interface IBehaviorLibraryService extends IService<BehaviorLibrary> {

    BehaviorLibraryInfoVO getInfo(Long id);

    Long create(BehaviorLibrarySaveRequest request);

    void update(BehaviorLibraryEditRequest request);

    void delete(Long id);

    List<BehaviorLibrary> selectListByKeyword(String keyword);

    /**
     * 查询行为库数据
     * @param keyword 查询条件
     * @return 行为库数据
     */
    Map<Long,List<BehaviorLibraryVO>> selectMapByKeyword(String keyword);

    /**
     * 校验行为库是否存在
     * @param behaviorId 行为 ID
     * @return 行为库
     */
    BehaviorLibrary validateExist(Long behaviorId);

    /**
     * 校验行为脚本
     * @param validateScriptRequest 请求
     */
    void validateBehavior(BehaviorValidateScriptRequest validateScriptRequest);

    /**
     * 删除行为库
     * @param groupId 组 ID
     */
    void deleteByGroupId(Long groupId);
}
