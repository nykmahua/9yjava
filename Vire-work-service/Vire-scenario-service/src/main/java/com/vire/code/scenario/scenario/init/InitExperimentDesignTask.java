/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.scenario.init;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.AddAllExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.AddExperimentDesignParaToLc;
import com.vire.code.scenario.scenario.entity.form.GenerateExperimentFactorDataPara;
import com.vire.code.scenario.scenario.entity.form.ScenarioSearchInGroupForm;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ScenarioListInfoVo;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentDesignMethod;
import com.vire.code.scenario.scenario.init.experiment.Design;
import com.vire.code.scenario.scenario.init.experiment.Factor;
import com.vire.code.scenario.scenario.service.IExperimentDesignService;
import com.vire.code.scenario.scenario.service.IExperimentFactorService;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Order()
@Component
@Slf4j
public class InitExperimentDesignTask {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private IGroupService groupServiceOne;

    @Autowired
    private IExperimentDesignService experimentDesignService;

    @Autowired
    private IExperimentFactorService factorService;

    @Autowired
    private ExperimentDesignProvider designProvider;

    @Autowired
    private ObjectMapper mapper;

    @EventListener(ApplicationReadyEvent.class)
    public void execute() {
        log.info("导入实验设计案例数据...");

        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");

        history.setDescription("导入实验设计案例数据");
        history.setInstalledBy("system");
        history.setScript("实验设计案例数据");

        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            try {
                importData();
            } catch (Exception e) {
                log.error("实验设计案例数据导入失败", e);
            }
            log.info("实验设计案例数据导入成功!");
        });
    }

    public void importData() throws IOException {
        ClassPathResource resource = new ClassPathResource("migrationData/design.json");
        List<Design> designList;
        try (InputStream input = resource.getInputStream()) {
            designList = mapper.readValue(input, new TypeReference<List<Design>>() {
            });
        }
        if (designList == null || designList.isEmpty()) {
            return;
        }

        for (Design design : designList) {
            createDesign(design);
        }
    }

    public void createDesign(Design design) throws JsonProcessingException {
        String name = design.getName();
        String method = design.getMethod();
        String description = design.getDescription();

        ScenarioListInfoVo scenarioInfo = getScenarioInfo(design.getGroup(), design.getScenario());
        if (scenarioInfo == null) {
            return;
        }

        String scenarioInfoJson = mapper.writeValueAsString(scenarioInfo);
        ObjectNode scenarioInfoJsonNode = mapper.readValue(scenarioInfoJson, ObjectNode.class);
        scenarioInfoJsonNode.put("startUpFile", design.getStartup());

        AddExperimentDesignParaToLc para = new AddExperimentDesignParaToLc();
        para.setName(name);
        para.setDescription(description);
        para.setDesignMethod(ExperimentDesignMethod.valueOf(method));
        para.setScenarioId(scenarioInfo.getId());
        para.setStartupFile(design.getStartup());
        para.setDesignScenario(scenarioInfoJsonNode.toString());
        ExperimentDesign createdDesign = experimentDesignService.addDesignToLc(para);

        String scenarioEditId = null;
        try {
            scenarioEditId = scenarioService.open(scenarioInfo.getId(), design.getStartup(), "");

            List<Factor> factors = design.getFactors();
            if (factors == null || factors.isEmpty()) {
                return;
            }

            createFactors(scenarioEditId, createdDesign, factors);
        } finally {
            if (scenarioEditId != null) {
                scenarioService.close(scenarioEditId);
            }
        }
    }

    private void createFactors(String scenarioEditId, ExperimentDesign createdDesign, List<Factor> factors) {
        AddAllExperimentFactorPara para = new AddAllExperimentFactorPara();
        para.setScenarioEditId(scenarioEditId);
        para.setDesignId(createdDesign.getId());

        List<AddAllExperimentFactorPara.Item> items = new ArrayList<>();
        for (Factor factor : factors) {
            AddAllExperimentFactorPara.Item item = new AddAllExperimentFactorPara.Item();
            item.setName(factor.getName());
            item.setPathName(factor.getPathName());
            item.setNameZh(factor.getNameZh());
            item.setType(factor.getType());
            items.add(item);
        }
        para.setFactors(items);
        factorService.addAllFactorInDesign(para);

        List<ExperimentFactorFullVo> createdFactors = factorService.getDesignFactors(createdDesign.getId());
        for (ExperimentFactorFullVo createdFactor : createdFactors) {
            factors.stream()
                    .filter(f -> f.getName().equals(createdFactor.getName()))
                    .findFirst().ifPresent(f -> createFactorDesign(f.getDesign(), createdFactor.getId()));
        }
    }

    private void createFactorDesign(Map<String, Object> design, Long factorId) {
        List<GenerateExperimentFactorDataPara> paras = new ArrayList<>();

        GenerateExperimentFactorDataPara para = new GenerateExperimentFactorDataPara();
        para.setFactorId(factorId);
        para.setMethod((String) design.get("method"));
        para.setMethodPara(design);

        paras.add(para);

        factorService.setFactorsDesign(paras);
    }

    public ScenarioListInfoVo getScenarioInfo(String groupName, String scenarioName) {
        Group group = groupServiceOne.
                getOne(Wrappers.<Group>lambdaQuery()
                        .eq(Group::getName, groupName)
                        .eq(Group::getIsDelete, CommonConstants.FALSE)
                        .last("limit 1")
                );
        if (group == null) {
            throw new ServiceException("分组[" + groupName + "]不存在");
        }

        ScenarioSearchInGroupForm searchForm = new ScenarioSearchInGroupForm();
        searchForm.setCase(true);
        searchForm.setGroupId(group.getId());
        searchForm.setKeyword(scenarioName);
        Page<ScenarioListInfoVo> scenarios = scenarioService.listInGroup(searchForm);
        List<ScenarioListInfoVo> records = scenarios.getRecords();
        if (records == null || records.isEmpty()) {
            return null;
        }

        return records.get(0);
    }

}
