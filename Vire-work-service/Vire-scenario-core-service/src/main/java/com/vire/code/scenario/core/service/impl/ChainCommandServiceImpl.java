package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.chain.ChainCommanderEditForm;
import com.vire.code.scenario.core.entity.model.scenario.ChainCommand;
import com.vire.code.scenario.core.entity.model.scenario.ChainCommandPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ChainCommandListVO;
import com.vire.code.scenario.core.mapper.scenario.ChainCommandMapper;
import com.vire.code.scenario.core.service.IChainCommandPlatformService;
import com.vire.code.scenario.core.service.IChainCommandService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils;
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
public class ChainCommandServiceImpl extends ServiceImpl<ChainCommandMapper, ChainCommand> implements IChainCommandService {

    @Resource
    private IChainCommandPlatformService chainCommandPlatformService;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editChainCommand(ChainCommanderEditForm para) {
        Long scenarioId = para.getScenarioId();
        String localPath = para.getLocalPath();

        List<ChainCommanderEditForm.CommanderChain> relationList = para.getRelationList();
        for (ChainCommanderEditForm.CommanderChain commanderChain : relationList) {
            Long chainId = getByChainNameAndScenarioId(commanderChain.getChainName(), scenarioId);
            Long platformId = scenarioPlatformService.getByPlatformNameAndScenarioId(commanderChain.getPlatform(),scenarioId);
            // 为空时添加为分配
            if (StrUtils.isBlank(commanderChain.getOperator())) {
                chainCommandPlatformService.saveChainPlatform(platformId,chainId,scenarioId);
                ScriptBlockUtils.writeChainCommandScript(commanderChain.getChainName(),commanderChain.getPlatform(),localPath,"add");
            } else if ("delete_node".equals(commanderChain.getOperator())) {
                chainCommandPlatformService.deleteChainPlatform(platformId,chainId,scenarioId);
                ScriptBlockUtils.writeChainCommandScript(commanderChain.getChainName(),commanderChain.getPlatform(),localPath,"delete");
            } else if ("add_chain".equals(commanderChain.getOperator())) {
                ChainCommand chainCommand = new ChainCommand();
                chainCommand.setScenarioId(scenarioId);
                chainCommand.setChainName(commanderChain.getChainName());
                chainCommand.setCommander(commanderChain.getPlatform());
                save(chainCommand);
                ScriptBlockUtils.writeChainCommandScript(commanderChain.getChainName(),commanderChain.getPlatform(),localPath,"add");
            }
        }
    }

    @Override
    public List<ChainCommandListVO> selectChainCommandByScenarioId(Long scenarioId) {

        initDefault(scenarioId);

        List<ChainCommand> chainCommandList = selectListByScenarioId(scenarioId);
        List<String> scenarioPlatformNames = scenarioPlatformService.selectScenarioPlatformNameByScenarioId(scenarioId);

        Map<Long,List<ChainCommandPlatform>> chainPlatformMap = chainCommandPlatformService.selectChainCommandPlatformMapByScenarioId(scenarioId);


        List<ChainCommandListVO> result = new ArrayList<>();
        ChainCommandListVO chainCommandListVO;
        for (ChainCommand chainCommand : chainCommandList) {
            chainCommandListVO = new ChainCommandListVO();
            result.add(chainCommandListVO);
            // 已分配平台名称
            List<String> allocatedPlatformName = getAllocatedPlatform(chainCommand, chainPlatformMap, scenarioId);
            // 未分配平台名称
            Collection<String> subtractPlatformName = CollUtils.subtract(scenarioPlatformNames, allocatedPlatformName);

            chainCommandListVO.setChainName(chainCommand.getChainName());
            chainCommandListVO.setSubChains(processChains(allocatedPlatformName,subtractPlatformName));
        }
        return result;
//        LibResultUtil.LibResult libResult = new LibResultUtil.LibResult();
//        libResult.setData(JSONObject.toJSONString(result));
//        return LibResultUtil.handleList(JSONObject.toJSONString(libResult),JsonNode.class);
    }

    @Override
    public List<ChainCommand> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ChainCommand> queryWrapper = Wrappers.lambdaQuery(ChainCommand.class)
                .eq(ChainCommand::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

    private void initDefault(Long scenarioId) {
        LambdaQueryWrapper<ChainCommand> queryWrapper = Wrappers.lambdaQuery(ChainCommand.class)
                .eq(ChainCommand::getScenarioId, scenarioId)
                .eq(ChainCommand::getChainName,"default");
        if (count(queryWrapper) > 0) {
            return;
        }
        ChainCommand chainCommand = new ChainCommand();
        chainCommand.setChainName("default");
        chainCommand.setScenarioId(scenarioId);
        save(chainCommand);
    }

    private List<ChainCommandListVO.Chain> processChains(List<String> allocatedPlatformName, Collection<String> subtractPlatformName) {
        List<ChainCommandListVO.Chain> result = new ArrayList<>(doProcessChains(allocatedPlatformName, true));
        result.addAll(doProcessChains(subtractPlatformName,false));
        return result;
    }

    private List<ChainCommandListVO.Chain> doProcessChains(Collection<String> platformNameList,boolean isAllocated) {
        List<ChainCommandListVO.Chain> result = new ArrayList<>();
        if (CollUtils.isNotEmpty(platformNameList)) {
            ChainCommandListVO.Chain chain;
            ChainCommandListVO.Platform platform;
            for (String platformName : platformNameList) {
                chain = new ChainCommandListVO.Chain();
                result.add(chain);
                // TODO 设置为平台名称，暂时不清楚这块是否是指挥官
                if (isAllocated) {
                    chain.setRootName(platformName);
                } else {
                    chain.setRootName("unallocated platform");
                }
                platform = new ChainCommandListVO.Platform();
                chain.setPlatList(Collections.singletonList(platform));
                platform.setPlatName(platformName);
                platform.setSide("");
                platform.setPlatCommander("");
            }
        }
        return result;
    }

    private List<String> getAllocatedPlatform(ChainCommand chainCommand,Map<Long, List<ChainCommandPlatform>> chainPlatformMap,Long scenarioId) {
        if (chainPlatformMap.containsKey(chainCommand.getId())) {
            // 已分配平台数据
            List<ChainCommandPlatform> chainCommandPlatformList = chainPlatformMap.get(chainCommand.getId());
            List<Long> platformIdList = CollUtils.mapToList(chainCommandPlatformList, ChainCommandPlatform::getPlatformId);
            return scenarioPlatformService.selectScenarioPlatformNameByPlatformIdAndScenarioId(platformIdList,scenarioId);
        }
        return Collections.emptyList();
    }

    private Long getByChainNameAndScenarioId(String chainName,Long scenarioId) {
        LambdaQueryWrapper<ChainCommand> queryWrapper = Wrappers.lambdaQuery(ChainCommand.class)
                .eq(ChainCommand::getScenarioId, scenarioId)
                .eq(ChainCommand::getChainName, chainName);
        ChainCommand chainCommand = getOne(queryWrapper);
        if (ObjectUtil.isNull(chainName)) {
            throw new ServiceException("指挥链数据为空");
        }
        return chainCommand.getId();
    }
}
