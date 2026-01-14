package com.vire.code.scenario.plugin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketEditForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketSearchForm;
import com.vire.code.scenario.plugin.entity.model.PluginMarket;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketTreeVO;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketVO;
import com.vire.code.scenario.plugin.enums.PluginMarketTypeEnum;
import com.vire.code.scenario.plugin.mapper.PluginMarketMapper;
import com.vire.code.scenario.plugin.service.IPluginMarketService;
import com.vire.code.scenario.scenario.utils.CollUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 插件市场表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-14 10:23:39
 */
@Service
public class PluginMarketServiceImpl extends ServiceImpl<PluginMarketMapper, PluginMarket> implements IPluginMarketService {

    @Override
    public List<PluginMarketVO> list(PluginMarketSearchForm pluginMarketSearchForm) {
        List<PluginMarket> pluginMarkets = selectListByEnableAndPluginType(CommonConstants.TRUE.toString(),pluginMarketSearchForm.getPluginType());
        return buildPluginMarketVO(pluginMarkets);
    }

    @Override
    public List<PluginMarketTreeVO> selectTreeList(PluginMarketSearchForm pluginMarketSearchForm) {
        List<PluginMarket> pluginMarkets = selectListByEnableAndPluginType(null,null);
        Map<String, List<PluginMarket>> pluginMarketMap = CollUtils.groupBy(pluginMarkets, PluginMarket::getPluginType);
        return buildPluginMarketTreeVO(pluginMarketMap);
    }

    @Override
    public void update(PluginMarketEditForm pluginMarketEditForm) {
        PluginMarket pluginMarket = validateExist(pluginMarketEditForm.getId());

        if (StrUtil.isNotBlank(pluginMarketEditForm.getDescription())) {
            pluginMarket.setDescription(pluginMarketEditForm.getDescription());
        }

        if (StrUtil.isNotBlank(pluginMarketEditForm.getEnable())) {
            pluginMarket.setEnable(pluginMarketEditForm.getEnable());
        }

        updateById(pluginMarket);
    }

    private List<PluginMarketVO> buildPluginMarketVO(List<PluginMarket> pluginMarkets) {
        List<PluginMarketVO> result = new ArrayList<>();
        PluginMarketVO pluginMarketVO;
        for (PluginMarket pluginMarket : pluginMarkets) {
            pluginMarketVO = BeanUtil.toBean(pluginMarket, PluginMarketVO.class);
            pluginMarketVO.setLabel(pluginMarket.getName());
            pluginMarketVO.setValue(pluginMarket.getSign());
            result.add(pluginMarketVO);
        }
        return result;
    }

    private List<PluginMarketTreeVO> buildPluginMarketTreeVO(Map<String, List<PluginMarket>> pluginMarketMap) {
        List<PluginMarketTreeVO> result = new ArrayList<>();
        PluginMarketTreeVO pluginMarketTreeVO;
        for (Map.Entry<String, List<PluginMarket>> entry : pluginMarketMap.entrySet()) {
            String key = entry.getKey();
            List<PluginMarket> value = entry.getValue();

            pluginMarketTreeVO = new PluginMarketTreeVO();
            String description = PluginMarketTypeEnum.getDescriptionByPluginType(key);
            pluginMarketTreeVO.setName(description);

            List<PluginMarketVO> pluginMarketVOList = buildPluginMarketVO(value);
            pluginMarketTreeVO.setPluginMarketList(pluginMarketVOList);
            result.add(pluginMarketTreeVO);
        }
        return result;
    }

    private List<PluginMarket> selectListByEnableAndPluginType(String enable,String pluginType) {
        LambdaQueryWrapper<PluginMarket> queryWrapper = buildLambdaQueryWrapper(enable,pluginType);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<PluginMarket> buildLambdaQueryWrapper(String enable,String pluginType) {
        return Wrappers.lambdaQuery(PluginMarket.class)
                .eq(StrUtil.isNotBlank(enable),PluginMarket::getEnable,enable)
                .eq(StrUtil.isNotBlank(pluginType),PluginMarket::getPluginType,pluginType);
    }

    private PluginMarket validateExist(Long id) {
        PluginMarket pluginMarket = getById(id);
        if (ObjectUtil.isNull(pluginMarket)) {
            throw new ServiceException("插件不存在");
        }
        return pluginMarket;
    }
}
