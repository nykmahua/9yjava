package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkDeleteRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSearchRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;
import com.vire.code.behavior.mapper.v2.BehaviorNodeLinkMapper;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 行为与节点关联表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
@Service
public class BehaviorNodeLinkServiceImpl extends ServiceImpl<BehaviorNodeLinkMapper, BehaviorNodeLink> implements IBehaviorNodeLinkService {

    @Override
    public Page<BehaviorNodeLinkVO> selectPage(Page<BehaviorNodeLink> page, BehaviorNodeLinkSearchRequest searchRequest) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.<BehaviorNodeLink>lambdaQuery();
        Page<BehaviorNodeLink> behaviorNodeLinkPage = page(page,queryWrapper);
        return PageConvertUtil.convert(behaviorNodeLinkPage,BehaviorNodeLinkVO.class);
    }

    @Override
    public List<BehaviorNodeLinkVO> list(BehaviorNodeLinkSearchRequest searchRequest) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.<BehaviorNodeLink>lambdaQuery();
        List<BehaviorNodeLink> behaviorNodeLinkList = list(queryWrapper);
        return BeanUtil.copyToList(behaviorNodeLinkList,BehaviorNodeLinkVO.class);
    }

    @Override
    public BehaviorNodeLinkInfoVO getInfo(Long id) {
        BehaviorNodeLink behaviorNodeLink = validateExist(id);
        return BeanUtil.toBean(behaviorNodeLink,BehaviorNodeLinkInfoVO.class);
    }

    @Override
    public Long create(BehaviorNodeLinkSaveRequest request) {
        BehaviorNodeLink behaviorNodeLink = BeanUtil.toBean(request,BehaviorNodeLink.class);
        save(behaviorNodeLink);
        return behaviorNodeLink.getId();
    }

    @Override
    public void update(BehaviorNodeLinkEditRequest request) {
        validateExist(request.getId());
        BehaviorNodeLink behaviorNodeLink = BeanUtil.toBean(request,BehaviorNodeLink.class);
        updateById(behaviorNodeLink);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.lambdaQuery(BehaviorNodeLink.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为与节点关联表名称已存在");
        }
    }

    private BehaviorNodeLink validateExist(Long id) {
        BehaviorNodeLink behaviorNodeLink = getById(id);
        if (ObjectUtil.isNull(behaviorNodeLink)) {
            throw new ServiceException("行为与节点关联表不存在");
        }
        return behaviorNodeLink;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(BehaviorNodeLinkDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

}
