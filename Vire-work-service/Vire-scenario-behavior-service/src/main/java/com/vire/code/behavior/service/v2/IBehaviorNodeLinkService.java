package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkDeleteRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSearchRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;

import java.util.List;

/**
 * <p>
 * 行为与节点关联表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
public interface IBehaviorNodeLinkService extends IService<BehaviorNodeLink> {

    Page<BehaviorNodeLinkVO> selectPage(Page<BehaviorNodeLink> page, BehaviorNodeLinkSearchRequest searchRequest);

    List<BehaviorNodeLinkVO> list(BehaviorNodeLinkSearchRequest searchRequest);

    BehaviorNodeLinkInfoVO getInfo(Long id);

    Long create(BehaviorNodeLinkSaveRequest request);

    void update(BehaviorNodeLinkEditRequest request);

    void delete(Long id);

    void deleteBatch(BehaviorNodeLinkDeleteRequest request);

}
