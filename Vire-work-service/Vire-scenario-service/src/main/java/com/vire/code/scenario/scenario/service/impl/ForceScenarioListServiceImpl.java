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
import com.vire.code.scenario.scenario.entity.form.PlatformDeleteBatchPara;
import com.vire.code.scenario.scenario.entity.form.PlatformDeletePara;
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
import org.springframework.util.StopWatch;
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
            List<PlatformVo> platformVos = iPlatformService.purePlatformList(addDTO.getScenarioEditId());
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

    /**
     * 填充全路径
     *
     * @param dtos
     * @param i
     * @return
     */
    private String genPath(List<ForceScenarioImportDTO> dtos, int i) {
        ForceScenarioImportDTO dto = dtos.get(i);
        String parentName = dto.getParentName();
        List<ForceScenarioImportDTO> forceScenarioImportDTOS = dtos.subList(0, i);
        StringBuilder parentBuilder = new StringBuilder();
        int prefixIndex = forceScenarioImportDTOS.size() - 1;
        while (StringUtils.isNotBlank(parentName)) {
            ForceScenarioImportDTO forceScenarioImportDTO = null;
            for (int k = prefixIndex; k >= 0; k--) {
                ForceScenarioImportDTO dto1 = forceScenarioImportDTOS.get(k);
                if (dto1.getForceName().equals(parentName)) {
                    forceScenarioImportDTO = dto1;
                    prefixIndex = k - 1;
                    break;
                }
            }
            if (Objects.isNull(forceScenarioImportDTO)) {
                break;
//                throw new ServiceException(String.format("未找到数据%s的父类数据%s", dto.getForceName(), dto.getParentName()));
            }
            parentBuilder.append(forceScenarioImportDTO.getForceName()).append(",");
            parentName = forceScenarioImportDTO.getParentName();
        }
        dto.setTmpPath(parentBuilder.toString());
        return dto.getForceName() + "," + dto.getTmpPath();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importExcelScenario(MultipartFile file, String scenarioId, String scenarioEditId) {
        try {
            List<ForceScenarioImportDTO> importForceList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, ForceScenarioImportDTO.class);

            Map<String, Long> idMap = new HashMap<>();
            for (int i = 0; i < importForceList.size(); i++) {
                idMap.put(genPath(importForceList, i), UuidUtil.uuid());
            }
            for (ForceScenarioImportDTO lcForceProgrammingImportDTO : importForceList) {
                String parentPath = lcForceProgrammingImportDTO.getTmpPath();
                String newForceName = lcForceProgrammingImportDTO.getForceName() + "," + parentPath;
                lcForceProgrammingImportDTO.setForceId(idMap.get(newForceName));
                if (StringUtils.isNotBlank(parentPath)) {
                    Long parentId = idMap.get(parentPath);
                    if (Objects.isNull(parentId)) {
                        // 检查数据库中是否存在，不存在则报错
                        Long parentId1 = findParentId(parentPath, lcForceProgrammingImportDTO.getForceName(), scenarioId);
                        lcForceProgrammingImportDTO.setForceName(genName(parentId1, lcForceProgrammingImportDTO.getForceName(), "copy", scenarioId));
                        lcForceProgrammingImportDTO.setParentId(parentId1);
                    } else {
                        lcForceProgrammingImportDTO.setParentId(parentId);
                    }
                } else {
                    // 检查数据库中是否存在同名根目录，否则改名
                    lcForceProgrammingImportDTO.setForceName(genName(0L, lcForceProgrammingImportDTO.getForceName(), "copy", scenarioId));
                    lcForceProgrammingImportDTO.setParentId(0L);
                }
            }

            for (ForceScenarioImportDTO lcForceProgrammingImportDTO : importForceList) {
                ForceScenarioList forceScenarioList = new ForceScenarioList();
                BeanUtils.copyProperties(lcForceProgrammingImportDTO, forceScenarioList);

                String parentPath = lcForceProgrammingImportDTO.getTmpPath();
                String newForceName = lcForceProgrammingImportDTO.getForceName() + "," + parentPath;

                forceScenarioList.setForceId(idMap.get(newForceName));
                forceScenarioList.setParentId(idMap.get(parentPath) == null ? 0L : idMap.get(parentPath));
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
                    String forceGenId = lcForceProgrammingImportDTO.getForceGenId();
                    String[] genNames = forceGenId.split(",");
                    List<PlatformMultiAddForm.PlatformInfo> platformList = new ArrayList<>();
                    for (String genName : genNames) {
                        PlatformAddForm platformAddForm = new PlatformAddForm();
                        platformAddForm.setAltitude(new BigDecimal(forceScenarioList.getAlt()));
                        platformAddForm.setLatitude(new BigDecimal(forceScenarioList.getLat()));
                        platformAddForm.setLongitude(new BigDecimal(forceScenarioList.getLon()));
                        platformAddForm.setPlatType(forceScenarioList.getPlatformName());
                        platformAddForm.setSide(forceScenarioList.getFormation());
                        platformAddForm.setName(genName);
                        platformAddForm.setScenarioEditId(scenarioEditId);
                        platformList.add(BeanUtil.copyProperties(platformAddForm, PlatformMultiAddForm.PlatformInfo.class));
                    }
                    batchAddPlatform(platformList, scenarioEditId);
                }
                forceScenarioListMapper.insert(forceScenarioList);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Long findParentId(String parentPath, String name, String scenarioId) {
        String[] split = parentPath.split(",");
        List<String> strings = Arrays.asList(split);
        Long parentId = 0L;
        for (int i = strings.size() - 1; i >= 0; i--) {
            ForceScenarioList lcForceProgramming = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getForceName, strings.get(i))
                    .eq(ForceScenarioList::getParentId, parentId)
                    .eq(ForceScenarioList::getScenarioId, scenarioId));
            if (Objects.isNull(lcForceProgramming)) {
                throw new ServiceException(String.format("未在数据库中找到数据[%s]的父类", name));
            }
            parentId = lcForceProgramming.getForceId();
        }
        return parentId;
    }

    private String genName(Long parentId, String name, String attach, String scenarioId) {
        String tmpName = null;
        Integer count;
        do {
            tmpName = StringUtils.isBlank(tmpName) ? name : tmpName + "_" + attach;
            count = forceScenarioListMapper.selectCount(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getForceName, tmpName)
                    .eq(ForceScenarioList::getParentId, parentId)
                    .eq(ForceScenarioList::getScenarioId, scenarioId));
        } while (count > 0);
        return tmpName;
    }

    @Override
    public void exportExcelScenario(HttpServletResponse response, String scenarioEditId, ForceScenarioListReqDTO reqDTO) {
        try {
            String scenarioId = reqDTO.getScenarioId();
            Long forceId = reqDTO.getForceId();
            String forceName = reqDTO.getForceName();

            List<PlatformVo> platformVos = iPlatformService.purePlatformList(scenarioEditId);
            platformVos = CollectionUtil.isNotEmpty(platformVos) ? platformVos : Collections.emptyList();
            Map<String, PlatformVo> platformMap = platformVos.stream().collect(Collectors.toMap(PlatformVo::getName, a -> a));

            List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getScenarioId, scenarioId));

            Map<Long, List<ForceScenarioList>> parentIdMap = forceScenarioLists.stream().collect(Collectors.groupingBy(ForceScenarioList::getParentId));
            Map<Long, ForceScenarioList> idMap = forceScenarioLists.stream().collect(Collectors.toMap(ForceScenarioList::getForceId, a -> a, (a1, a2) -> a2));

            List<ForceScenarioList> rootList = new ArrayList<>();
            // 筛选指定forceId的数据
            if (Objects.nonNull(forceId)) {
                List<ForceScenarioList> tmpList = forceScenarioLists.stream().filter(forceScenarioList -> forceScenarioList.getForceId().equals(forceId)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(tmpList)) {
                    ForceScenarioList targetForce = tmpList.get(0);
                    if ("TROOP".equals(targetForce.getType())) {
                        // 装备
                        targetForce.setPlatformNum(1);
                        targetForce.setForceGenId(forceName);
                    }
                    rootList.add(targetForce);
                }
            } else {
                rootList = parentIdMap.get(0L);
            }

            List<ForceScenarioReportDTO> reportDTOList = new ArrayList<>();
            traverse(parentIdMap, idMap, rootList, reportDTOList, platformMap);

            String fileName = "force_scenario_template";
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=force_scenario_" + UuidUtil.uuid() + ".xlsx");

            ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();

            WriteSheet writeSheet = EasyExcel.writerSheet("兵力编成").head(ForceScenarioReportDTO.class).build();
            excelWriter.write(reportDTOList, writeSheet);
            excelWriter.finish();
            excelWriter.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void traverse(Map<Long, List<ForceScenarioList>> childrenMap, Map<Long, ForceScenarioList> idMap, List<ForceScenarioList> tmpList,
                          List<ForceScenarioReportDTO> reportDTOList, Map<String, PlatformVo> platformMap) {
        if (CollectionUtil.isEmpty(tmpList)) {
            return;
        }
        for (ForceScenarioList forceScenarioList : tmpList) {
            ForceScenarioReportDTO lcForceProgrammingReportDTO = new ForceScenarioReportDTO();
            BeanUtils.copyProperties(forceScenarioList, lcForceProgrammingReportDTO);
            if (!StringUtils.isBlank(forceScenarioList.getInfrastructure())) {
                lcForceProgrammingReportDTO.setInfrastructure(forceScenarioList.getInfrastructure().equals("0") ? "是" : "否");
            }
            lcForceProgrammingReportDTO.setType(ForceTypeEnum.getForceTypeEnumByCode(forceScenarioList.getType()));
            lcForceProgrammingReportDTO.setFormation(FormationEnum.getFormationEnumByCode(forceScenarioList.getFormation()));
            if (forceScenarioList.getParentId() != 0L) {
                lcForceProgrammingReportDTO.setParentName(idMap.get(forceScenarioList.getParentId()).getForceName());
            }

            if ("TROOP".equals(forceScenarioList.getType())) {
                String[] split = forceScenarioList.getForceGenId().split(",");
                for (String s : split) {
                    ForceScenarioReportDTO lcForceProgrammingReportTroop = BeanUtil.copyProperties(lcForceProgrammingReportDTO, ForceScenarioReportDTO.class);
                    lcForceProgrammingReportTroop.setForceGenId(s);
                    lcForceProgrammingReportTroop.setPlatformNum(1);

                    PlatformVo platformVo = platformMap.get(s);
                    if (Objects.nonNull(platformVo)) {
                        lcForceProgrammingReportTroop.setLat(platformVo.getLatitude().toPlainString());
                        lcForceProgrammingReportTroop.setLon(platformVo.getLongitude().toPlainString());
                        lcForceProgrammingReportTroop.setAlt(platformVo.getAltitude());
                    }
                    reportDTOList.add(lcForceProgrammingReportTroop);
                }
            } else {
                reportDTOList.add(lcForceProgrammingReportDTO);
            }

            traverse(childrenMap, idMap, childrenMap.get(forceScenarioList.getForceId()), reportDTOList, platformMap);
        }
    }

    @Override
    public void copyScenario(ForceScenarioListCopyDTO copyDTO) {
        List<ForceScenarioList> list = new ArrayList<>();
        ForceScenarioList forceScenarioList = new ForceScenarioList();
        BeanUtils.copyProperties(copyDTO, forceScenarioList);

        if (!"TROOP".equals(copyDTO.getType())) {
            // 复制编组时获取最新的分组名称
            String queryForceName = forceScenarioList.getForceName();
            if (queryForceName.contains(" _")) {
                String[] split = forceScenarioList.getForceName().split(" _");
                queryForceName = split[0];
            }
            List<ForceScenarioList> queryForceNameList = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                    .like(ForceScenarioList::getForceName, queryForceName)
                    .eq(ForceScenarioList::getParentId, forceScenarioList.getParentId())
                    .eq(ForceScenarioList::getScenarioId, forceScenarioList.getScenarioId()));
            String newName = queryForceName;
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
        } else {
            // 第一级就是装备的时候，默认就是复制具体的某一个
            forceScenarioList.setPlatformNum(1);
            forceScenarioList.setForceGenId(forceScenarioList.getForceName());
            forceScenarioList.setForceName(forceScenarioList.getPlatformName());
        }

        Long uuid = UuidUtil.uuid();
        forceScenarioList.setForceId(uuid);
        list.add(forceScenarioList);
        getChildrenScenarioCopy(copyDTO.getChildren(), uuid, list);

        List<PlatformVo> platformVos = iPlatformService.purePlatformList(copyDTO.getScenarioEditId());
        Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());

        for (ForceScenarioList forceScenarioListNew : list) {

            if (forceScenarioListNew.getType().equals("TROOP") && StringUtils.isNotBlank(forceScenarioListNew.getForceGenId())) {
                Map<String, String> map = new HashMap<>();
                String[] split = forceScenarioListNew.getForceGenId().split(",");
                String lastName = split[split.length - 1];
                String prefixName = prefixName(lastName);
                String copyName = iPlatformService.getGenName(platformNames, prefixName);

                List<String> listStr = new ArrayList<>();
                // 循环去根据兵力池数量生成相对平台数量
                int platformNum = forceScenarioListNew.getPlatformNum();
                List<PlatformMultiAddForm.PlatformInfo> platformList = new ArrayList<>();
                for (int i = 1; i <= platformNum; i++) {
                    PlatformAddForm platformAddForm = new PlatformAddForm();
                    platformAddForm.setAltitude(new BigDecimal(forceScenarioListNew.getAlt()));
                    platformAddForm.setLatitude(new BigDecimal(forceScenarioListNew.getLat()));
                    platformAddForm.setLongitude(new BigDecimal(forceScenarioListNew.getLon()));
                    platformAddForm.setPlatType(forceScenarioListNew.getPlatformName());
                    platformAddForm.setSide(forceScenarioListNew.getFormation());

                    if (i > 1) {
                        copyName = iPlatformService.getGenName(platformNames, prefixName);
                    }

                    platformAddForm.setName(copyName);
                    platformAddForm.setScenarioEditId(copyDTO.getScenarioEditId());
                    platformList.add(BeanUtil.copyProperties(platformAddForm, PlatformMultiAddForm.PlatformInfo.class));

                    listStr.add(copyName);
                    platformNames.add(copyName);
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

    /**
     * 批量添加平台, 目前限于[兵力编成]部署多个平台
     *
     * @param platformList
     * @param scenarioEditId
     */
    private void batchAddPlatform(List<PlatformMultiAddForm.PlatformInfo> platformList, String scenarioEditId) {
        String jsonString = JSON.toJSONString(platformList);
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String s = ScenarioNativeUtil.getInstance().AddMultiPlatform(nativeId, jsonString);
        LibResultUtil.validate(s);
    }

    @Override
    public List<ForcePlatformQueryDTO> listForcePlat(String scenarioEditId, String scenarioId, String forceName, String formation) {
        StopWatch stopWatch = new StopWatch();

        stopWatch.start("QueryDbData");
        List<ForcePlatformQueryDTO> all = new ArrayList<>();
        List<ForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<ForceScenarioList>()
                .eq(ForceScenarioList::getScenarioId, scenarioId)
                .eq(StringUtils.isNotBlank(formation), ForceScenarioList::getFormation, formation));
        for (ForceScenarioList forceScenarioList : forceScenarioLists) {
            ForcePlatformQueryDTO forcePlatformQueryDTO = new ForcePlatformQueryDTO();
            BeanUtils.copyProperties(forceScenarioList, forcePlatformQueryDTO);
            all.add(forcePlatformQueryDTO);
        }
        stopWatch.stop();

        stopWatch.start("GetPlatforms");
        List<PlatformVo> platformVos = iPlatformService.purePlatformList(scenarioEditId);
        stopWatch.stop();

        stopWatch.start("calculateInMemory");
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
        stopWatch.stop();

        log.info("耗时: {}", stopWatch.prettyPrint());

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

        // 父级分组需要减少的计数
        Integer parentDeleteNum;
        if (!StringUtils.isBlank(forceName) && forceScenarioList.getType().equals("TROOP")) {
            result.add(forceId);
            List<String> nameList = Arrays.asList(forceScenarioList.getForceGenId().split(","));
            List<String> filterList = nameList.stream().filter(x -> x.equals(forceName)).collect(Collectors.toList());

      /*      for (String s : filterList) {
                PlatformDeletePara platformDeletePara = new PlatformDeletePara();
                platformDeletePara.setPlatformName(s);
                platformDeletePara.setScenarioEditId(scenarioEditId);
                iPlatformService.deleteByPlatformName(platformDeletePara);
            }*/
            PlatformDeleteBatchPara platformDeletePara = new PlatformDeleteBatchPara();
            platformDeletePara.setScenarioEditId(scenarioEditId);
            platformDeletePara.setPlatformNames(filterList);
            iPlatformService.deletePlatformBatch(platformDeletePara);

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
            parentDeleteNum = 1;
        } else {
            Set<ForceScenarioList> forceScenarioListSet = new LinkedHashSet<>();
            getChildrenForceIdNew(forceScenarioList.getForceId(), forceScenarioListSet);
            ForceScenarioList forceScenarioListNew = new ForceScenarioList();
            BeanUtils.copyProperties(forceScenarioList, forceScenarioListNew);
            forceScenarioListSet.add(forceScenarioListNew);

            // 尝试批量删除
            Set<String> deletedPlatformSet = new HashSet<>();

            for (ForceScenarioList forceScenarioList1 : forceScenarioListSet) {
                result.add(forceScenarioList1.getForceId());
                if (forceScenarioList1.getType().equals("TROOP")) {
                    String[] nameList = forceScenarioList1.getForceGenId().split(",");
                    deletedPlatformSet.addAll(Arrays.asList(nameList));
                }
            }
            if (CollectionUtil.isNotEmpty(result)) {
                forceScenarioListMapper.delete(new LambdaQueryWrapper<ForceScenarioList>()
                        .in(ForceScenarioList::getForceId, result)
                        .eq(ForceScenarioList::getScenarioId, scenarioId));
            }
            if (CollectionUtil.isNotEmpty(deletedPlatformSet)) {
                List<PlatformVo> platformVos = iPlatformService.purePlatformList(scenarioEditId);
                Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
                // 获取交集
                deletedPlatformSet.retainAll(platformNames);
                PlatformDeleteBatchPara platformDeleteBatchPara = new PlatformDeleteBatchPara();
                platformDeleteBatchPara.setScenarioEditId(scenarioEditId);
                platformDeleteBatchPara.setPlatformNames(new ArrayList<>(deletedPlatformSet));
                // 批量删除
                iPlatformService.deletePlatformBatch(platformDeleteBatchPara);
            }
            parentDeleteNum = forceScenarioList.getPlatformNum();
        }

        // 更新父级分组的数量
        if (forceScenarioList.getParentId() != 0L) {
            ForceScenarioList forceScenarioListParent = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getForceId, forceScenarioList.getParentId())
                    .eq(ForceScenarioList::getScenarioId, scenarioId));
            ForceScenarioList forceScenarioListUp = new ForceScenarioList();
            forceScenarioListUp.setPlatformNum(forceScenarioListParent.getPlatformNum() - parentDeleteNum);
            forceScenarioListMapper.update(forceScenarioListUp, new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getForceId, forceScenarioListParent.getForceId())
                    .eq(ForceScenarioList::getScenarioId, scenarioId));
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
            }

            ForceScenarioList forceScenarioList = new ForceScenarioList();
            forceScenarioList.setPlatformNum(sum);
            forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<ForceScenarioList>()
                    .eq(ForceScenarioList::getScenarioId, node.getScenarioId())
                    .eq(ForceScenarioList::getForceId, node.getForceId()));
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
                            update.setPlatformNum(resultList.size());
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
        Map<String, List<ForceScenarioList>> troopList = new HashMap<>();
        Set<String> addedSet = new HashSet<>();
        for (ForceScenarioListCopyDTO child : children) {
            ForceScenarioList forceScenarioList = new ForceScenarioList();
            BeanUtils.copyProperties(child, forceScenarioList);
            forceScenarioList.setParentId(uuid);

            Long uuidNew;
            // 将相同platform的TROOP进行合并
            if ("TROOP".equals(child.getType())) {
                List<ForceScenarioList> forceScenarioLists = troopList.getOrDefault(child.getPlatformName(), new ArrayList<>());
                if (CollectionUtil.isNotEmpty(forceScenarioLists)) {
                    uuidNew = forceScenarioLists.get(0).getForceId();
                } else {
                    uuidNew = UuidUtil.uuid();
                }
                forceScenarioList.setForceId(uuidNew);

                forceScenarioLists.add(forceScenarioList);
                troopList.put(child.getPlatformName(), forceScenarioLists);
            } else {
                uuidNew = UuidUtil.uuid();
            }

            child.setTmpForceId(uuidNew);
        }

        for (ForceScenarioListCopyDTO child : children) {
            if ("TROOP".equals(child.getType())) {
                String platformName = child.getPlatformName();
                if (!addedSet.contains(platformName)) {
                    List<ForceScenarioList> forceScenarioListTmps = troopList.get(platformName);
                    if (CollectionUtil.isNotEmpty(forceScenarioListTmps)) {
                        ForceScenarioList forceScenarioListTmp = forceScenarioListTmps.get(0);
                        forceScenarioListTmp.setPlatformNum(forceScenarioListTmps.size());
                        forceScenarioListTmp.setForceGenId(forceScenarioListTmps.stream().map(ForceScenarioList::getForceName).collect(Collectors.joining(",")));
                        forceScenarioListTmp.setForceName(forceScenarioListTmp.getPlatformName());
                        list.add(forceScenarioListTmp);
                    }
                    addedSet.add(platformName);
                }
            } else {
                ForceScenarioList forceScenarioList = new ForceScenarioList();
                BeanUtils.copyProperties(child, forceScenarioList);
                forceScenarioList.setParentId(uuid);
                forceScenarioList.setForceId(child.getTmpForceId());
                list.add(forceScenarioList);
            }
        }

        for (ForceScenarioListCopyDTO child : children) {
            getChildrenScenarioCopy(child.getChildren(), child.getTmpForceId(), list);
        }
    }

    private String copyName(String lastName) {
        int index = lastName.lastIndexOf("_");
        String substring = lastName.substring(index + 1);
        Pattern compile = Pattern.compile("(.*_)\\d+$");
        Matcher matcher = compile.matcher(lastName);
        if (matcher.find()) {
            int num = Integer.parseInt(substring);
            int i = num + 1;
            return matcher.group(1) + i;
        }
        return lastName;
    }

    private String prefixName(String lastName) {
        int index = lastName.lastIndexOf("_");
        if (index != -1) {
            return lastName.substring(0, index);
        } else {
            return lastName;
        }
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
