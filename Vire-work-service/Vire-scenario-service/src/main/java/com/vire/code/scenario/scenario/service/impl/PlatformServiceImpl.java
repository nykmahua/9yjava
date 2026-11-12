package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.LineHandler;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.enums.ParaModuleIsCurUseVersionEnum;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.IPlatTypeService;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import com.vire.code.scenario.module.utils.script.PlatformType;
import com.vire.code.scenario.module.utils.script.ScriptGenerator;
import com.vire.code.scenario.module.utils.script.WsfScript;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.entity.vo.PlatformDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformTypeVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.EquivalentPlatformHelper;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.vire.code.scenario.module.service.impl.ParaModuleServiceImpl.MODEL_PARSE_PREFIX;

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

    @Autowired
    private IPlatTypeService platTypeService;

    @Autowired
    private IScriptGenerateService scriptGenerateService;
    @Autowired
    private IModelLibraryService modelLibraryService;

    @Override
    public PlatformVo savePlatform(PlatformAddForm data) {
        //如果没有名称，自动生成一个
        String platType = data.getPlatType();
        if (StringUtils.isBlank(data.getName())) {
            List<PlatformVo> platformVos = platformList(data.getScenarioEditId(), null);
            Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
            String platName = getGenName(platformNames, platType);
            data.setName(platName);
        }


        try {
            generatePlatformType(platType, data.getScenarioEditId());
        } catch (IOException e) {
            log.error("生成平台类型失败", e);
            throw new ServiceException("生成平台类型失败");
        }

        String jsonString = JSON.toJSONString(data);
        String res = ScenarioNativeUtil.getInstance().AddPlatform(ScenarioCacheUtil.getNativeId(data.getScenarioEditId()), jsonString);

        return LibResultUtil.handleObject(res, PlatformVo.class);
    }

    @Override
    public PlatformVo savePlatformFromLibrary(PlatformAddForm data) {
        String scenarioEditId = data.getScenarioEditId();
        Long modelId = data.getModelId();

        //如果没有名称，自动生成一个
        String platType = data.getPlatType();
        if (StringUtils.isBlank(data.getName())) {
            List<PlatformVo> platformVos = platformList(scenarioEditId, null);
            Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
            String platName = getGenName(platformNames, platType);
            data.setName(platName);
        }

        if (!platformTypeExists(scenarioEditId, platType)) {
            ParaModule module = paraModuleService.getById(modelId);
            if (module == null) {
                throw new ServiceException("模型不存在");
            }
            Long libraryId = module.getLibraryId();

            String sourceFile = paraModuleService.getEntryFile(modelId);
            if (StringUtils.isBlank(sourceFile)) {
                throw new ServiceException("平台脚本路径不可为空");
            }

            Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);

            copyModelToScenario(scenarioId, scenarioEditId, libraryId, sourceFile);
            includePlatformType(scenarioEditId, sourceFile);
        }

        String jsonString = JSON.toJSONString(data);
        String res = ScenarioNativeUtil.getInstance().AddPlatform(ScenarioCacheUtil.getNativeId(scenarioEditId), jsonString);

        return LibResultUtil.handleObject(res, PlatformVo.class);
    }


    private boolean platformTypeExists(String scenarioEditId, String platformTypeName) {
        String res = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> platformTypes = LibResultUtil.handleList(res, PlatformTypeVo.class);
        return platformTypeExistsInternal(platformTypes, platformTypeName);
    }

    private boolean platformTypeExistsInternal(List<PlatformTypeVo> platformTypes, String platformTypeName) {
        for (PlatformTypeVo platformType : platformTypes) {
            if (org.apache.commons.lang3.StringUtils.equals(platformType.getName(), platformTypeName)) {
                return true;
            }
            return platformTypeExistsInternal(platformType.getChildren(), platformTypeName);
        }
        return false;
    }

    private void copyModelToScenario(Long scenarioId, String scenarioEditId, Long libraryId, String sourcePath) {
        String moduleLibraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        // 获取依赖文件
        List<String> deps = null;
        String cacheDirStr = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX);
        try {
            File setupFile = Paths.get(cacheDirStr, "setup.txt").toAbsolutePath().toFile();
            FileUtils.writeStringToFile(setupFile, "include_once " + sourcePath, StandardCharsets.UTF_8);

            deps = getDependencyFileList(setupFile.toString(), moduleLibraryLocalPath, cacheDirStr);
        } catch (IOException e) {
            log.error("文件写入错误", e);
            throw new ServiceException("文件写入错误");
        } finally {
            FileUtils.deleteQuietly(new File(cacheDirStr));
        }

        if (CollectionUtils.isEmpty(deps)) {
            return;
        }

        // 获取想定link
        List<ScenarioLibraryLink> links = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        ScenarioLibraryLink scenarioLibraryLink = null;
        if (CollectionUtils.isNotEmpty(links)) {
            scenarioLibraryLink = links.stream()
                    .filter(link -> link.getLibraryId().equals(libraryId))
                    .findFirst()
                    .orElse(null);
        }
        if (scenarioLibraryLink == null) {
            throw new ServiceException("未关联该模型库");
        }

        // 拷贝依赖文件
        String scenarioLocalCache = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        for (String dep : deps) {
            Path sourceFile = Paths.get(moduleLibraryLocalPath, dep);
            Path targetFile = Paths.get(scenarioLocalCache, scenarioLibraryLink.getLibraryPath(), dep);
            try {
                FileUtils.copyFile(sourceFile.toFile(), targetFile.toFile());
            } catch (IOException e) {
                log.error("文件拷贝失败", e);
                throw new ServiceException("文件拷贝失败");
            }
        }
    }

    private static List<String> getDependencyFileList(String setupFile, String modelCommonCacheRandomPath, String importModelsCache) {
        List<String> paths = new ArrayList<>();
        String outputFile = Paths.get(importModelsCache, "output.txt").toAbsolutePath().toString();
        try {
            ModelImportUtil.parseDependencies(modelCommonCacheRandomPath, setupFile, outputFile);
            FileUtil.readLines(new File(outputFile), StandardCharsets.UTF_8, (LineHandler) line -> {
                String tmp = modelCommonCacheRandomPath.replace("\\", "/");
                if (line.startsWith(tmp)) {
                    paths.add(line.substring(tmp.length() + 1));
                }
            });
            return paths;
        } finally {
            try {
                FileUtil.del(outputFile);
            } catch (Exception ignore) {
            }
        }
    }

    public void includePlatformType(String scenarioEditId, String sourcePath) {
        File projectDir = new File(ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId));

        File libraryIncludeFile = new File(projectDir, Constants.SCENARIO_LINK_LIB_DIR_NAME);
        if (!libraryIncludeFile.exists()) {
            return;
        }

        String newInclude = "include_once " + sourcePath;
        try (Stream<String> stream = Files.lines(
                libraryIncludeFile.toPath(),
                StandardCharsets.UTF_8
        )) {
            boolean exists = stream.anyMatch(line -> line.contains(newInclude));
            if (!exists) {
                Files.write(libraryIncludeFile.toPath(),
                        Collections.singleton(newInclude),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.APPEND
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void generatePlatformType(String platType, String scenarioEditId) throws IOException {
        Map<String, PlatformTypeVo> typeVoMap = getTypeVOMap(scenarioEditId);
        if (typeVoMap.containsKey(platType)) {
            return;
        }

        Long platTypeId = platTypeService.getIdByName(platType);
        if (platTypeId == null) {
            return;
        }

        PlatformType platformType = scriptGenerateService.getPlatType(platTypeId);
        ScriptGenerator g = new ScriptGenerator();
        g.platformType(platformType);
        List<WsfScript> scripts = g.getScripts();

        String scenarioDir = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);

        // 创建用户自定义模型库
        String userDefinedLibrary = "UserDefinedLibrary";
        Path libraryPath = Paths.get(scenarioDir, userDefinedLibrary);
        if (!Files.exists(libraryPath)) {
            libraryPath.toFile().mkdirs();
        }

        // 写入脚本
        for (WsfScript script : scripts) {
            if (script.isSetup()) {
                continue;
            }
            Path scriptPath = libraryPath.resolve(script.getName());
            FileUtils.writeStringToFile(scriptPath.toFile(), script.getContent(), StandardCharsets.UTF_8);
        }

        // 写入到用户自定义模型库 setup.txt 文件中
        Path librarySetupPath = Paths.get(scenarioDir, userDefinedLibrary, "setup.txt");
        if (!Files.exists(librarySetupPath)) {
            FileUtils.touch(librarySetupPath.toFile());
        }
        List<String> librarySetupIncludes = Files.readAllLines(librarySetupPath);
        String include = "include_once platforms/" + platType + ".txt";
        if (!librarySetupIncludes.contains(include)) {
            librarySetupIncludes.add(include);
        }
        FileUtils.writeLines(librarySetupPath.toFile(), librarySetupIncludes);

        // 写入到 include_extra_lib_generated.txt
        Path librariesSetupPath = Paths.get(scenarioDir, "include_extra_lib_generated.txt");
        if (!Files.exists(librariesSetupPath)) {
            FileUtils.touch(librariesSetupPath.toFile());
        }
        List<String> librariesSetupIncludes = Files.readAllLines(librariesSetupPath);
        if (!librariesSetupIncludes.contains("file_path " + userDefinedLibrary)) {
            librariesSetupIncludes.add("file_path " + userDefinedLibrary);
        }

        if (!librariesSetupIncludes.contains("include_once " + userDefinedLibrary + "/setup.txt")) {
            librariesSetupIncludes.add("include_once " + userDefinedLibrary + "/setup.txt");
        }
        FileUtils.writeLines(librariesSetupPath.toFile(), librariesSetupIncludes);

        // 写入到启动文件
        String startupFile = ScenarioCacheUtil.getStartUpCache(scenarioEditId);
        Path startupPath = Paths.get(scenarioDir, startupFile);
        List<String> startupLines = Files.readAllLines(startupPath);
        String line = "include_once include_extra_lib_generated.txt";
        if (!startupLines.contains(line)) {
            startupLines.add(line);
        }
        FileUtils.writeLines(startupPath.toFile(), startupLines);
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
        prepareMultiPlatformTypes(form);
        String jsonString = JSON.toJSONString(form.getPlatformList());
        int nativeId = ScenarioCacheUtil.getNativeId(form.getScenarioEditId());
        String s = ScenarioNativeUtil.getInstance().AddMultiPlatform(nativeId, jsonString);
        LibResultUtil.validate(s);
    }

    private void prepareMultiPlatformTypes(PlatformMultiAddForm form) {
        String scenarioEditId = form.getScenarioEditId();
        Set<String> loadedPlatformTypes = getTypeVOMap(scenarioEditId).keySet();
        Set<String> platformTypes = form.getPlatformList().stream()
                .map(PlatformMultiAddForm.PlatformInfo::getPlatType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        platformTypes.removeAll(loadedPlatformTypes);
        if (platformTypes.isEmpty()) {
            return;
        }

        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        List<ScenarioLibraryLink> libraryLinks = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        if (CollectionUtils.isEmpty(libraryLinks)) {
            throw new ServiceException("想定未关联模型库");
        }

        List<Long> libraryIds = libraryLinks.stream()
                .map(ScenarioLibraryLink::getLibraryId)
                .collect(Collectors.toList());
        List<ParaModule> platformModules = paraModuleService.lambdaQuery()
                .in(ParaModule::getLibraryId, libraryIds)
                .in(ParaModule::getModule, platformTypes)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getIsCurUseVersion, ParaModuleIsCurUseVersionEnum.YES.getCode())
                .list();

        for (String platformType : platformTypes) {
            ParaModule platformModule = findPlatformModule(platformModules, libraryLinks, platformType);
            if (platformModule == null) {
                throw new ServiceException("平台类型对应的模型不存在：" + platformType);
            }

            String sourceFile = paraModuleService.getEntryFile(platformModule.getId());
            if (StringUtils.isBlank(sourceFile)) {
                throw new ServiceException("平台脚本路径不能为空：" + platformType);
            }

            copyModelToScenario(scenarioId, scenarioEditId, platformModule.getLibraryId(), sourceFile);
            includePlatformType(scenarioEditId, sourceFile);
        }
    }

    private ParaModule findPlatformModule(List<ParaModule> platformModules,
                                          List<ScenarioLibraryLink> libraryLinks,
                                          String platformType) {
        for (ScenarioLibraryLink libraryLink : libraryLinks) {
            for (ParaModule platformModule : platformModules) {
                if (Objects.equals(platformModule.getLibraryId(), libraryLink.getLibraryId())
                        && Objects.equals(platformModule.getModule(), platformType)) {
                    return platformModule;
                }
            }
        }
        return null;
    }


    @Override
    public String getGenName(Set<String> platformNames, String prefix) {
        if ("WSF_PLATFORM".equals(prefix)) {
            prefix = "PLATFORM";
        }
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
    public String getGenNameNumber(Set<String> platformNames, String prefix, Integer number) {
        if (number == null) {
            number = 0;
        }
        String lowerCasePlatType = prefix.toLowerCase();
        for (int i = number; i <= 10_0000; i++) {
            String name = lowerCasePlatType + "_" + i;
            if (!platformNames.contains(name)) {
                return name;
            }
        }
        throw new ServiceException("生成平台名称自定义编号失败");
    }

    @Override
    public void copyPlatform(PlatformCopyRequest request) {
        String platformName = request.getPlatformName();
        String platformType = request.getPlatformType();

        int nativeId = ScenarioCacheUtil.getNativeId(request.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().
                CopyPlatform(nativeId, platformName, platformType);
        LibResultUtil.validate(res);
    }

    @Override
    public void deleteByPlatformName(PlatformDeletePara para) {
        String res = ScenarioNativeUtil.getInstance().DeletePlatform(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatformName());
        LibResultUtil.validate(res);
    }

    @Override
    public void deletePlatformBatch(PlatformDeleteBatchPara para) {
        String res = ScenarioNativeUtil.getInstance().DeleteMultiPlatform(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), JSON.toJSONString(para.getPlatformNames()));
        LibResultUtil.validate(res);
    }

    @Override
    public List<PlatformVo> purePlatformList(String scenarioEditId) {
        String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleList(platformsJson, PlatformVo.class);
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
        Map<String, PlatformTypeVo> typeVoMap = getTypeVOMap(scenarioEditId);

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
            ParaModule module = moduleMap.get(vo.getPlatType());
            if (module != null) {
                if (StringUtils.isBlank(vo.getSide())) {
                    vo.setSide(module.getSide());
                }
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
    public Map<String, PlatformTypeVo> getTypeVOMap(String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> rootTypeList = LibResultUtil.handleList(res, PlatformTypeVo.class);
        ArrayList<PlatformTypeVo> allTypeList = new ArrayList<>();
        TreeUtil.treeToList(rootTypeList, allTypeList, PlatformTypeVo::getChildren);
        return CommonUtil.toMap(allTypeList, PlatformTypeVo::getName);
    }

    @Override
    public PlatformVo getSinglePlatform(String scenarioEditId, String platformName) {
        String res = ScenarioNativeUtil.getInstance().GetSinglePlatform(ScenarioCacheUtil.getNativeId(scenarioEditId), platformName);
        return LibResultUtil.handleObject(res, PlatformVo.class);
    }

    @Override
    public void editPlatformParams(EditPlatformParamPara editPara) {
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
    public JsonNode getPlatSensorDetectParam(GetPlatSensorDetectParamReq para) {
        String platformName = para.getPlatformName();
        String res = ScenarioNativeUtil.getInstance().GetPlatSensorDetectScopeParam(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), platformName);
        return LibResultUtil.handleObject(res, JsonNode.class);
    }


    @Override
    public void editPlatformComponent(EditPlatformComponentPara para) {
        String paramJson = JsonObjectUtil.toJsonString(para.getParams());
        String res = ScenarioNativeUtil.
                getInstance().
                EditPlatComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatName(), paramJson);
        LibResultUtil.validate(res);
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
        if (shouldUseCommunicationTemplate(para.getComponent())) {
            editCommunicationComponent(para);
            return;
        }

        String res = ScenarioNativeUtil.getInstance().EditPlatOrTypeComponent417(
                ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), JacksonUtil.toJsonStr(para));
        LibResultUtil.validate(res);
    }

    private boolean shouldUseCommunicationTemplate(EditPlatOrTypeComponentPara.Component component) {
        if (component == null
                || !("comm".equalsIgnoreCase(component.getComponentType())
                || "通信".equals(component.getComponentType()))
                || CollectionUtils.isEmpty(component.getParamList())) {
            return false;
        }

        // 模板只处理链路参数或关闭通信，角度等普通属性必须保留原来的增量更新方式。
        boolean onlyLinkParameters = component.getParamList().stream().allMatch(param -> param != null
                && ("on".equalsIgnoreCase(param.getName())
                || "power".equalsIgnoreCase(param.getName())
                || "frequency".equalsIgnoreCase(param.getName())
                || "bandwidth".equalsIgnoreCase(param.getName())));
        return onlyLinkParameters && (!isCommunicationEnabled(component)
                || component.getParamList().stream().anyMatch(param -> !"on".equalsIgnoreCase(param.getName())));
    }

    private void editCommunicationComponent(EditPlatOrTypeComponentPara para) {
        String blockKeyword;
        String blockName;
        if (!StringUtils.isBlank(para.getPlatName())) {
            blockKeyword = "platform";
            blockName = para.getPlatName();
        } else if (!StringUtils.isBlank(para.getPlatTypeName())) {
            blockKeyword = "platform_type";
            blockName = para.getPlatTypeName();
        } else {
            throw new ServiceException("平台名称和平台类型名称不能同时为空");
        }

        Path scenarioPath = Paths.get(ScenarioCacheUtil.getScenarioLocalCache(para.getScenarioEditId()));
        try (Stream<Path> pathStream = Files.walk(scenarioPath)) {
            List<Path> scriptPaths = pathStream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .sorted()
                    .collect(Collectors.toList());

            for (Path scriptPath : scriptPaths) {
                String fileContent = new String(Files.readAllBytes(scriptPath), StandardCharsets.UTF_8);
                String updatedContent = replaceCommunicationBlock(
                        fileContent, blockKeyword, blockName, para.getComponent());
                if (updatedContent == null) {
                    continue;
                }

                String relativePath = scenarioPath.relativize(scriptPath).toString()
                        .replace(File.separatorChar, '/');
                String res = ScenarioNativeUtil.getInstance().EditFile(
                        ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), relativePath, updatedContent);
                LibResultUtil.validate(res);
                return;
            }
        } catch (IOException e) {
            log.error("修改通信组件脚本失败", e);
            throw new ServiceException("修改通信组件脚本失败");
        }

        throw new ServiceException("未找到平台中的通信组件脚本");
    }

    private String replaceCommunicationBlock(
            String fileContent,
            String blockKeyword,
            String blockName,
            EditPlatOrTypeComponentPara.Component component) {
        Pattern platformPattern = Pattern.compile(
                "^[\\t ]*" + Pattern.quote(blockKeyword) + "[\\t ]+" + Pattern.quote(blockName)
                        + "(?:[\\t ]+[^\\r\\n]*)?\\R(.*?)^[\\t ]*end_"
                        + Pattern.quote(blockKeyword) + "[\\t ]*$",
                Pattern.MULTILINE | Pattern.DOTALL);
        Matcher platformMatcher = platformPattern.matcher(fileContent);

        Pattern communicationPattern = Pattern.compile(
                "^[\\t ]*edit[\\t ]+comm[\\t ]+" + Pattern.quote(component.getComponentName())
                        + "[\\t ]*$.*?^[\\t ]*end_comm[\\t ]*$",
                Pattern.MULTILINE | Pattern.DOTALL);
        while (platformMatcher.find()) {
            String lineSeparator = fileContent.contains("\r\n") ? "\r\n" : "\n";
            String platformContent = platformMatcher.group(1);
            Matcher communicationMatcher = communicationPattern.matcher(platformContent);
            if (communicationMatcher.find()) {
                String communicationBlock = buildCommunicationBlock(
                        component, lineSeparator, communicationMatcher.group());
                int startIndex = platformMatcher.start(1) + communicationMatcher.start();
                int endIndex = platformMatcher.start(1) + communicationMatcher.end();
                return fileContent.substring(0, startIndex)
                        + communicationBlock
                        + fileContent.substring(endIndex);
            }

            String communicationBlock = buildCommunicationBlock(component, lineSeparator, null);
            int insertIndex = platformMatcher.end(1);
            String prefix = platformContent.endsWith("\n") || platformContent.endsWith("\r")
                    ? "" : lineSeparator;
            return fileContent.substring(0, insertIndex)
                    + prefix
                    + communicationBlock
                    + lineSeparator
                    + fileContent.substring(insertIndex);
        }

        return null;
    }

    private String buildCommunicationBlock(
            EditPlatOrTypeComponentPara.Component component,
            String lineSeparator,
            String existingCommunicationBlock) {
        if (!isCommunicationEnabled(component)) {
            return buildDisabledCommunicationBlock(
                    component.getComponentName(), lineSeparator, existingCommunicationBlock);
        }

        String power = getCommunicationParamValue(component, "power", "w");
        String frequency = getCommunicationParamValue(component, "frequency", "GHz");
        String bandwidth = getCommunicationParamValue(component, "bandwidth", "GHz");

        return "   edit comm " + component.getComponentName() + lineSeparator
                + "      on" + lineSeparator
                + "      transmitter" + lineSeparator
                + "         power " + power + "   # Exp" + lineSeparator
                + "         frequency " + frequency + "   # Exp" + lineSeparator
                + "         bandwidth " + bandwidth + lineSeparator
                + "      end_transmitter" + lineSeparator
                + "      receiver" + lineSeparator
                + "         frequency " + frequency + "   # Exp" + lineSeparator
                + "         bandwidth " + bandwidth + lineSeparator
                + "      end_receiver" + lineSeparator
                + "   end_comm";
    }

    private boolean isCommunicationEnabled(EditPlatOrTypeComponentPara.Component component) {
        if (component.getParamList() == null) {
            return true;
        }

        return component.getParamList().stream()
                .filter(param -> "on".equalsIgnoreCase(param.getName()))
                .map(EditPlatOrTypeComponentPara.Param::getValue)
                .filter(Objects::nonNull)
                .map(String::trim)
                .noneMatch("off"::equalsIgnoreCase);
    }

    private String buildDisabledCommunicationBlock(
            String componentName, String lineSeparator, String existingCommunicationBlock) {
        if (existingCommunicationBlock == null) {
            return "   edit comm " + componentName + lineSeparator
                    + "      off" + lineSeparator
                    + "   end_comm";
        }

        Pattern enabledPattern = Pattern.compile("(?m)^([\\t ]*)(?:on|off)([\\t ]*)$");
        Matcher enabledMatcher = enabledPattern.matcher(existingCommunicationBlock);
        if (enabledMatcher.find()) {
            return existingCommunicationBlock.substring(0, enabledMatcher.start())
                    + enabledMatcher.group(1) + "off" + enabledMatcher.group(2)
                    + existingCommunicationBlock.substring(enabledMatcher.end());
        }

        int headerEndIndex = existingCommunicationBlock.indexOf(lineSeparator);
        if (headerEndIndex < 0) {
            return "   edit comm " + componentName + lineSeparator
                    + "      off" + lineSeparator
                    + "   end_comm";
        }

        int bodyStartIndex = headerEndIndex + lineSeparator.length();
        return existingCommunicationBlock.substring(0, bodyStartIndex)
                + "      off" + lineSeparator
                + existingCommunicationBlock.substring(bodyStartIndex);
    }

    private String getCommunicationParamValue(
            EditPlatOrTypeComponentPara.Component component, String paramName, String unit) {
        return component.getParamList().stream()
                .filter(param -> paramName.equalsIgnoreCase(param.getName()))
                .map(EditPlatOrTypeComponentPara.Param::getValue)
                .filter(Objects::nonNull)
                .map(value -> value.replaceFirst("(?i)\\s*#\\s*Exp\\s*$", "").trim())
                .map(value -> value.replaceFirst("(?i)\\s*(?:watts?|w|ghz)\\s*$", "").trim())
                .map(value -> value + " " + unit)
                .findFirst()
                .orElseThrow(() -> new ServiceException("通信参数缺少：" + paramName));
    }

    @Override
    public List<TreeUtil.Node<JsonNode>> getScenarioXmtrParametersTree(String scenarioEditId, boolean hasXmtr) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetScenarioXmtrParameters(nativeId, false);
        List<JsonNode> jsonNodes = LibResultUtil.handleList(res, JsonNode.class);
        Map<String, List<JsonNode>> platformGrouped = jsonNodes.stream().collect(Collectors.groupingBy(n -> n.get("platformName").textValue()));
        return platformGrouped.entrySet().stream().map(e -> {
            TreeUtil.Node<JsonNode> node = new TreeUtil.Node<>();
            ObjectNode map = JacksonUtil.MAPPER.createObjectNode();
            map.set("platformName", TextNode.valueOf(e.getKey()));
            node.setNodeValue(map);
            List<TreeUtil.Node<JsonNode>> platformChildren = e.getValue().stream().map(partJson -> {
                TreeUtil.Node<JsonNode> node2 = new TreeUtil.Node<>();
                ObjectNode mm = JacksonUtil.MAPPER.createObjectNode();
                mm.set("partName", partJson.get("partName"));
                node2.setNodeValue(map);
                node2.setNodeValue(partJson);
                return node2;
            }).collect(Collectors.toList());
            node.setChildren(platformChildren);
            return node;
        }).collect(Collectors.toList());
    }

    /**
     * 获取辐射源轨迹
     */
    @Override
    public List<JsonNode> GetScenarioXmtrPosWithTimelineList(GetScenarioXmtrPosWithTimelineListPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String platformListJson = JacksonUtil.toJsonStr(para.getPlatformList());
        String string = ScenarioNativeUtil.getInstance()
                .GetScenarioXmtrPosWithTimelineList(nativeId, para.getHasRcvr(), para.getInterval(), platformListJson);

        return LibResultUtil.handleList(string, JsonNode.class);
    }

    @Override
    public void createEquivalentPlatform(EquivalentPlatformCreateRequest request) {
        String scenarioEditId = request.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo info = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        if (info == null) {
            return;
        }

        String name = request.getName();
        if (StringUtils.isBlank(name)) {
            request.setName("pro");
        }
        String side = request.getSide();
        if (StringUtils.isBlank(side)) {
            request.setSide("red");
        }

        try {
            EquivalentPlatformHelper.create(info.getLocalPath(), info.getStartUpFile(), request);
        } catch (IOException e) {
            throw new ServiceException("生成等效模型脚本失败");
        }
    }


    @Override
    public void removeEquivalentPlatform(EquivalentPlatformRemoveRequest request) {
        String scenarioEditId = request.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo info = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        if (info == null) {
            return;
        }
        try {
            EquivalentPlatformHelper.remove(info.getLocalPath(), info.getStartUpFile());
        } catch (IOException e) {
            throw new ServiceException("删除等效模型脚本失败");
        }
    }
}
