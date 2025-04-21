package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.entity.vo.PlatformDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformTypeVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 平台基础信息 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
@Service
@Slf4j
public class PlatformServiceImpl implements IPlatformService {

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    @Override
    public void savePlatform(PlatformAddForm data) {
        //如果没有名称，自动生成一个
        if (StringUtils.isBlank(data.getName())) {
            List<PlatformVo> platformVos = platformList(data.getScenarioEditId(), null);
            Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
            String platType = data.getPlatType();
            String platName = getGenName(platformNames, platType);
            data.setName(platName);
        }
        String jsonString = JSON.toJSONString(data);
        String s = ScenarioNativeUtil.getInstance().AddPlatform(ScenarioCacheUtil.getNativeId(data.getScenarioEditId()), jsonString);

        LibResultUtil.validate(s);
    }

    @Override
    public void addMultiPlatform(PlatformMultiAddForm form) {
        if (form.getPlatformList() == null || form.getPlatformList().isEmpty()) {
            return;
        }
        Set<String> platformNames = null;
        //如果没有名称，自动生成一个
        for (PlatformMultiAddForm.PlatformInfo data : form.getPlatformList()) {
            if (StringUtils.isBlank(data.getName())) {
                if (platformNames == null) {
                    List<PlatformVo> platformVos = platformList(form.getScenarioEditId(), null);
                    platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
                }
                String platType = data.getPlatType();
                String platName = getGenName(platformNames, platType);
                data.setName(platName);
                platformNames.add(platName);
            }
        }
        String jsonString = JSON.toJSONString(form.getPlatformList());
        int nativeId = ScenarioCacheUtil.getNativeId(form.getScenarioEditId());
        String s = ScenarioNativeUtil.getInstance().AddMultiPlatform(nativeId, jsonString);
        LibResultUtil.validate(s);
    }


    @Override
    public String getGenName(Set<String> platformNames, String prefix) {
        //尝试10万次
        String lowerCasePlatType = prefix.toLowerCase();
        for (int i = 1; i <= 10_0000; i++) {
            String name = lowerCasePlatType + "_" + i;
            boolean contains = platformNames.contains(name);
            if (!contains) {
                return name;
            }
        }
        throw new ServiceException("生成平台名称失败");
    }


    @Override
    public void deleteByPlatformName(PlatformDeletePara para) {
        String res = ScenarioNativeUtil.getInstance().DeletePlatform(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatformName());
        LibResultUtil.validate(res);
    }


    @Override
    public List<PlatformVo> platformList(String scenarioEditId, PlatformListPara para) {
        String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformVo> platformVoList = LibResultUtil.handleList(platformsJson, PlatformVo.class);
        if (para != null) {
            platformVoList = platformVoList.stream()
                    .filter(e -> StringUtils.isEmpty(para.getSide()) || Objects.equals(e.getSide(), para.getSide()))
                    .filter(e -> StringUtils.isEmpty(para.getSearchKey()) || StringUtils.contains(e.getName(), para.getSearchKey()))
                    .collect(Collectors.toList());
        }

        //补充海陆空信息
        String res = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> rootTypeList = LibResultUtil.handleList(res, PlatformTypeVo.class);
        ArrayList<PlatformTypeVo> allTypeList = new ArrayList<>();
        TreeUtil.treeToList(rootTypeList, allTypeList, PlatformTypeVo::getChildren);
        Map<String, PlatformTypeVo> typeVoMap = CommonUtil.toMap(allTypeList, PlatformTypeVo::getName);

        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        List<ScenarioLibraryLink> linkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<ParaModule> allList = new ArrayList<>();
        for (ScenarioLibraryLink link : linkList) {
            List<ParaModule> list = paraModuleService.lambdaQuery()
                    .eq(ParaModule::getLibraryId, link.getLibraryId())
                    .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                    .list();
            allList.addAll(list);
        }
        Map<String, ParaModule> moduleMap = CommonUtil.toMap(allList, ParaModule::getModule);
        for (PlatformVo vo : platformVoList) {
            PlatformTypeVo typeVo = typeVoMap.get(vo.getPlatType());
            if (typeVo != null) {
                vo.setSpatialDomain(typeVo.getSpatialDomain());
            }
            ParaModule module = moduleMap.get(vo.getName());
            if (module != null) {
                vo.setSide(module.getSide());
                vo.setState(module.getState());
                vo.setSymbol(module.getSymbol());
                try {
                    vo.setThreeResourceId(Long.parseLong(module.getResources3d()));
                } catch (Exception ignored) {
                }
                try {
                    vo.setImageResourceId(Long.parseLong(module.getImage()));
                } catch (Exception ignored) {
                }
            }
        }
        return platformVoList;
    }

    @Override
    public PlatformVo getSinglePlatform(String scenarioEditId, String platformName) {
        String res = ScenarioNativeUtil.getInstance().GetSinglePlatform(ScenarioCacheUtil.getNativeId(scenarioEditId), platformName);
        return LibResultUtil.handleObject(res, PlatformVo.class);
    }

    @Override
    public void editPlatformParams(EditPlatformParamPara editPara) {
        log.info("编辑平台参数: {}", editPara);
        for (EditPlatformParamPara.Param param : editPara.getParams()) {
            String res = ScenarioNativeUtil.getInstance().EditPlatform(ScenarioCacheUtil.getNativeId(editPara.getScenarioEditId()), editPara.getPlatName(),
                    param.getParamName(), param.getValue());
            LibResultUtil.validate(res);
        }
    }


    @Override
    public PlatformDetailVo getPlatformAndParameters(PlatformDetailPara para) {
        String detailJson = ScenarioNativeUtil.getInstance().GetPlatformWithComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatformName());
        return LibResultUtil.handleObject(detailJson, PlatformDetailVo.class);
    }

    @Override
    public void editPlatformComponentScriptVar(EditPlatformComponentPara para) {
        for (EditPlatformComponentPara.Param param : para.getParams()) {
            String res = ScenarioNativeUtil.getInstance().EditComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatName(),
                    param.getComponentName(), param.getParamName(), param.getValue());
            LibResultUtil.validate(res);
        }
    }

    @Override
    public JsonNode getPlatComponentManagerInfo(GetPlatComponentManagerInfoPara para) {
        String res = ScenarioNativeUtil.getInstance().GetPlatComponentManagerInfo(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatName());
        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Override
    public JsonNode getPlatTypeComponentManagerInfo(GetPlatTypeComponentManagerInfoPara para) {
        String res = ScenarioNativeUtil.getInstance().GetPlatTypeComponentManagerInfo(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatTypeName());
        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Override
    public JsonNode getPlatSensorParam(GetPlatSensorParamReq para) {
        String jsonStr = JacksonUtil.toJsonStr(para.getNames());
        String res = ScenarioNativeUtil.getInstance().GetPlatSensorParam(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), jsonStr);
        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Override
    public JsonNode getAllPlatSensorParam(GetAllPlatSensorParamReq para) {
        String res = ScenarioNativeUtil.getInstance().GetAllPlatSensorParam(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()));
        return LibResultUtil.handleObject(res, JsonNode.class);
    }


    @Override
    public void editPlatformComponent(EditPlatformComponentPara para) {
        for (EditPlatformComponentPara.Param param : para.getParams()) {
            String res = ScenarioNativeUtil.getInstance().EditPlatComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatName(),
                    param.getComponentName(), param.getComponentType(), param.getParamName(), param.getValue());
            LibResultUtil.validate(res);
        }
    }

    /**
     * 为平台或平台类型添加组件
     */
    @Override
    public void addPlatOrTypeComponent(AddPlatOrTypeComponentPara para) {
        String res = ScenarioNativeUtil.getInstance().AddPlatOrTypeComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), JacksonUtil.toJsonStr(para));
        LibResultUtil.validate(res);
    }

    /**
     * 为平台或平台类型删除组件
     */
    @Override
    public void deletePlatOrTypeComponent(DeletePlatOrTypeComponentPara para) {
        String res = ScenarioNativeUtil.getInstance().DeletePlatOrTypeComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), JacksonUtil.toJsonStr(para));
        LibResultUtil.validate(res);
    }

    /**
     * 为平台或平台类型删除组件
     */
    @Override
    public void editPlatOrTypeComponent(EditPlatOrTypeComponentPara para) {
        String res = ScenarioNativeUtil.getInstance().EditPlatOrTypeComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), JacksonUtil.toJsonStr(para));
        LibResultUtil.validate(res);
    }

    public static void main(String[] args) {
        int ia = 10_0000_00;
        System.out.println(ia);
    }

}
