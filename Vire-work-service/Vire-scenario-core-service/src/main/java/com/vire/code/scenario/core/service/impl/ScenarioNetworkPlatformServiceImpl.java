package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioNetworkPlatformMapper;
import com.vire.code.scenario.core.service.IScenarioNetworkPlatformService;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定网络平台设备表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:20
 */
@Service
public class ScenarioNetworkPlatformServiceImpl extends ServiceImpl<ScenarioNetworkPlatformMapper, ScenarioNetworkPlatform> implements IScenarioNetworkPlatformService {

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    public List<ScenarioNetworkPlatformVO> list(ScenarioNetworkPlatformSearchRequest searchRequest) {
        LambdaQueryWrapper<ScenarioNetworkPlatform> queryWrapper = Wrappers.<ScenarioNetworkPlatform>lambdaQuery();
        List<ScenarioNetworkPlatform> scenarioNetworkPlatformList = list(queryWrapper);
        return BeanUtil.copyToList(scenarioNetworkPlatformList,ScenarioNetworkPlatformVO.class);
    }

    @Override
    public ScenarioNetworkPlatformInfoVO getInfo(Long id) {
        ScenarioNetworkPlatform scenarioNetworkPlatform = getById(id);
        return BeanUtil.toBean(scenarioNetworkPlatform,ScenarioNetworkPlatformInfoVO.class);
    }

    @Override
    public Long create(ScenarioNetworkPlatformSaveRequest request) {
        validateExist(request.getScenarioId(),request.getNetworkId(),request.getPlatformId(),request.getComponentId(),null);
        ScenarioNetworkPlatform scenarioNetworkPlatform = BeanUtil.toBean(request,ScenarioNetworkPlatform.class);
        save(scenarioNetworkPlatform);
        return scenarioNetworkPlatform.getId();
    }

    private void validateExist(@NotNull(message = "想定ID不能为空") Long scenarioId, @NotNull(message = "网络ID不能为空") Long networkId, @NotNull(message = "平台ID不能为空") Long platformId, @NotNull(message = "组件ID不能为空") Long componentId, Long id) {
        LambdaQueryWrapper<ScenarioNetworkPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioNetworkPlatform.class)
                .eq(ScenarioNetworkPlatform::getScenarioId, scenarioId)
                .eq(ScenarioNetworkPlatform::getNetworkId, networkId)
                .eq(ScenarioNetworkPlatform::getPlatformId, platformId)
                .eq(ScenarioNetworkPlatform::getComponentId, componentId);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("该网络配置下平台组件已存在");
        }
    }

    @Override
    public void update(ScenarioNetworkPlatformEditRequest request) {
        validateExist(request.getScenarioId(),request.getNetworkId(),request.getPlatformId(),request.getComponentId(),request.getId());
        ScenarioNetworkPlatform scenarioNetworkPlatform = BeanUtil.toBean(request,ScenarioNetworkPlatform.class);
        updateById(scenarioNetworkPlatform);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(ScenarioNetworkPlatformDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

    @Override
    public Map<Long, List<ScenarioNetworkPlatform>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioNetworkPlatform> platformList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(platformList,ScenarioNetworkPlatform::getNetworkId);
    }

    @Override
    public List<ScenarioNetworkPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioNetworkPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveNetworkPlatform(List<GenerateScenarioSaveRequest.NetworkCommModel> networkCommList, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long networkId, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(networkCommList)) {
            return;
        }
        List<ScenarioNetworkPlatform> scenarioNetworkPlatformList = new ArrayList<>();
        for (GenerateScenarioSaveRequest.NetworkCommModel networkCommModel : networkCommList) {
            if (!platformMap.containsKey(networkCommModel.getPlatformName())) {
                throw new ServiceException("该网络中平台:" + networkCommModel.getPlatformName() + "不存在");
            }
            ScenarioPlatform scenarioPlatform = platformMap.get(networkCommModel.getPlatformName());
            if (!platformComponentMap.containsKey(scenarioPlatform.getId())) {
                throw new ServiceException("该网络中平台:" + networkCommModel.getPlatformName() + ":" + networkCommModel.getComponentName() +"组件不存在");
            }
            List<ScenarioPlatformComponent> platformComponents = platformComponentMap.get(scenarioPlatform.getId());
            Map<String, ScenarioPlatformComponent> componentMap = CollUtils.listToMap(platformComponents, ScenarioPlatformComponent::getComponentName);
            if (!componentMap.containsKey(networkCommModel.getComponentName())) {
                throw new ServiceException("该网络中平台:" + networkCommModel.getPlatformName() + ":" + networkCommModel.getComponentName() +"组件不存在");
            }
            ScenarioPlatformComponent platformComponent = componentMap.get(networkCommModel.getComponentName());

            ScenarioNetworkPlatform networkPlatform = new ScenarioNetworkPlatform();
            networkPlatform.setPlatformId(scenarioPlatform.getId());
            networkPlatform.setNetworkId(networkId);
            networkPlatform.setComponentId(platformComponent.getId());
            networkPlatform.setPlatformName(scenarioPlatform.getPlatformName());
            networkPlatform.setComponentName(platformComponent.getComponentName());
            networkPlatform.setScenarioId(scenarioId);
            networkPlatform.setVersionId(versionId);
            scenarioNetworkPlatformList.add(networkPlatform);
        }
        saveBatch(scenarioNetworkPlatformList);
    }


    private LambdaQueryWrapper<ScenarioNetworkPlatform> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioNetworkPlatform.class)
                .eq(ScenarioNetworkPlatform::getScenarioId,scenarioId)
                .eq(ScenarioNetworkPlatform::getVersionId,versionId);
    }
}
