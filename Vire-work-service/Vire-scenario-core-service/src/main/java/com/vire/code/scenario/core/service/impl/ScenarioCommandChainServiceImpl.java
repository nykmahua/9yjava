package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChain;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChainPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ScenarioCommandChainListVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioCommandChainMapper;
import com.vire.code.scenario.core.service.IScenarioCommandChainPlatformService;
import com.vire.code.scenario.core.service.IScenarioCommandChainService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 指挥链表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
@Service
public class ScenarioCommandChainServiceImpl extends ServiceImpl<ScenarioCommandChainMapper, ScenarioCommandChain> implements IScenarioCommandChainService {

    @Resource
    private IScenarioCommandChainPlatformService chainCommandPlatformService;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editChainCommand(ScenarioCommandChainEditForm para) {
        Long scenarioId = para.getScenarioId();

        List<ScenarioCommandChainEditForm.CommanderChain> relationList = para.getRelationList();
        for (ScenarioCommandChainEditForm.CommanderChain commanderChain : relationList) {
            Long commandChainId = getByChainNameAndScenarioId(commanderChain.getChainName(), scenarioId);
            Long platformId = scenarioPlatformService.getByPlatformNameAndScenarioId(commanderChain.getPlatform(),scenarioId);
            // 为空时添加为分配
            if (StrUtils.isBlank(commanderChain.getOperator())) {
                chainCommandPlatformService.saveChainPlatform(platformId,commandChainId,scenarioId);
            } else if ("delete_node".equals(commanderChain.getOperator())) {
                chainCommandPlatformService.deleteChainPlatform(platformId,commandChainId,scenarioId);
            } else if ("add_chain".equals(commanderChain.getOperator())) {
                ScenarioCommandChain chainCommand = new ScenarioCommandChain();
                chainCommand.setScenarioId(scenarioId);
                chainCommand.setCommandChainName(commanderChain.getChainName());
                chainCommand.setCommander(commanderChain.getPlatform());
                save(chainCommand);
            }
        }
    }

    @Override
    public List<ScenarioCommandChainListVO> selectChainCommandByScenarioId(Long scenarioId) {

        initDefault(scenarioId);

        List<ScenarioCommandChain> chainCommandList = selectListByScenarioId(scenarioId);
        List<String> scenarioPlatformNames = scenarioPlatformService.selectScenarioPlatformNameByScenarioId(scenarioId);

        Map<Long,List<ScenarioCommandChainPlatform>> chainPlatformMap = chainCommandPlatformService.selectMapByScenarioId(scenarioId);

        List<ScenarioCommandChainListVO> result = new ArrayList<>();
        ScenarioCommandChainListVO chainCommandListVO;
        for (ScenarioCommandChain chainCommand : chainCommandList) {
            chainCommandListVO = new ScenarioCommandChainListVO();
            result.add(chainCommandListVO);
            // 已分配平台名称
            List<String> allocatedPlatformName = getAllocatedPlatform(chainCommand, chainPlatformMap, scenarioId);
            // 未分配平台名称
            Collection<String> subtractPlatformName = CollUtils.subtract(scenarioPlatformNames, allocatedPlatformName);

            chainCommandListVO.setChainName(chainCommand.getCommandChainName());
            chainCommandListVO.setSubChains(processChains(allocatedPlatformName,subtractPlatformName));
        }
        return result;
    }

    @Override
    public List<ScenarioCommandChain> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId,null);
        return list(queryWrapper);
    }

    private void initDefault(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId,"default");
        if (count(queryWrapper) > 0) {
            return;
        }
        ScenarioCommandChain chainCommand = new ScenarioCommandChain();
        chainCommand.setCommandChainName("default");
        chainCommand.setScenarioId(scenarioId);
        save(chainCommand);
    }

    private List<ScenarioCommandChainListVO.Chain> processChains(List<String> allocatedPlatformName, Collection<String> subtractPlatformName) {
        List<ScenarioCommandChainListVO.Chain> result = new ArrayList<>(doProcessChains(allocatedPlatformName, true));
        result.addAll(doProcessChains(subtractPlatformName,false));
        return result;
    }

    private List<ScenarioCommandChainListVO.Chain> doProcessChains(Collection<String> platformNameList, boolean isAllocated) {
        List<ScenarioCommandChainListVO.Chain> result = new ArrayList<>();
        if (CollUtils.isNotEmpty(platformNameList)) {
            ScenarioCommandChainListVO.Chain chain;
            ScenarioCommandChainListVO.Platform platform;
            for (String platformName : platformNameList) {
                chain = new ScenarioCommandChainListVO.Chain();
                result.add(chain);
                // TODO 设置为平台名称，暂时不清楚这块是否是指挥官
                if (isAllocated) {
                    chain.setRootName(platformName);
                } else {
                    chain.setRootName("unallocated platform");
                }
                platform = new ScenarioCommandChainListVO.Platform();
                chain.setPlatList(Collections.singletonList(platform));
                platform.setPlatName(platformName);
                platform.setSide("");
                platform.setPlatCommander("");
            }
        }
        return result;
    }

    private List<String> getAllocatedPlatform(ScenarioCommandChain chainCommand, Map<Long, List<ScenarioCommandChainPlatform>> chainPlatformMap, Long scenarioId) {
        if (chainPlatformMap.containsKey(chainCommand.getId())) {
            // 已分配平台数据
            List<ScenarioCommandChainPlatform> chainCommandPlatformList = chainPlatformMap.get(chainCommand.getId());
            List<Long> platformIdList = CollUtils.mapToList(chainCommandPlatformList, ScenarioCommandChainPlatform::getPlatformId);
            return scenarioPlatformService.selectScenarioPlatformNameByPlatformIdAndScenarioId(platformIdList,scenarioId);
        }
        return Collections.emptyList();
    }

    private Long getByChainNameAndScenarioId(String commandChainName,Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChain> queryWrapper = buildLambdaQueryWrapper(scenarioId, commandChainName);
        ScenarioCommandChain scenarioCommandChain = getOne(queryWrapper);
        if (ObjectUtil.isNull(scenarioCommandChain)) {
            throw new ServiceException("指挥链数据为空");
        }
        return scenarioCommandChain.getId();
    }

    private LambdaQueryWrapper<ScenarioCommandChain> buildLambdaQueryWrapper(Long scenarioId,String commandChainName) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioCommandChain.class)
                .eq(ScenarioCommandChain::getScenarioId, scenarioId)
                .eq(ScenarioCommandChain::getVersionId,versionId)
                .eq(StrUtils.isNotBlank(commandChainName),ScenarioCommandChain::getCommandChainName,commandChainName);
    }
}
