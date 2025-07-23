package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.convert.IModelRouteNetworkConvert;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelRouteNetwork;
import com.vire.code.scenario.module.entity.vo.ModelRouteNetworkVo;
import com.vire.code.scenario.module.mapper.ModelRouteNetworkMapper;
import com.vire.code.scenario.module.service.IModelRouteNetworkService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 路网数据 服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-07-22 09:43:41
 */
@Service
public class ModelRouteNetworkServiceImpl extends ServiceImpl<ModelRouteNetworkMapper, ModelRouteNetwork> implements IModelRouteNetworkService {


    @Resource
    private IModelRouteNetworkConvert modelRouteNetworkConvert;

    @Override
    public List<ModelRouteNetworkVo> getAll(String searchString) {
        LambdaQueryWrapper<ModelRouteNetwork> query = Wrappers.lambdaQuery();
        query.orderByAsc(ModelRouteNetwork::getCreateTime);
        if (StringUtils.isNotBlank(searchString)) {
            query.like(ModelRouteNetwork::getName, searchString);
        }

        Collection<ModelRouteNetwork> ModelRouteNetworks = baseMapper.selectList(query);
        return ModelRouteNetworks.stream()
                .map(ModelRouteNetwork -> modelRouteNetworkConvert.sourceToTarget(ModelRouteNetwork))
                .collect(Collectors.toList());
    }

    @Override
    public ModelRouteNetworkVo get(Long id) {
        ModelRouteNetwork routeNetwork = baseMapper.selectById(id);
        return modelRouteNetworkConvert.sourceToTarget(routeNetwork);
    }

    @Override
    public void create(ModelRouteNetworkCreateRequest request) {
        ModelRouteNetwork routeNetwork = modelRouteNetworkConvert.toEntity(request);
        routeNetwork.setUpdateTime(LocalDateTime.now());
        routeNetwork.setCreateTime(LocalDateTime.now());
        baseMapper.insert(routeNetwork);
    }

    @Override
    public void modify(Long id, ModelRouteNetworkModifyRequest request) {
        ModelRouteNetwork routeNetwork = baseMapper.selectById(id);
        if (routeNetwork == null) {
            throw new ServiceException("路网数据不存在");
        }

        ModelRouteNetwork newModelRouteNetwork = modelRouteNetworkConvert.toEntity(request);
        newModelRouteNetwork.setId(id);
        newModelRouteNetwork.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(newModelRouteNetwork);
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
