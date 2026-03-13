package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSearchRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorGroup;
import com.vire.code.behavior.entity.vo.v2.behavior.group.BehaviorGroupVO;

import java.util.List;

/**
 * <p>
 * 行为组服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
public interface IBehaviorGroupService extends IService<BehaviorGroup> {

    /**
     * 获取行为树结构
     * @param searchRequest 查询条件
     * @return 行为树结构
     */
    List<BehaviorGroupVO> tree(BehaviorGroupSearchRequest searchRequest);

    /**
     * 新增行为组
     * @param request 新增数据
     * @return ID
     */
    Long create(BehaviorGroupSaveRequest request);

    /**
     * 修改行为组
     * @param request 修改数据
     */
    void update(BehaviorGroupEditRequest request);

    /**
     * 删除行为组
     * @param id ID
     */
    void delete(Long id);


}
