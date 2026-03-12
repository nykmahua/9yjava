package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkConfig;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformVO;
import com.vire.code.scenario.core.enums.NetworkTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioNetworkConfigMapper;
import com.vire.code.scenario.core.service.IScenarioNetworkConfigService;
import com.vire.code.scenario.core.service.IScenarioNetworkPlatformService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定网络配置表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:19
 */
@Service
public class ScenarioNetworkConfigServiceImpl extends ServiceImpl<ScenarioNetworkConfigMapper, ScenarioNetworkConfig> implements IScenarioNetworkConfigService {

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private IScenarioNetworkPlatformService networkPlatformService;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;


    @Override
    public List<ScenarioNetworkConfigVO> list(ScenarioNetworkConfigSearchRequest searchRequest) {
        LambdaQueryWrapper<ScenarioNetworkConfig> queryWrapper = buildLambdaQueryWrapper(searchRequest.getScenarioId(),searchRequest.getKeyword());
        List<ScenarioNetworkConfig> scenarioNetworkConfigList = list(queryWrapper);
        return buildScenarioNetworkConfigVO(searchRequest.getScenarioId(),scenarioNetworkConfigList);
    }

    private List<ScenarioNetworkConfigVO> buildScenarioNetworkConfigVO(Long scenarioId,List<ScenarioNetworkConfig> scenarioNetworkConfigList) {
        List<ScenarioNetworkConfigVO> scenarioNetworkConfigVOS = BeanUtil.copyToList(scenarioNetworkConfigList, ScenarioNetworkConfigVO.class);
        // 1.查询网络平台配置
        List<ScenarioNetworkPlatform> scenarioNetworkPlatformList = networkPlatformService.selectListByScenarioId(scenarioId);
        // 2.查询当前想定所有平台
        List<ScenarioPlatformVO> allScenarioPlatformList = scenarioPlatformService.selectListOnlyCommByScenarioId(scenarioId);
        // 3.计算差集
        List<ScenarioPlatformVO> differencePlatform = getPlatformDifferenceSet(allScenarioPlatformList,scenarioNetworkPlatformList);
        // 4.分组
        Map<Long, List<ScenarioNetworkPlatform>> networkPlatformMap = CollUtils.groupBy(scenarioNetworkPlatformList, ScenarioNetworkPlatform::getNetworkId);

        // 5.组装数据
        for (ScenarioNetworkConfigVO scenarioNetworkConfigVO : scenarioNetworkConfigVOS) {
            if (!networkPlatformMap.containsKey(scenarioNetworkConfigVO.getId())) {
                continue;
            }
            List<ScenarioNetworkPlatform> networkPlatforms = networkPlatformMap.get(scenarioNetworkConfigVO.getId());
            List<ScenarioNetworkConfigVO.ScenarioNetworkPlatformInfoVO> networkConfigVOList = BeanUtil.copyToList(networkPlatforms, ScenarioNetworkConfigVO.ScenarioNetworkPlatformInfoVO.class);
            scenarioNetworkConfigVO.setNetworkPlatformInfoList(networkConfigVOList);
        }
        // 6.添加默认网络
        addDefaultNetworkConfig(differencePlatform,scenarioNetworkConfigVOS);
        return scenarioNetworkConfigVOS;
    }

    @Override
    public ScenarioNetworkConfigInfoVO getInfo(Long id) {
        ScenarioNetworkConfig scenarioNetworkConfig = validateExist(id);
        return BeanUtil.toBean(scenarioNetworkConfig,ScenarioNetworkConfigInfoVO.class);
    }

    @Override
    public Long create(ScenarioNetworkConfigSaveRequest request) {
        validateNameExist(request.getScenarioId(),request.getNetworkName(),null);
        ScenarioNetworkConfig scenarioNetworkConfig = BeanUtil.toBean(request,ScenarioNetworkConfig.class);
        Long versionId = scenarioCache.getCurrentVersionId(request.getScenarioId());
        scenarioNetworkConfig.setVersionId(versionId);
        save(scenarioNetworkConfig);
        return scenarioNetworkConfig.getId();
    }

    @Override
    public void update(ScenarioNetworkConfigEditRequest request) {
        validateExist(request.getId());
        validateNameExist(request.getScenarioId(),request.getNetworkName(),request.getId());
        ScenarioNetworkConfig scenarioNetworkConfig = BeanUtil.toBean(request,ScenarioNetworkConfig.class);
        updateById(scenarioNetworkConfig);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(ScenarioNetworkConfigDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

    @Override
    public Map<Long, ScenarioNetworkConfig> selectMapByScenarioIdAndNetworkConfigId(Long scenarioId, Collection<Long> networkConfigId) {
        LambdaQueryWrapper<ScenarioNetworkConfig> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.in(ScenarioNetworkConfig::getId,networkConfigId);
        List<ScenarioNetworkConfig> scenarioNetworkConfigs = list(queryWrapper);
        return CollUtils.listToMap(scenarioNetworkConfigs,ScenarioNetworkConfig::getId);
    }

    @Override
    public List<ScenarioNetworkConfig> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioNetworkConfig> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, Map<Long, String>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioNetworkConfig> scenarioNetworkConfigList = selectListByScenarioId(scenarioId);
        Map<Long, ScenarioNetworkConfig> networkConfigMap = CollUtils.listToMap(scenarioNetworkConfigList, ScenarioNetworkConfig::getId);
        List<ScenarioNetworkPlatform> networkPlatforms = networkPlatformService.selectListByScenarioId(scenarioId);
        Map<Long, List<ScenarioNetworkPlatform>> networkPlatformMap = CollUtils.groupBy(networkPlatforms, ScenarioNetworkPlatform::getPlatformId);

        Map<Long,Map<Long,String>> resultMap = new HashMap<>();
        for (Map.Entry<Long, List<ScenarioNetworkPlatform>> entry : networkPlatformMap.entrySet()) {
            Long key = entry.getKey();
            List<ScenarioNetworkPlatform> value = entry.getValue();

            Map<Long,String> commNetworkMap = new HashMap<>();
            for (ScenarioNetworkPlatform scenarioNetworkPlatform : value) {
                if (!networkConfigMap.containsKey(scenarioNetworkPlatform.getNetworkId())) {
                    continue;
                }
                ScenarioNetworkConfig scenarioNetworkConfig = networkConfigMap.get(scenarioNetworkPlatform.getNetworkId());
                commNetworkMap.put(scenarioNetworkPlatform.getComponentId(),scenarioNetworkConfig.getNetworkName());
            }
            resultMap.put(key,commNetworkMap);
        }
        return resultMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveNetwork(List<GenerateScenarioSaveRequest.NetworkModel> networkConfigList, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(networkConfigList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.NetworkModel networkModel : networkConfigList) {
            ScenarioNetworkConfig networkConfig = BeanUtil.toBean(networkModel, ScenarioNetworkConfig.class);
            String networkType = NetworkTypeEnum.getScript(networkConfig.getNetworkType());
            networkConfig.setNetworkType(networkType);
            networkConfig.setScenarioId(scenarioId);
            networkConfig.setVersionId(versionId);
            save(networkConfig);

            List<GenerateScenarioSaveRequest.NetworkCommModel> networkCommList = networkModel.getNetworkCommList();
            networkPlatformService.saveNetworkPlatform(networkCommList,platformMap,platformComponentMap,networkConfig.getId(),scenarioId,versionId);
        }
    }

    private LambdaQueryWrapper<ScenarioNetworkConfig> buildLambdaQueryWrapper(Long scenarioId,String keyword) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioNetworkConfig.class)
                .like(StrUtils.isNotBlank(keyword),ScenarioNetworkConfig::getNetworkName,keyword)
                .eq(ScenarioNetworkConfig::getScenarioId,scenarioId)
                .eq(ScenarioNetworkConfig::getVersionId,versionId);
    }

    private void validateNameExist(Long scenarioId,String name,Long id) {
        LambdaQueryWrapper<ScenarioNetworkConfig> queryWrapper = Wrappers.lambdaQuery(ScenarioNetworkConfig.class);
        queryWrapper.eq(ScenarioNetworkConfig::getScenarioId,scenarioId)
                        .eq(ScenarioNetworkConfig::getNetworkName,name)
                        .ne(ObjectUtil.isNotNull(id),ScenarioNetworkConfig::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("想定网络配置表名称已存在");
        }
    }

    private ScenarioNetworkConfig validateExist(Long id) {
        ScenarioNetworkConfig scenarioNetworkConfig = getById(id);
        if (ObjectUtil.isNull(scenarioNetworkConfig)) {
            throw new ServiceException("想定网络配置表不存在");
        }
        return scenarioNetworkConfig;
    }


    private List<ScenarioPlatformVO> getPlatformDifferenceSet(List<ScenarioPlatformVO> allScenarioPlatformList, List<ScenarioNetworkPlatform> scenarioNetworkPlatformList) {
        if (CollUtils.isEmpty(scenarioNetworkPlatformList)) {
            return allScenarioPlatformList;
        }
        List<Long> platformIdList = CollUtils.mapToList(scenarioNetworkPlatformList, ScenarioNetworkPlatform::getPlatformId);
        return allScenarioPlatformList.stream()
                .filter(item -> !platformIdList.contains(item.getId()))
                .collect(Collectors.toList());
    }

    private void addDefaultNetworkConfig(List<ScenarioPlatformVO> differencePlatform, List<ScenarioNetworkConfigVO> scenarioNetworkConfigVOS) {
        ScenarioNetworkConfigVO scenarioNetworkConfigVO = new ScenarioNetworkConfigVO();
        scenarioNetworkConfigVOS.add(scenarioNetworkConfigVO);
        scenarioNetworkConfigVO.setNetworkName("default");
        if (CollUtils.isNotEmpty(differencePlatform)) {
            ScenarioNetworkConfigVO.ScenarioNetworkPlatformInfoVO scenarioNetworkPlatformInfoVO;
            for (ScenarioPlatformVO platformVO : differencePlatform) {
                List<ScenarioPlatformVO.ComponentListVO> components = platformVO.getComponents();
                for (ScenarioPlatformVO.ComponentListVO component : components) {
                    scenarioNetworkPlatformInfoVO = new ScenarioNetworkConfigVO.ScenarioNetworkPlatformInfoVO();
                    scenarioNetworkPlatformInfoVO.setPlatformId(platformVO.getId());
                    scenarioNetworkPlatformInfoVO.setPlatformName(platformVO.getName());
                    scenarioNetworkPlatformInfoVO.setComponentId(component.getId());
                    scenarioNetworkPlatformInfoVO.setComponentName(component.getName());
                }
            }
        }
    }
}
