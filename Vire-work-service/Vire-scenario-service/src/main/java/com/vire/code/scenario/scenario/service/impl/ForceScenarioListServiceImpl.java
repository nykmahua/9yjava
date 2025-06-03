package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.mapper.ResourceMapper;
import com.vire.code.scenario.scenario.entity.dto.*;
import com.vire.code.scenario.scenario.entity.form.PlatformAddForm;
import com.vire.code.scenario.scenario.entity.form.PlatformDeletePara;
import com.vire.code.scenario.scenario.entity.form.PlatformListPara;
import com.vire.code.scenario.scenario.entity.form.PlatformMultiAddForm;
import com.vire.code.scenario.scenario.entity.model.ForceScenarioList;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.enums.ForceTypeEnum;
import com.vire.code.scenario.scenario.enums.FormationEnum;
import com.vire.code.scenario.scenario.mapper.ForceScenarioListMapper;
import com.vire.code.scenario.scenario.service.IForceScenarioListService;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.utils.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class ForceScenarioListServiceImpl implements IForceScenarioListService {

    @Autowired
    private ForceScenarioListMapper forceScenarioListMapper;

    @Autowired
    private IPlatformService iPlatformService;

    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    private ResourceMapper resourceMapper;


    @Override
    public void saveForceScenario(ForceScenarioListDTO addDTO) {
        if (addDTO.getType().equals("GROUP")) {
            List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getParentId, addDTO.getParentId())
                    .eq(ForceScenarioList::getScenarioId, addDTO.getScenarioId())
                    .eq(ForceScenarioList::getForceName, addDTO.getForceName()));
            if (!CollectionUtils.isEmpty(forceScenarioLists)) {
                throw new ServiceException("编组名称重复");
//                return Result.fail(500, "编组名字重复");
            }
        }
        ForceScenarioList forceScenarioList = new ForceScenarioList();
        BeanUtils.copyProperties(addDTO, forceScenarioList);
        if (addDTO.getType().equals("TROOP")) {
            Map<String, String> map = new HashMap<>();
            List<String> listStr = new ArrayList<>();
            // 循环去根据兵力池数量生成相对平台数量
            Integer platformNum = addDTO.getPlatformNum();
            List<PlatformVo> platformVos = iPlatformService.platformList(addDTO.getScenarioEditId(), null);
            Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());

            // 生成平台名称不能重复，生成新的
            String genName = iPlatformService.getGenName(platformNames, addDTO.getForceName());
            listStr.add(genName);
            List<PlatformMultiAddForm.PlatformInfo> platformList = new ArrayList<>();
            for (int i = 0; i < platformNum; i++) {
                PlatformAddForm platformAddForm = new PlatformAddForm();
                platformAddForm.setAltitude(new BigDecimal(addDTO.getAlt()));
                platformAddForm.setLatitude(new BigDecimal(addDTO.getLat()));
                platformAddForm.setLongitude(new BigDecimal(addDTO.getLon()));
                platformAddForm.setPlatType(addDTO.getPlatformName());
                platformAddForm.setSide(addDTO.getFormation());
                platformAddForm.setName(genName);
                platformAddForm.setScenarioEditId(addDTO.getScenarioEditId());
                platformList.add(BeanUtil.copyProperties(platformAddForm, PlatformMultiAddForm.PlatformInfo.class));

                String[] nameArr = genName.split("_");
                String num = nameArr[nameArr.length - 1];
                int nameNum = Integer.parseInt(num) + 1;
                genName = addDTO.getForceName().toLowerCase() + "_" + nameNum;
                listStr.add(genName);
            }
            batchAddPlatform(platformList, addDTO.getScenarioEditId());

            // 处理forceGenId
            if (!CollectionUtils.isEmpty(listStr)) {
                listStr.remove(listStr.size() - 1);
                String sub = String.join(",", listStr);
                map.put(addDTO.getScenarioId() + "-" + addDTO.getForceId(), sub);
            }
            String forceNewId = addDTO.getScenarioId() + "-" + addDTO.getForceId();
            if (map.get(forceNewId) != null) {
                String forceGenId = map.get(forceNewId);
                forceScenarioList.setForceGenId(forceGenId);
            }
        }
        forceScenarioList.setForceId(UuidUtil.uuid());
        forceScenarioListMapper.insert(forceScenarioList);
    }

    /**
     * 更新编队的名称，不能修改装备的名称
     *
     * @param updateDTO
     * @return
     */
    @Override
    public Long updateForceScenario(ForceScenarioListDTO updateDTO) {
        ForceScenarioList forceScenarioList = new ForceScenarioList();
        BeanUtils.copyProperties(updateDTO, forceScenarioList);
        if (updateDTO.getParentId() != null) {
            List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getParentId, updateDTO.getParentId())
                    .eq(ForceScenarioList::getScenarioId, updateDTO.getScenarioId())
                    .ne(ForceScenarioList::getForceId, updateDTO.getForceId())
                    .eq(ForceScenarioList::getForceName, updateDTO.getForceName()));
            if (!CollectionUtils.isEmpty(forceScenarioLists)) {
                throw new ServiceException("编组名称重复");
//                return Result.fail(500, "编组名字重复");
            }
        }
        if (updateDTO.getParentId() != null && updateDTO.getParentId() != 0) {
            ForceScenarioList forceScenarioList1 = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getForceId, updateDTO.getParentId()));
            forceScenarioList.setFormation(forceScenarioList1.getFormation());
        }
        forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<ForceScenarioList>()
                .eq(ForceScenarioList::getForceId, updateDTO.getForceId())
                .eq(ForceScenarioList::getScenarioId, updateDTO.getScenarioId()));
        return forceScenarioList.getForceId();
    }

    @Override
    public void importExcelScenario(MultipartFile file, String scenarioId, String scenarioEditId) {
        try {
            List<ForceScenarioImportDTO> importForceList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, ForceScenarioImportDTO.class);

            Map<String, Long> idMap = new HashMap<>();
            importForceList.forEach(x -> {
                idMap.put(x.getForceName() + "_" + x.getParentName(), UuidUtil.uuid());
            });
            for (ForceScenarioImportDTO lcForceProgrammingImportDTO : importForceList) {
                ForceScenarioList forceScenarioList = new ForceScenarioList();
                BeanUtils.copyProperties(lcForceProgrammingImportDTO, forceScenarioList);

                String newForceName = lcForceProgrammingImportDTO.getForceName() + "_" + lcForceProgrammingImportDTO.getParentName();
                List<ForceScenarioImportDTO> collect = importForceList.stream().filter(x -> x.getForceName().equals(lcForceProgrammingImportDTO.getParentName())).collect(Collectors.toList());
                String parentName = CollectionUtils.isEmpty(collect) ? null : collect.get(collect.size() - 1).getParentName();
                String newParenName = lcForceProgrammingImportDTO.getParentName() + "_" + parentName;
                forceScenarioList.setForceId(idMap.get(newForceName));
                forceScenarioList.setParentId(idMap.get(newParenName) == null ? 0L : idMap.get(newParenName));
                //lcForceProgramming.setInfrastructure(lcForceProgrammingImportDTO.getInfrastructure().equals("是") ? "0" : "1");
                forceScenarioList.setType(ForceTypeEnum.getForceTypeEnumByMsg(lcForceProgrammingImportDTO.getType()));
                forceScenarioList.setFormation(FormationEnum.getFormationEnumByMsg(lcForceProgrammingImportDTO.getFormation()));

                ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>()
                        .eq(ParaModule::getModule, forceScenarioList.getPlatformName()));
                if (Objects.nonNull(paraModule)) {
                    forceScenarioList.setPlatformId(String.valueOf(paraModule.getId()));
                    forceScenarioList.setPlatformType(paraModule.getClassification());
                }

                Resource resource = resourceMapper.selectOne(new LambdaQueryWrapper<Resource>()
                        .eq(Resource::getName, forceScenarioList.getResource3dName()));
                if (Objects.nonNull(resource)) {
                    forceScenarioList.setResource3dId(String.valueOf(resource.getId()));
                    forceScenarioList.setResource3d(String.valueOf(resource.getFileId()));
                }
                forceScenarioList.setScenarioId(scenarioId);

                if (forceScenarioList.getType().equals("TROOP") && StringUtils.isNotBlank(lcForceProgrammingImportDTO.getForceGenId())) {
                    // 循环去根据兵力池数量生成相对平台数量
//                    Integer platformNum = forceScenarioList.getPlatformNum();
//                    List<PlatformVo> platformVos = iPlatformService.platformList(scenarioEditId, null);
//                    Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
                    // 生成平台名称不能重复，生成新的
                    String forceGenId = lcForceProgrammingImportDTO.getForceGenId();
                    List<String> genNames = Arrays.asList(forceGenId.split(","));
                    for (String genName : genNames) {
                        PlatformAddForm platformAddForm = new PlatformAddForm();
                        platformAddForm.setAltitude(new BigDecimal(forceScenarioList.getAlt()));
                        platformAddForm.setLatitude(new BigDecimal(forceScenarioList.getLat()));
                        platformAddForm.setLongitude(new BigDecimal(forceScenarioList.getLon()));
                        platformAddForm.setPlatType(forceScenarioList.getPlatformName());
                        platformAddForm.setSide(forceScenarioList.getFormation());
                        platformAddForm.setName(genName);
                        platformAddForm.setScenarioEditId(scenarioEditId);
                        iPlatformService.savePlatform(platformAddForm);
                    }
                }
                forceScenarioListMapper.insert(forceScenarioList);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void exportExcelScenario(HttpServletResponse response, String scenarioId) {
        try {
            List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getScenarioId, scenarioId));

            List<ForceScenarioReportDTO> reportDTOList = new ArrayList<>();
            for (ForceScenarioList forceScenarioList : forceScenarioLists) {
                ForceScenarioReportDTO lcForceProgrammingReportDTO = new ForceScenarioReportDTO();
                BeanUtils.copyProperties(forceScenarioList, lcForceProgrammingReportDTO);
                if (!StringUtils.isBlank(forceScenarioList.getInfrastructure())) {
                    lcForceProgrammingReportDTO.setInfrastructure(forceScenarioList.getInfrastructure().equals("0") ? "是" : "否");
                }
                lcForceProgrammingReportDTO.setType(ForceTypeEnum.getForceTypeEnumByCode(forceScenarioList.getType()));
                lcForceProgrammingReportDTO.setFormation(FormationEnum.getFormationEnumByCode(forceScenarioList.getFormation()));
                if (forceScenarioList.getParentId() != 0L) {
                    ForceScenarioList forceScenarioList1 = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<ForceScenarioList>()
                            .eq(ForceScenarioList::getForceId, forceScenarioList.getParentId()));

                    lcForceProgrammingReportDTO.setParentName(forceScenarioList1.getForceName());
                }
                reportDTOList.add(lcForceProgrammingReportDTO);
            }

            String fileName = "force_scenario_template";
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename= " + fileName + UuidUtil.uuid() + ".xlsx");

            ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();

            WriteSheet writeSheet = EasyExcel.writerSheet("兵力编成").head(ForceScenarioReportDTO.class).build();
            excelWriter.write(reportDTOList, writeSheet);
            excelWriter.finish();
            excelWriter.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void copyScenario(ForceScenarioListCopyDTO copyDTO) {
        List<ForceScenarioList> list = new ArrayList<>();
        ForceScenarioList forceScenarioList = new ForceScenarioList();
        BeanUtils.copyProperties(copyDTO, forceScenarioList);
        if (forceScenarioList.getForceName().contains(" _")) {
            String[] split = forceScenarioList.getForceName().split(" _");
            forceScenarioList.setForceName(split[0]);
        }
        List<ForceScenarioList> queryForceNameList = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                .like(ForceScenarioList::getForceName, forceScenarioList.getForceName())
                .eq(ForceScenarioList::getScenarioId, forceScenarioList.getScenarioId()));

        String newName = forceScenarioList.getForceName();
        if (CollectionUtil.isNotEmpty(queryForceNameList)) {
            // 复制第一层重命名
            String name = queryForceNameList.get(queryForceNameList.size() - 1).getForceName();
            if (name.contains(" _")) {
                String[] arr = name.split(" _");
                String finalName = arr[0];

                String last = arr[1];
                int len = Integer.parseInt(last);
                newName = finalName + " _" + (len + 1);
            } else {
                newName = name + " _" + 1;
            }
        }

        forceScenarioList.setForceName(newName);
        Long uuid = UuidUtil.uuid();
        forceScenarioList.setForceId(uuid);
        list.add(forceScenarioList);
        getChildrenScenarioCopy(copyDTO.getChildren(), uuid, list);
        List<ForceScenarioList> list1 = new ArrayList<>();
        for (ForceScenarioList scenarioList : list) {
            if (StringUtils.isNotBlank(scenarioList.getPlatformName())) {
                scenarioList.setForceName(scenarioList.getPlatformName());
            }
            list1.add(scenarioList);
        }
        List<ForceScenarioList> disList = new ArrayList<>(list1.stream().collect(Collectors.toMap(ForceScenarioList::getPlatformName, x -> x,
                (existing, replacement) -> existing, LinkedHashMap::new)).values());
        for (ForceScenarioList forceScenarioListNew : disList) {

            if (forceScenarioListNew.getType().equals("TROOP") && StringUtils.isNotBlank(forceScenarioListNew.getForceGenId())) {
                Map<String, String> map = new HashMap<>();
                String[] split = forceScenarioListNew.getForceGenId().split(",");
                String lastName = split[split.length - 1];
                List<String> listStr = new ArrayList<>();
                // 循环去根据兵力池数量生成相对平台数量
                int platformNum = split.length;

                String copyName = copyName(lastName);
                List<PlatformMultiAddForm.PlatformInfo> platformList = new ArrayList<>();
                for (int i = 1; i <= platformNum; i++) {
                    PlatformAddForm platformAddForm = new PlatformAddForm();
                    platformAddForm.setAltitude(new BigDecimal(forceScenarioListNew.getAlt()));
                    platformAddForm.setLatitude(new BigDecimal(forceScenarioListNew.getLat()));
                    platformAddForm.setLongitude(new BigDecimal(forceScenarioListNew.getLon()));
                    platformAddForm.setPlatType(forceScenarioListNew.getPlatformName());
                    platformAddForm.setSide(forceScenarioListNew.getFormation());
                    if (i > 1) {
                        copyName = copyName(copyName);
                    }
                    platformAddForm.setName(copyName);
                    platformAddForm.setScenarioEditId(copyDTO.getScenarioEditId());
                    platformList.add(BeanUtil.copyProperties(platformAddForm, PlatformMultiAddForm.PlatformInfo.class));

                    listStr.add(copyName);
                }
                batchAddPlatform(platformList, copyDTO.getScenarioEditId());

                if (!CollectionUtils.isEmpty(listStr)) {
                    String sub = String.join(",", listStr);
                    map.put(forceScenarioListNew.getScenarioId() + "-" + forceScenarioListNew.getForceId(), sub);
                }
                String forceNewId = forceScenarioListNew.getScenarioId() + "-" + forceScenarioListNew.getForceId();
                if (map.get(forceNewId) != null) {
                    String forceGenId = map.get(forceNewId);
                    forceScenarioListNew.setForceGenId(forceGenId);
                }
            }
            forceScenarioListMapper.insert(forceScenarioListNew);
        }
    }

    private void batchAddPlatform(List<PlatformMultiAddForm.PlatformInfo> platformList, String scenarioEditId) {
        String jsonString = JSON.toJSONString(platformList);
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String s = ScenarioNativeUtil.getInstance().AddMultiPlatform(nativeId, jsonString);
        LibResultUtil.validate(s);
    }

    @Override
    public List<ForcePlatformQueryDTO> listForcePlat(String scenarioEditId, String scenarioId, String forceName, String formation) {
        List<ForcePlatformQueryDTO> all = new ArrayList<>();
        List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                .eq(ForceScenarioList::getScenarioId, scenarioId)
                .eq(StringUtils.isNotBlank(formation), ForceScenarioList::getFormation, formation));
        for (ForceScenarioList forceScenarioList : forceScenarioLists) {
            ForcePlatformQueryDTO forcePlatformQueryDTO = new ForcePlatformQueryDTO();
            BeanUtils.copyProperties(forceScenarioList, forcePlatformQueryDTO);
            all.add(forcePlatformQueryDTO);
        }

        List<PlatformVo> platformVos = iPlatformService.platformList(scenarioEditId, new PlatformListPara());

        List<ForcePlatformQueryDTO> topList = all.stream().filter(x -> x.getParentId() == 0L).collect(Collectors.toList());
        List<ForcePlatformQueryDTO> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(topList)) {
            for (ForcePlatformQueryDTO forcePlatformQueryDTO : topList) {
                ForcePlatformQueryDTO children = getChildrenNew(forcePlatformQueryDTO, all, platformVos);
                result.add(children);
            }
        } else {
            List<Long> forceIds = all.stream().map(ForcePlatformQueryDTO::getForceId).collect(Collectors.toList());
            List<ForcePlatformQueryDTO> finalList = all.stream().filter(x -> !forceIds.contains(x.getParentId())).collect(Collectors.toList());
            for (ForcePlatformQueryDTO forcePlatformQueryDTO : finalList) {
                ForcePlatformQueryDTO children = getChildrenNew(forcePlatformQueryDTO, all, platformVos);
                result.add(children);
            }
        }
        for (ForcePlatformQueryDTO programmingListDTO : result) {
            updateSumToRootNew(programmingListDTO);
        }
        if (StringUtils.isBlank(forceName)) {
            return result;
        } else {
            // 内存处理搜索框模糊搜索
            List<ForcePlatformQueryDTO> tree = new ArrayList<>();
            if (!CollectionUtils.isEmpty(result)) {
                for (ForcePlatformQueryDTO forcePlatformQueryDTO : result) {
                    ForcePlatformQueryDTO matchingNodes = findMatchingNodesNew(forcePlatformQueryDTO, forceName);
                    if (Objects.nonNull(matchingNodes)) {
                        tree.add(matchingNodes);
                    }
                }
            }
            return tree;
        }
    }

    @Override
    public Set<Long> delForcePlat(Long forceId, String forceName, String scenarioId, String scenarioEditId) {
        ForceScenarioList forceScenarioList = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<ForceScenarioList>()
                .eq(ForceScenarioList::getForceId, forceId)
                .eq(ForceScenarioList::getScenarioId, scenarioId));

        Set<Long> result = new LinkedHashSet<>();

        if (!StringUtils.isBlank(forceName) && forceScenarioList.getType().equals("TROOP")) {
            result.add(forceId);
            List<String> nameList = Arrays.asList(forceScenarioList.getForceGenId().split(","));
            List<String> filterList = nameList.stream().filter(x -> x.equals(forceName)).collect(Collectors.toList());

            for (String s : filterList) {
                PlatformDeletePara platformDeletePara = new PlatformDeletePara();
                platformDeletePara.setPlatformName(s);
                platformDeletePara.setScenarioEditId(scenarioEditId);
                iPlatformService.deleteByPlatformName(platformDeletePara);
            }

            if (StringUtils.isBlank(forceScenarioList.getForceGenId()) || nameList.size() == 1) {
                forceScenarioListMapper.delete(new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getForceId, forceScenarioList.getForceId())
                        .eq(ForceScenarioList::getScenarioId, forceScenarioList.getScenarioId()));

                ForceScenarioList forceScenarioListUp = new ForceScenarioList();
                forceScenarioListUp.setPlatformNum(0);
                forceScenarioListMapper.update(forceScenarioListUp, new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getForceId, forceScenarioList.getParentId())
                        .eq(ForceScenarioList::getScenarioId, scenarioId));
            } else {
                List<String> updateGenId = nameList.stream().filter(x -> !x.equals(forceName)).collect(Collectors.toList());
                forceScenarioList.setForceGenId(String.join(",", updateGenId));
                forceScenarioList.setPlatformNum(forceScenarioList.getPlatformNum() - 1);
                forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getForceId, forceId)
                        .eq(ForceScenarioList::getScenarioId, scenarioId));
            }
        } else {
            Set<ForceScenarioList> forceScenarioListSet = new LinkedHashSet<>();
            getChildrenForceIdNew(forceScenarioList.getForceId(), forceScenarioListSet);
            ForceScenarioList forceScenarioListNew = new ForceScenarioList();
            BeanUtils.copyProperties(forceScenarioList, forceScenarioListNew);
            forceScenarioListSet.add(forceScenarioListNew);
            for (ForceScenarioList forceScenarioList1 : forceScenarioListSet) {
                result.add(forceScenarioList1.getForceId());
                if (forceScenarioList1.getType().equals("TROOP")) {
                    List<String> nameList = Arrays.asList(forceScenarioList1.getForceGenId().split(","));
                    for (String s : nameList) {
                        PlatformDeletePara platformDeletePara = new PlatformDeletePara();
                        platformDeletePara.setPlatformName(s);
                        platformDeletePara.setScenarioEditId(scenarioEditId);
                        iPlatformService.deleteByPlatformName(platformDeletePara);
                    }
                }
                forceScenarioListMapper.delete(new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getForceId, forceScenarioList1.getForceId())
                        .eq(ForceScenarioList::getScenarioId, forceScenarioList1.getScenarioId()));

                if (forceScenarioList1.getParentId() != 0L) {
                    ForceScenarioList forceScenarioListUp = new ForceScenarioList();
                    forceScenarioListUp.setPlatformNum(0);
                    forceScenarioListMapper.update(forceScenarioListUp, new LambdaQueryWrapper<ForceScenarioList>()
                            .eq(ForceScenarioList::getForceId, forceScenarioList1.getParentId())
                            .eq(ForceScenarioList::getScenarioId, scenarioId));
                }
            }
        }
        return result;
    }

    /**
     * 根据id查询下级节点数据
     *
     * @param id
     * @param list
     */
    private void getChildrenForceIdNew(Long id, Set<ForceScenarioList> list) {
        List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                .eq(ForceScenarioList::getParentId, id));
        for (ForceScenarioList forceScenarioList : forceScenarioLists) {
            if (forceScenarioList.getParentId().equals(id)) {
                ForceScenarioList forceScenarioList2 = new ForceScenarioList();
                BeanUtils.copyProperties(forceScenarioList, forceScenarioList2);
                list.add(forceScenarioList2);
                getChildrenForceIdNew(forceScenarioList.getForceId(), list);
            }
        }

    }

    /**
     * 部署后兵力编成树形式向上统计数量
     *
     * @param node
     */
    private void updateSumToRootNew(ForcePlatformQueryDTO node) {
        if (node.getPlatformNum() == null) {
            node.setPlatformNum(0);
        }
        int sum = 0;
        if (!CollectionUtils.isEmpty(node.getChildren())) {
            for (ForcePlatformQueryDTO child : node.getChildren()) {
                updateSumToRootNew(child);
                sum += child.getPlatformNum();
                ForceScenarioList forceScenarioList = new ForceScenarioList();
                forceScenarioList.setPlatformNum(sum);
                forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getScenarioId, node.getScenarioId())
                        .eq(ForceScenarioList::getForceId, node.getForceId()));
            }

            node.setPlatformNum(sum);
        } else {
            if (!"TROOP".equals(node.getType())) {
                node.setPlatformNum(0);

                ForceScenarioList forceScenarioList = new ForceScenarioList();
                forceScenarioList.setPlatformNum(0);
                forceScenarioList.setForceGenId("");
                forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<ForceScenarioList>()
                        .eq(ForceScenarioList::getScenarioId, node.getScenarioId())
                        .eq(ForceScenarioList::getForceId, node.getForceId()));
            }
        }
    }

    /**
     * 部署后兵力编成递归获取树形结构
     *
     * @param entity
     * @param list
     * @return
     */
    private ForcePlatformQueryDTO getChildrenNew(ForcePlatformQueryDTO entity, List<ForcePlatformQueryDTO> list, List<PlatformVo> platformVos) {
        ForcePlatformQueryDTO forcePlatformQueryDTO = new ForcePlatformQueryDTO();
        try {
            BeanUtils.copyProperties(entity, forcePlatformQueryDTO);
            List<ForcePlatformQueryDTO> childList = new ArrayList<>();
            for (ForcePlatformQueryDTO listDTO : list) {
                if (Objects.nonNull(listDTO.getParentId()) && entity.getForceId().equals(listDTO.getParentId())) {
                    if (listDTO.getType().equals("TROOP") && !StringUtils.isBlank(listDTO.getForceGenId())) {
                        String[] p = listDTO.getForceGenId().split(",");
                        List<String> listId = Arrays.asList(p);
                        List<String> listNew = new ArrayList<>();
                        platformVos.forEach(p1 -> {
                            List<String> collect = listId.stream().filter(l -> p1.getName().equals(l)).collect(Collectors.toList());
                            listNew.addAll(collect);
                        });

                        List<String> resultList = new ArrayList<>();
                        for (String l : listId) {
                            if (listNew.contains(l)) {
                                resultList.add(l);
                            }
                        }
                        for (String s : resultList) {
                            ForcePlatformQueryDTO forcePlatformQueryDTO1 = new ForcePlatformQueryDTO();
                            BeanUtils.copyProperties(listDTO, forcePlatformQueryDTO1);
                            forcePlatformQueryDTO1.setForceName(s);
                            forcePlatformQueryDTO1.setPlatformNum(1);
                            childList.add(forcePlatformQueryDTO1);
                        }

                        // 清除想定中不存在的平台记录
                        if (CollectionUtil.isEmpty(resultList)) {
                            forceScenarioListMapper.deleteById(listDTO.getId());
                        } else {
                            ForceScenarioList update = new ForceScenarioList();
                            update.setForceGenId(String.join(",", resultList));
                            update.setId(listDTO.getId());
                            forceScenarioListMapper.updateById(update);
                        }
                    } else {
                        childList.add(listDTO);
                    }
                }
            }
            forcePlatformQueryDTO.setChildren(childList);
            if (CollectionUtils.isEmpty(childList)) {
                return forcePlatformQueryDTO;
            }
            List<ForcePlatformQueryDTO> finalList = new ArrayList<>();
            for (ForcePlatformQueryDTO dto : childList) {
                List<ForcePlatformQueryDTO> childrenList = new ArrayList<>();
                ForcePlatformQueryDTO children = getChildrenNew(dto, list, platformVos);
                childrenList.add(children);
                finalList.addAll(childrenList);
            }
            forcePlatformQueryDTO.setChildren(finalList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return forcePlatformQueryDTO;
    }

    /**
     * 复制信息递归查询子级信息
     *
     * @param children
     * @param uuid
     * @param list
     */
    private void getChildrenScenarioCopy(List<ForceScenarioListCopyDTO> children, Long uuid, List<ForceScenarioList> list) {
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (ForceScenarioListCopyDTO child : children) {
            ForceScenarioList forceScenarioList = new ForceScenarioList();
            BeanUtils.copyProperties(child, forceScenarioList);
            Long uuidNew = UuidUtil.uuid();
            forceScenarioList.setForceId(uuidNew);
            forceScenarioList.setParentId(uuid);
            list.add(forceScenarioList);

            getChildrenScenarioCopy(child.getChildren(), uuidNew, list);
        }
    }

    private String copyName(String lastName) {
        int index = lastName.lastIndexOf("_");
        String substring = lastName.substring(index + 1);
        Pattern compile = Pattern.compile("(.*_)\\d+$");
        Matcher matcher = compile.matcher(lastName);
        if (matcher.find()) {
            Integer num = Integer.valueOf(substring);
            int i = num + 1;
            return matcher.group(1) + i;
        }
        return lastName;
    }

    private ForcePlatformQueryDTO findMatchingNodesNew(ForcePlatformQueryDTO listDTO, String forceName) {
        if (listDTO.getForceName().contains(forceName)) {
            return cloneTreeNew(listDTO);
        }
        ForcePlatformQueryDTO forcePlatformQueryDTO = BeanUtil.copyProperties(listDTO, ForcePlatformQueryDTO.class);
        forcePlatformQueryDTO.setChildren(null);

        List<ForcePlatformQueryDTO> children = listDTO.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (ForcePlatformQueryDTO child : children) {
                ForcePlatformQueryDTO matchedChild = findMatchingNodesNew(child, forceName);
                if (matchedChild != null) {
                    forcePlatformQueryDTO.addChild(matchedChild);
                }
            }
        }

        try {
            if (CollectionUtils.isEmpty(forcePlatformQueryDTO.getChildren())) {
                return null;
            } else {
                return cloneTreeNew(forcePlatformQueryDTO);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ForcePlatformQueryDTO cloneTreeNew(ForcePlatformQueryDTO lcForceProgrammingListDTO) {
        ForcePlatformQueryDTO forcePlatformQueryDTO = BeanUtil.copyProperties(lcForceProgrammingListDTO, ForcePlatformQueryDTO.class);
        forcePlatformQueryDTO.setChildren(null);

        List<ForcePlatformQueryDTO> children = lcForceProgrammingListDTO.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (ForcePlatformQueryDTO child : children) {
                ForcePlatformQueryDTO cloneChild = cloneTreeNew(child);
                forcePlatformQueryDTO.addChild(cloneChild);
            }
        }
        return forcePlatformQueryDTO;
    }

}
