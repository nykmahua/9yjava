package com.vire.code.scenario.scenario.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.form.ModifyCommanderChainPara;
import com.vire.code.scenario.scenario.service.IChainCommandService;
import com.vire.code.scenario.scenario.service.ICommanderChainService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/1 17:39
 */
@Service
public class CommanderChainServiceImpl implements ICommanderChainService {
    @Autowired
    private ScenarioServiceImpl scenarioService;

    @Resource
    private IChainCommandService chainCommandService;

    @Override
    public List<JsonNode> getCommanderChainByScenarioId(String scenarioEditId) {
        return chainCommandService.selectChainCommandByScenarioId(scenarioEditId);
//        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
//        String s = ScenarioNativeUtil.getInstance().GetCommandChain(nativeId);
//        return LibResultUtil.handleList(s, JsonNode.class);
    }


    @Override
    public void modifyCommanderChain(ModifyCommanderChainPara para) {
        chainCommandService.editChainCommand(para);
//        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
//        String data = JacksonUtil.toJsonStr(para.getRelationList());
//        String s = ScenarioNativeUtil.getInstance().ModifyCommdChain(nativeId, data);
//        LibResultUtil.validate(s);
    }
}
