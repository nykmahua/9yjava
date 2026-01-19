package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.PlatComponentInternalLink;
import com.vire.code.scenario.module.entity.model.PlatComponentInternalLinkAddForm;
import com.vire.code.scenario.module.entity.vo.core.PlatformComponentInfoVO;
import com.vire.code.scenario.module.mapper.PlatComponentInternalLinkMapper;
import com.vire.code.scenario.module.service.IPlatComponentInternalLinkService;
import com.vire.code.scenario.module.service.IPlatComponentService;
import com.vire.code.scenario.scenario.utils.CollUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 组件内部总线表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-19 17:29:21
 */
@Service
public class PlatComponentInternalLinkServiceImpl extends ServiceImpl<PlatComponentInternalLinkMapper, PlatComponentInternalLink> implements IPlatComponentInternalLinkService {

    @Resource
    private IPlatComponentService platComponentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm) {
        validateExist(platComponentInternalLinkAddForm.getPlatTypeId(),platComponentInternalLinkAddForm.getComponentId(),platComponentInternalLinkAddForm.getInternalLinkComponentId());
        PlatComponentInternalLink componentInternalLink = BeanUtil.toBean(platComponentInternalLinkAddForm, PlatComponentInternalLink.class);
        save(componentInternalLink);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm) {
        LambdaQueryWrapper<PlatComponentInternalLink> queryWrapper = buildLambdaQueryWrapper(platComponentInternalLinkAddForm.getPlatTypeId(), platComponentInternalLinkAddForm.getComponentId(), platComponentInternalLinkAddForm.getInternalLinkComponentId());
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<PlatComponentInternalLink>> selectMapByPlatTypeId(List<Long> platTypeIdList) {
        LambdaQueryWrapper<PlatComponentInternalLink> queryWrapper = Wrappers.lambdaQuery(PlatComponentInternalLink.class)
                .in(PlatComponentInternalLink::getPlatTypeId, platTypeIdList);
        List<PlatComponentInternalLink> platComponentInternalLinkList = list(queryWrapper);
        return CollUtils.groupBy(platComponentInternalLinkList,PlatComponentInternalLink::getPlatTypeId);
    }

    @Override
    public List<PlatComponentInternalLink> selectListByPlatTypeId(Long platTypeId) {
        LambdaQueryWrapper<PlatComponentInternalLink> queryWrapper = Wrappers.lambdaQuery(PlatComponentInternalLink.class)
                .eq(PlatComponentInternalLink::getPlatTypeId, platTypeId);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, List<String>> selectMapByPlatTypeIdAndComponentId(Long platTypeId, List<Long> componentIdList) {
        List<PlatformComponentInfoVO> platformComponentInfoList = platComponentService.selectListByPlatTypeId(platTypeId);
        Map<Long, String> platformComponentMap = CollUtils.listToMap(platformComponentInfoList, PlatformComponentInfoVO::getId, PlatformComponentInfoVO::getName);
        List<PlatComponentInternalLink> platComponentInternalLinks = selectListByPlatTypeId(platTypeId);

        Map<Long, List<PlatComponentInternalLink>> platComponentInternalLinkMap = CollUtils.groupBy(platComponentInternalLinks, PlatComponentInternalLink::getComponentId);
        Map<Long,List<String>> result = new HashMap<>();
        for (Map.Entry<Long, List<PlatComponentInternalLink>> entry : platComponentInternalLinkMap.entrySet()) {
            Long key = entry.getKey();

            List<PlatComponentInternalLink> value = entry.getValue();
            List<String> platformComponentNameList = new ArrayList<>();
            result.put(key,platformComponentNameList);
            for (PlatComponentInternalLink platComponentInternalLink : value) {
                Long internalLinkComponentId = platComponentInternalLink.getInternalLinkComponentId();
                if (!platformComponentMap.containsKey(internalLinkComponentId)) {
                    continue;
                }
                String platformComponentName = platformComponentMap.get(internalLinkComponentId);
                platformComponentNameList.add(platformComponentName);
            }
        }
        return result;
    }

    private void validateExist(Long platTypeId, Long componentId, Long internalLinkComponentId) {
        LambdaQueryWrapper<PlatComponentInternalLink> queryWrapper = buildLambdaQueryWrapper(platTypeId, componentId, internalLinkComponentId);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("该平台类型已存在该组件链");
        }
    }

    private LambdaQueryWrapper<PlatComponentInternalLink> buildLambdaQueryWrapper(Long platTypeId, Long componentId, Long internalLinkComponentId) {
        return Wrappers.lambdaQuery(PlatComponentInternalLink.class)
                .eq(PlatComponentInternalLink::getPlatTypeId, platTypeId)
                .eq(PlatComponentInternalLink::getComponentId, componentId)
                .eq(PlatComponentInternalLink::getInternalLinkComponentId, internalLinkComponentId);
    }
}
