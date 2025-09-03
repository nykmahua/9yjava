package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.api.R;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.para.ParaModuleAddForm;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.scenario.entity.dto.LcForceCountDTO;
import com.vire.code.scenario.scenario.entity.dto.LcForceLocationDTO;
import com.vire.code.scenario.scenario.entity.dto.LcForceOrgDTO;
import com.vire.code.scenario.scenario.entity.dto.lcImport.*;
import com.vire.code.scenario.scenario.entity.dto.lcReport.*;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.mapper.*;
import com.vire.code.scenario.scenario.service.ILcForceOrganizationService;
import com.vire.code.scenario.scenario.utils.BeanMainUtil;
import com.vire.code.scenario.scenario.utils.UuidUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LcForceOrganizationServiceImpl implements ILcForceOrganizationService {

    @Autowired
    private LcForceOrganizationMapper lcForceOrganizationMapper;
    @Autowired
    private LcForcePersonnelMapper lcForcePersonnelMapper;
    @Autowired
    private LcForceEquipmentMapper lcForceEquipmentMapper;
    @Autowired
    private LcForceRelMapper lcForceRelMapper;
    @Autowired
    private LcForceDictMapper lcForceDictMapper;
    @Autowired
    private LcForceLocationMapper lcForceLocationMapper;
    @Autowired
    private LcForceModuleInfoMapper lcForceModuleInfoMapper;
    @Autowired
    private LcForceMobilityMapper lcForceMobilityMapper;
    @Autowired
    private LcForcePayloadCapacityMapper lcForcePayloadCapacityMapper;
    @Autowired
    private LcForcePayloadMountingMapper lcForcePayloadMountingMapper;
    @Autowired
    private LcForceConditionMapper lcForceConditionMapper;
    @Autowired
    private IParaModuleService paraModuleService;
    @Autowired
    private ParaModuleMapper paraModuleMapper;
    @Autowired
    private ModelLibraryMapper modelLibraryMapper;
    @Autowired
    private LcForceExpandMapper lcForceExpandMapper;

    private final static String BASE_INFO = "基本信息";
    private final static String MOBILITY = "机动能力";
    private final static String CAPACITY_BASE_PARAM = "载荷信息-基本参数";
    private final static String CAPACITY_TARGET_DETECTION = "载荷信息-目标探测能力";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void analysisWord(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".docx")) throw new ServiceException("请上传docx文档");
        try (InputStream inputStream = file.getInputStream()) {
            List<List<String>> tableData = parseWordTable(inputStream);
            log.info("word表格数据:{}", tableData);
            int i = 0;
            String forceName = null;
            for (List<String> tableDatum : tableData) {
                if (!checkAllIsEmpty(tableDatum)) {
                    if (i >= 2) {
                        LcForceOrganization one = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                                .eq(LcForceOrganization::getForceName, tableDatum.get(4)));
                        Long forceId;
                        Long personnelId;
                        if (checkBefore7IsEmpty(tableDatum)) {
                            LcForceOrganization lcForceOrganization = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                                    .eq(LcForceOrganization::getForceName, forceName));
                            forceId = lcForceOrganization.getForceId();
//                            LcForcePersonnel lcForcePersonnel = lcForcePersonnelMapper.selectOne(new LambdaQueryWrapper<LcForcePersonnel>()
//                                    .eq(LcForcePersonnel::getForceId, forceId));
//                            personnelId = lcForcePersonnel.getId();
                        } else {
                            LcForceOrganization lcForceOrganization = new LcForceOrganization(
                                    UuidUtil.uuid(),
                                    tableDatum.get(1),
                                    Objects.nonNull(one) ? one.getForceId() : UuidUtil.uuid(),
                                    tableDatum.get(2),
                                    tableDatum.get(3),
                                    null,
                                    null
                            );
                            forceId = lcForceOrganization.getForceId();

                            LcForcePersonnel lcForcePersonnel = new LcForcePersonnel(
                                    UuidUtil.uuid(),
                                    tableDatum.get(5),
                                    tableDatum.get(6),
                                    tableDatum.get(7)
                            );
                            personnelId = lcForcePersonnel.getId();
                            // 部队编制新增
                            lcForceOrganizationMapper.insert(lcForceOrganization);
                            // 人员编制新增
                            lcForcePersonnelMapper.insert(lcForcePersonnel);
                        }

                        LcForceEquipment lcForceEquipment = new LcForceEquipment(
                                UuidUtil.uuid(),
                                forceId,
                                0L,
                                tableDatum.get(9),
                                tableDatum.get(10),
                                tableDatum.get(11)
                        );

                        LcForceRel lcForceDeploy = new LcForceRel(
                                UuidUtil.uuid(),
                                forceId,
                                0L,
                                0L
                        );

                        // 部队装备新增
                        lcForceEquipmentMapper.insert(lcForceEquipment);
                        // 装备力量部署新增
                        lcForceRelMapper.insert(lcForceDeploy);
                        if (!StringUtils.isEmpty(tableDatum.get(1))) {
                            forceName = tableDatum.get(1);
                        }
                    }
                    i++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<LcForceDictVo> getDict(String dictType, Long parentId) {
        List<LcForceDict> lcForceDicts = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>().eq(!StringUtils.isEmpty(dictType), LcForceDict::getDictType, dictType)
                .eq(parentId != null, LcForceDict::getParentId, parentId));
        List<LcForceDictVo> list = new ArrayList<>();
        for (LcForceDict lcForceDict : lcForceDicts) {
            LcForceDictVo vo = new LcForceDictVo();
            BeanUtil.copyProperties(lcForceDict, vo);
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(LcForceReqVo reqVo) {
        // 部队编制新增
        LcForceOrganization lcForceOrganization = new LcForceOrganization();
        BeanUtil.copyProperties(reqVo, lcForceOrganization);
        lcForceOrganization.setForceId(UuidUtil.uuid());
        if (reqVo.getParentId() == null) {
            lcForceOrganization.setParentId(0L);
        }
        lcForceOrganizationMapper.insert(lcForceOrganization);

        // 人员实力新增
        LcForcePersonnel lcForcePersonnel = new LcForcePersonnel();
        BeanUtil.copyProperties(reqVo, lcForcePersonnel);
        if (StringUtils.isEmpty(lcForcePersonnel.getPersonnelCount())) {
            lcForcePersonnel.setPersonnelCount("0");
        }
        if (StringUtils.isEmpty(lcForcePersonnel.getCurrentlyCount())) {
            lcForcePersonnel.setCurrentlyCount("0");
        }
        if (StringUtils.isEmpty(lcForcePersonnel.getIntelligenceCount())) {
            lcForcePersonnel.setIntelligenceCount("0");
        }
        lcForcePersonnel.setId(UuidUtil.uuid());
        lcForcePersonnelMapper.insert(lcForcePersonnel);

        if (!CollectionUtils.isEmpty(reqVo.getEquipmentList())) {
            // 装备实力新增
            List<LcForceReqVo.LcForceEquipmentAddVo> equipmentList = reqVo.getEquipmentList();
            for (LcForceReqVo.LcForceEquipmentAddVo equipmentAddVo : equipmentList) {
                LcForceEquipment lcForceEquipment = new LcForceEquipment();
                BeanUtil.copyProperties(equipmentAddVo, lcForceEquipment);
                if (StringUtils.isEmpty(lcForceEquipment.getEquipmentCount())) {
                    lcForceEquipment.setEquipmentCount("0");
                }
                if (StringUtils.isEmpty(lcForceEquipment.getCurrentlyCount())) {
                    lcForceEquipment.setCurrentlyCount("0");
                }
                if (StringUtils.isEmpty(lcForceEquipment.getUsableCount())) {
                    lcForceEquipment.setUsableCount("0");
                }
                lcForceEquipment.setForceId(lcForceOrganization.getForceId());
                lcForceEquipment.setId(UuidUtil.uuid());
                lcForceEquipmentMapper.insert(lcForceEquipment);
            }
        }

        // 驻地信息新增
        LcForceLocationDTO forceLocationDTO = new LcForceLocationDTO();
        BeanUtil.copyProperties(reqVo, forceLocationDTO);
        forceLocationDTO.setId(UuidUtil.uuid());
        String lon = reqVo.getLon();
        String lat = reqVo.getLat();
        forceLocationDTO.setStationLocation(transformDataLonAndLat(lon, lat));
        lcForceLocationMapper.insertLocation(forceLocationDTO);

        // 关系表新增
        LcForceRel lcForceRel = new LcForceRel();
        lcForceRel.setId(UuidUtil.uuid());
        lcForceRel.setForceId(lcForceOrganization.getForceId());
        lcForceRel.setLocationId(forceLocationDTO.getId());
        lcForceRel.setPersonnelId(lcForcePersonnel.getId());
        lcForceRelMapper.insert(lcForceRel);
        return lcForceRel.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(LcForceReqVo reqVo) {
        LcForceOrganization lcForceOrganization = new LcForceOrganization();
        LcForcePersonnel lcForcePersonnel = new LcForcePersonnel();
        LcForceLocationDTO lcForceLocationDTO = new LcForceLocationDTO();
        for (LcForceReqVo.LcForceEquipmentAddVo lcForceEquipmentAddVo : reqVo.getEquipmentList()) {
            LcForceEquipment lcForceEquipment = new LcForceEquipment();
            BeanUtil.copyProperties(lcForceEquipmentAddVo, lcForceEquipment);
            lcForceEquipment.setForceId(reqVo.getForceId());
            if (lcForceEquipmentAddVo.getEquipmentId() == null) {
                lcForceEquipment.setId(UuidUtil.uuid());
                lcForceEquipmentMapper.insert(lcForceEquipment);
            } else {
                lcForceEquipment.setId(lcForceEquipmentAddVo.getEquipmentId());
                if (StringUtils.isEmpty(lcForceEquipment.getEquipmentCount())) {
                    lcForceEquipment.setEquipmentCount("0");
                }
                if (StringUtils.isEmpty(lcForceEquipment.getCurrentlyCount())) {
                    lcForceEquipment.setCurrentlyCount("0");
                }
                if (StringUtils.isEmpty(lcForceEquipment.getUsableCount())) {
                    lcForceEquipment.setUsableCount("0");
                }
                lcForceEquipmentMapper.update(lcForceEquipment, new LambdaQueryWrapper<LcForceEquipment>()
                        .eq(LcForceEquipment::getId, lcForceEquipment.getId()));
            }
        }

        BeanUtil.copyProperties(reqVo, lcForceOrganization);
        BeanUtil.copyProperties(reqVo, lcForcePersonnel);
        BeanUtil.copyProperties(reqVo, lcForceLocationDTO);
        lcForcePersonnel.setId(reqVo.getPersonnelId());
        lcForceLocationDTO.setId(reqVo.getLocationId());
        String lon = reqVo.getLon();
        String lat = reqVo.getLat();
        lcForceLocationDTO.setStationLocation(transformDataLonAndLat(lon, lat));
        lcForceLocationMapper.updateLocation(lcForceLocationDTO);
        if (StringUtils.isEmpty(lcForcePersonnel.getCurrentlyCount())) {
            lcForcePersonnel.setCurrentlyCount("0");
        }
        if (StringUtils.isEmpty(lcForcePersonnel.getIntelligenceCount())) {
            lcForcePersonnel.setIntelligenceCount("0");
        }
        if (StringUtils.isEmpty(lcForcePersonnel.getPersonnelCount())) {
            lcForcePersonnel.setPersonnelCount("0");
        }
        lcForcePersonnelMapper.update(lcForcePersonnel, new LambdaQueryWrapper<LcForcePersonnel>()
                .eq(LcForcePersonnel::getId, lcForcePersonnel.getId()));
        lcForceOrganizationMapper.update(lcForceOrganization, new LambdaQueryWrapper<LcForceOrganization>()
                .eq(LcForceOrganization::getForceId, lcForceOrganization.getForceId()));
    }

    @Override
    public List<TreeUtil.Node<LcForceOrgVo>> listTree(LcForceSearchVo searchVo) {
        List<TreeUtil.Node<LcForceOrgVo>> tree = null;
//        // 检索数据
//        List<LcForceOrganization> forceOrgByFilter = lcForceOrganizationMapper.getForceOrgByFilter(
//                !CollectionUtils.isEmpty(reqVo.getForceArmsList()) ? getDictCodeListByFilter("ARMY_TYPE", reqVo.getForceArmsList()) : null,
//                !CollectionUtils.isEmpty(reqVo.getTheaterList()) ? getDictCodeListByFilter("THEATER", reqVo.getTheaterList()) : null,
//                !CollectionUtils.isEmpty(reqVo.getScoutTypeList()) ? getDictCodeListByFilter("MODULE_TYPE", reqVo.getScoutTypeList()) : null,
//                reqVo.getFlag()
//        ).stream().distinct().collect(Collectors.toList());

        List<LcForceOrgDTO> forceDataList;
        if (!CollectionUtils.isEmpty(searchVo.getLonAndLats())) {
            List<String> lonAndLatStrList = new ArrayList<>();
            for (LcForceSearchVo.LcForceLonAndLat lonAndLat : searchVo.getLonAndLats()) {
                String dataLonAndLat = transformDataLonAndLat(lonAndLat.getLon(), lonAndLat.getLat());
                lonAndLatStrList.add(dataLonAndLat);
            }
            // 根据区域经纬度查询部队数据
            forceDataList = lcForceOrganizationMapper.getForceOrgByLonAndLat(lonAndLatStrList);
        } else {
            List<String> fields = searchVo.getSearchList().stream().map(LcForceSearchVo.LcForceSearch::getField).collect(Collectors.toList());
            Map<String, String> startWithMap = startWithMap(fields);
            for (LcForceSearchVo.LcForceSearch lcForceSearch : searchVo.getSearchList()) {
                String startWith = startWithMap.get(lcForceSearch.getField());
                lcForceSearch.setStartWith(startWith);
            }
            // 检索数据
            forceDataList = lcForceOrganizationMapper.getForceOrgByFilter2(searchVo)
                    .stream().distinct().collect(Collectors.toList());
        }

        List<LcForceOrgVo> lcForceOrgVos = transformData(forceDataList);
        if (!CollectionUtils.isEmpty(lcForceOrgVos)) {
            tree = TreeUtil.listToTree(lcForceOrgVos, LcForceOrgVo::getForceId, LcForceOrgVo::getParentId);
        }
        if (StringUtils.isEmpty(searchVo.getKeyword())) {
            return tree;
        } else {
            // 内存处理搜索框模糊搜索
            List<TreeUtil.Node<LcForceOrgVo>> treeByKeyword = new ArrayList<>();
            if (!CollectionUtils.isEmpty(tree)) {
                for (TreeUtil.Node<LcForceOrgVo> nodeList : tree) {
                    TreeUtil.Node<LcForceOrgVo> matchingNodes = findMatchingNodes(nodeList, searchVo.getKeyword());
                    if (Objects.nonNull(matchingNodes)) {
                        treeByKeyword.add(matchingNodes);
                    }
                }
            }
            return treeByKeyword;
        }
    }

    @Override
    public List<LcForceEquipmentQueryVo> listEquipmentByForceId(Long forceId) {
        List<LcForceEquipment> lcForceEquipments = lcForceEquipmentMapper.selectList(new LambdaQueryWrapper<LcForceEquipment>()
                .eq(LcForceEquipment::getForceId, forceId));
        List<LcForceEquipmentQueryVo> voList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(lcForceEquipments)) {
            for (LcForceEquipment lcForceEquipment : lcForceEquipments) {
                LcForceEquipmentQueryVo lcForceEquipmentQueryVo = new LcForceEquipmentQueryVo();
                BeanUtil.copyProperties(lcForceEquipment, lcForceEquipmentQueryVo);
                LcForceModuleInfo lcForceModuleInfo = lcForceModuleInfoMapper.selectOne(new LambdaQueryWrapper<LcForceModuleInfo>()
                        .eq(LcForceModuleInfo::getModuleId, lcForceEquipment.getModuleId()));
                lcForceEquipmentQueryVo.setModuleName(lcForceModuleInfo.getModuleName());
                voList.add(lcForceEquipmentQueryVo);
            }
        }
        return voList;
    }

    @Override
    public LcForceResVo detail(Long relId) {
        LcForceRel lcForceRel = lcForceRelMapper.selectOne(new LambdaQueryWrapper<LcForceRel>().eq(LcForceRel::getId, relId));
        // 根据关系表部队编制id查询部队编制信息
        LcForceOrganization lcForceOrganization = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                .eq(LcForceOrganization::getForceId, lcForceRel.getForceId()));
        // 根据关系表驻地信息id查询驻地信息
        LcForceLocationDTO lcForceLocation = lcForceLocationMapper.getLocationByLocationId(lcForceRel.getLocationId());
        // 根据关系表人员实力id查询人员实力信息
        LcForcePersonnel lcForcePersonnel = lcForcePersonnelMapper.selectOne(new LambdaQueryWrapper<LcForcePersonnel>()
                .eq(LcForcePersonnel::getId, lcForceRel.getPersonnelId()));
        // 根据关系表装备实力id查询装备实力信息
        List<LcForceEquipment> forceEquipments = lcForceEquipmentMapper.selectList(new LambdaQueryWrapper<LcForceEquipment>()
                .eq(LcForceEquipment::getForceId, lcForceRel.getForceId()));

        LcForceResVo lcForceResVo = new LcForceResVo();
        BeanUtil.copyProperties(lcForceOrganization, lcForceResVo);
        BeanUtil.copyProperties(lcForceLocation, lcForceResVo);
        BeanUtil.copyProperties(lcForcePersonnel, lcForceResVo);
        lcForceResVo.setForceId(lcForceRel.getForceId());
        lcForceResVo.setLocationId(lcForceLocation.getId());
        lcForceResVo.setPersonnelId(lcForcePersonnel.getId());

        if (lcForceOrganization.getParentId() != 0L) {
            LcForceOrganization queryByParentName = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                    .eq(LcForceOrganization::getForceId, lcForceOrganization.getParentId()));
            if (Objects.nonNull(queryByParentName)) {
                lcForceResVo.setParentName(queryByParentName.getForceName());
            }
        }

        List<LcForceResVo.LcForceEquipmentAddVo> equipmentAddVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(forceEquipments)) {
            for (LcForceEquipment forceEquipment : forceEquipments) {
                LcForceResVo.LcForceEquipmentAddVo lcForceEquipmentAddVo = new LcForceResVo.LcForceEquipmentAddVo();
                BeanUtil.copyProperties(forceEquipment, lcForceEquipmentAddVo);
                lcForceEquipmentAddVo.setEquipmentId(forceEquipment.getId());
                LcForceModuleInfo lcForceModuleInfo = lcForceModuleInfoMapper.selectOne(new LambdaQueryWrapper<LcForceModuleInfo>()
                        .eq(LcForceModuleInfo::getModuleId, forceEquipment.getModuleId()));
                if (Objects.nonNull(lcForceModuleInfo)) {
                    lcForceEquipmentAddVo.setModuleName(lcForceModuleInfo.getModuleName());
                }
                equipmentAddVoList.add(lcForceEquipmentAddVo);
            }
        }
        lcForceResVo.setEquipmentList(equipmentAddVoList);
        return lcForceResVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long relId) {
        LcForceRel lcForceRel = lcForceRelMapper.selectOne(new LambdaQueryWrapper<LcForceRel>().eq(LcForceRel::getId, relId));

        List<LcForceOrganization> list = new ArrayList<>();
        LcForceOrganization lcForceOrganization = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>().eq(LcForceOrganization::getForceId, lcForceRel.getForceId()));
        list.add(lcForceOrganization);
        // 递归找到子集
        getOrgNext(lcForceOrganization, list);
        for (LcForceOrganization forceOrganization : list) {
            List<LcForceRel> lcForceRels = lcForceRelMapper.selectList(new LambdaQueryWrapper<LcForceRel>().eq(LcForceRel::getForceId, forceOrganization.getForceId()));
            for (LcForceRel forceRel : lcForceRels) {
                lcForcePersonnelMapper.delete(new LambdaQueryWrapper<LcForcePersonnel>().eq(LcForcePersonnel::getId, forceRel.getPersonnelId()));
                lcForceLocationMapper.delete(new LambdaQueryWrapper<LcForceLocation>().eq(LcForceLocation::getId, forceRel.getLocationId()));
                lcForceEquipmentMapper.delete(new LambdaQueryWrapper<LcForceEquipment>().eq(LcForceEquipment::getForceId, forceRel.getForceId()));
                lcForceRelMapper.delete(new LambdaQueryWrapper<LcForceRel>().eq(LcForceRel::getId, forceRel.getId()));
            }
            lcForceOrganizationMapper.delete(new LambdaQueryWrapper<LcForceOrganization>().eq(LcForceOrganization::getForceId, forceOrganization.getForceId()));
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addModuleInfo(LcForceModelInfoVo reqVo) {
        List<LcForceModuleInfo> lcForceModuleInfos = lcForceModuleInfoMapper.selectList(new LambdaQueryWrapper<>());
        List<String> moduleNames = lcForceModuleInfos.stream().map(LcForceModuleInfo::getModuleName).collect(Collectors.toList());
        if (moduleNames.contains(reqVo.getModuleName())) {
            throw new ServiceException("名称重复，请检查");
        }

        // 新增装备模型
        LcForceModuleInfo lcForceModuleInfo = new LcForceModuleInfo();

        ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>().eq(ParaModule::getModule, reqVo.getModuleName())
                .eq(ParaModule::getIsDeleted, 2));
        Long moduleId;
        if (Objects.nonNull(paraModule)) {
            // 更新数据
            moduleId = paraModule.getId();
        } else {
            ParaModuleAddForm addForm = new ParaModuleAddForm();
            List<ModelLibrary> modelLibraries = modelLibraryMapper.selectList(new LambdaQueryWrapper<>());
            addForm.setLibraryId(modelLibraries.get(modelLibraries.size() - 1).getId());
            addForm.setModule(reqVo.getModuleName());
            addForm.setState(reqVo.getCountry());
            addForm.setType(1);
            addForm.setModelClassification(checkPlatFormType(reqVo.getScoutType()));
            // 新增模型库
            moduleId = paraModuleService.addPara(addForm, LoginUtil.currentUserId());
        }

        // 新增机动能力
        LcForceMobility lcForceMobility = new LcForceMobility();
        // 赋值
        BeanUtil.copyProperties(reqVo, lcForceModuleInfo);
        lcForceModuleInfo.setModuleId(moduleId);
        BeanUtil.copyProperties(reqVo, lcForceMobility);
        // 机动能力Id
        lcForceMobility.setId(UuidUtil.uuid());
        lcForceMobility.setModuleId(moduleId);
        // 轨道六根树参数暴露
        lcForceMobility.setSemiMajorAxis(reqVo.getSemi_major_axis());
        lcForceMobility.setEccentricity(reqVo.getEccentricity());
        lcForceMobility.setInclination(reqVo.getInclination());
        lcForceMobility.setRaan(reqVo.getRaan());
        lcForceMobility.setArgumentOfPeriapsis(reqVo.getArgument_of_periapsis());
        lcForceMobility.setMeanAnomaly(reqVo.getMean_anomaly());
//        // 新增载荷
//        List<LcForcePayloadListVo> payloadCapacityList = reqVo.getPayloadCapacityList();
//        for (LcForcePayloadListVo lcForcePayloadListVo : payloadCapacityList) {
//            addPayload(lcForcePayloadListVo);
//        }

        lcForceModuleInfoMapper.insert(lcForceModuleInfo);
        lcForceMobilityMapper.insert(lcForceMobility);
        return lcForceModuleInfo.getModuleId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updateModuleInfo(LcForceModelInfoVo reqVo) {
        // 修改装备模型
        LcForceModuleInfo lcForceModuleInfo = new LcForceModuleInfo();
        // 修改机动能力
        LcForceMobility lcForceMobility = new LcForceMobility();
        // 赋值
        BeanUtil.copyProperties(reqVo, lcForceModuleInfo);
        BeanUtil.copyProperties(reqVo, lcForceMobility);

        lcForceModuleInfoMapper.update(lcForceModuleInfo, new LambdaQueryWrapper<LcForceModuleInfo>()
                .eq(LcForceModuleInfo::getModuleId, lcForceModuleInfo.getModuleId()));

        // 轨道六根树参数暴露
        lcForceMobility.setSemiMajorAxis(reqVo.getSemi_major_axis());
        lcForceMobility.setEccentricity(reqVo.getEccentricity());
        lcForceMobility.setInclination(reqVo.getInclination());
        lcForceMobility.setRaan(reqVo.getRaan());
        lcForceMobility.setArgumentOfPeriapsis(reqVo.getArgument_of_periapsis());
        lcForceMobility.setMeanAnomaly(reqVo.getMean_anomaly());
        lcForceMobilityMapper.update(lcForceMobility, new LambdaQueryWrapper<LcForceMobility>()
                .eq(LcForceMobility::getModuleId, lcForceModuleInfo.getModuleId()));

        List<LcForceExpandListVo> infoList = reqVo.getExpandList().stream().filter(x -> x.getOperationName().equals(BASE_INFO)).collect(Collectors.toList());
        List<LcForceExpandListVo> mobilityList = reqVo.getExpandList().stream().filter(x -> x.getOperationName().equals(MOBILITY)).collect(Collectors.toList());

        // 扩展模型信息基本信息字段数据
        if (!CollectionUtils.isEmpty(infoList)) {
            initExpandParams(infoList, lcForceModuleInfo.getModuleId());
        }
        // 扩展机动能力参数字段数据
        if (!CollectionUtils.isEmpty(mobilityList)) {
            initExpandParams(mobilityList, lcForceMobility.getId());
        }
        // 修改载荷
        List<LcForcePayloadListVo> payloadCapacityList = reqVo.getPayloadCapacityList();
        if (!CollectionUtils.isEmpty(payloadCapacityList)) {
            for (LcForcePayloadListVo lcForcePayloadListVo : payloadCapacityList) {
                lcForcePayloadListVo.setModuleId(reqVo.getModuleId());
                updatePayload(lcForcePayloadListVo);
            }
        }
        return lcForceModuleInfo.getModuleId();
    }

    @Override
    public List<LcForceModelHandleVo> getModuleInfo(String moduleName) {
        List<LcForceModelInfoVo> vos = new ArrayList<>();
        List<LcForceModuleInfo> lcForceModuleInfos = lcForceModuleInfoMapper.selectList(new LambdaQueryWrapper<LcForceModuleInfo>()
                .like(!StringUtils.isEmpty(moduleName), LcForceModuleInfo::getModuleName, moduleName));
        if (!CollectionUtils.isEmpty(lcForceModuleInfos)) {
            for (LcForceModuleInfo lcForceModuleInfo : lcForceModuleInfos) {
                // 查询机动能力信息
                LcForceMobility lcForceMobility = lcForceMobilityMapper.selectOne(new LambdaQueryWrapper<LcForceMobility>()
                        .eq(LcForceMobility::getModuleId, lcForceModuleInfo.getModuleId()));

                LcForceModelInfoVo lcForceModelInfoVo = new LcForceModelInfoVo();
                BeanUtil.copyProperties(lcForceModuleInfo, lcForceModelInfoVo);
                if (Objects.nonNull(lcForceMobility)) {
                    BeanUtil.copyProperties(lcForceMobility, lcForceModelInfoVo);
                    // 轨道六根树参数暴露
                    lcForceModelInfoVo.setSemi_major_axis(lcForceMobility.getSemiMajorAxis());
                    lcForceModelInfoVo.setEccentricity(lcForceMobility.getEccentricity());
                    lcForceModelInfoVo.setInclination(lcForceMobility.getInclination());
                    lcForceModelInfoVo.setRaan(lcForceMobility.getRaan());
                    lcForceModelInfoVo.setArgument_of_periapsis(lcForceMobility.getArgumentOfPeriapsis());
                    lcForceModelInfoVo.setMean_anomaly(lcForceMobility.getMeanAnomaly());
                }

                // 查询基本信息扩展表
                List<LcForceExpandListVo> expandListVos = new ArrayList<>();
                List<LcForceExpandListVo> expandParams = getExpandParams(lcForceModuleInfo.getModuleId(), BASE_INFO);
                List<LcForceExpandListVo> expandParams1 = getExpandParams(lcForceMobility.getId(), MOBILITY);
                expandListVos.addAll(expandParams);
                expandListVos.addAll(expandParams1);
                lcForceModelInfoVo.setExpandList(expandListVos);

                // 载荷相关
                getPayLoadInfo(lcForceModuleInfo.getModuleId(), lcForceModelInfoVo);

                vos.add(lcForceModelInfoVo);
            }
        }
        List<LcForceModelHandleVo> result = new ArrayList<>();
        List<String> typeList = getScoutType(vos);
        for (String type : typeList) {
            List<LcForceModelInfoVo> filterList = new ArrayList<>();
            for (LcForceModelInfoVo vo : vos) {
                if (Objects.nonNull(vo)) {
                    if (vo.getScoutType().equals(type)) {
                        filterList.add(vo);
                    }
                }
            }
            LcForceModelHandleVo handleVo = new LcForceModelHandleVo();
            handleVo.setScoutType(type);
            LcForceDict lcForceDict = lcForceDictMapper.selectOne(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "MODULE_TYPE")
                    .eq(LcForceDict::getDictCode, type));
            handleVo.setScoutName(lcForceDict.getDictDesc());
            handleVo.setModelInfoList(filterList);
            result.add(handleVo);
        }
        return result;
    }

    private List<String> getScoutType(List<LcForceModelInfoVo> lcForceModuleInfos){
        return lcForceModuleInfos.stream().map(LcForceModelInfoVo::getScoutType).distinct().collect(Collectors.toList());
    }

    @Override
    public void deleteModuleInfo(Long moduleId) {
        // 删除载荷信息
        List<LcForcePayloadMounting> mountingList = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<LcForcePayloadMounting>()
                .eq(LcForcePayloadMounting::getModuleId, moduleId));
        if (!CollectionUtils.isEmpty(mountingList)) {
            for (LcForcePayloadMounting lcForcePayloadMounting : mountingList) {
                deletePayload(lcForcePayloadMounting.getId(), null);
            }
        }
        // 删除机动能力信息
        lcForceMobilityMapper.delete(new LambdaQueryWrapper<LcForceMobility>().eq(LcForceMobility::getModuleId, moduleId));
        // 删除
        lcForceModuleInfoMapper.delete(new LambdaQueryWrapper<LcForceModuleInfo>().eq(LcForceModuleInfo::getModuleId, moduleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPayload(LcForcePayloadListVo reqVo) {
        LcForcePayloadMounting lcForcePayloadMounting = new LcForcePayloadMounting();
        BeanUtil.copyProperties(reqVo, lcForcePayloadMounting);
        lcForcePayloadMounting.setId(UuidUtil.uuid());
        if (!CollectionUtils.isEmpty(reqVo.getPayloadList())) {
            for (LcForcePayloadListVo.PayloadCapacity payloadCapacity : reqVo.getPayloadList()) {
                LcForcePayloadCapacity lcForcePayloadCapacity = new LcForcePayloadCapacity();
                LcForceCondition lcForceCondition = new LcForceCondition();

                BeanUtil.copyProperties(reqVo, lcForceCondition);
                BeanUtil.copyProperties(payloadCapacity, lcForceCondition);
                BeanUtil.copyProperties(reqVo, lcForcePayloadCapacity);
                BeanUtil.copyProperties(payloadCapacity, lcForcePayloadCapacity);

                lcForcePayloadCapacity.setId(UuidUtil.uuid());
                lcForceCondition.setId(UuidUtil.uuid());
                lcForceCondition.setPayloadCapacityId(lcForcePayloadCapacity.getId());
                lcForceCondition.setPayloadMountedId(lcForcePayloadMounting.getId());
                lcForceConditionMapper.insert(lcForceCondition);
                lcForcePayloadCapacityMapper.insert(lcForcePayloadCapacity);
            }
        }
        lcForcePayloadMountingMapper.insert(lcForcePayloadMounting);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayload(LcForcePayloadListVo reqVo) {
        // 最外层 载荷能力新增和修改
        LcForcePayloadCapacity capacityNew = new LcForcePayloadCapacity();
        BeanUtil.copyProperties(reqVo, capacityNew);
        boolean pFlag = reqVo.getPayloadCapacityId() == null;
        capacityNew.setId(pFlag ? UuidUtil.uuid() : reqVo.getPayloadCapacityId());
        capacityNew.setPayloadMountingType(null);
        if (pFlag) {
            lcForcePayloadCapacityMapper.insert(capacityNew);
        } else {
            lcForcePayloadCapacityMapper.update(capacityNew, new LambdaQueryWrapper<LcForcePayloadCapacity>()
                    .eq(LcForcePayloadCapacity::getId, reqVo.getPayloadCapacityId()));
        }

        // 扩展载荷能力基本参数字段数据
        initExpandParams(reqVo.getExpandList(), capacityNew.getId());

        LcForcePayloadMounting lcForcePayloadMounting = new LcForcePayloadMounting();
        boolean mFlag = reqVo.getPayloadMountingId() == null;
        lcForcePayloadMounting.setId(mFlag ? UuidUtil.uuid() : reqVo.getPayloadMountingId());

        // 条件新增和修改
        LcForceCondition lcForceCondition = new LcForceCondition();
        BeanUtil.copyProperties(reqVo, lcForceCondition);
        lcForceCondition.setPayloadMountedId(lcForcePayloadMounting.getId());
        lcForceCondition.setPayloadCapacityId(capacityNew.getId());
        boolean cFlag = reqVo.getConditionId() == null;
        lcForceCondition.setId(cFlag ? UuidUtil.uuid() : reqVo.getConditionId());
        if (cFlag) {
            lcForceConditionMapper.insert(lcForceCondition);
        } else {
            lcForceConditionMapper.update(lcForceCondition, new LambdaQueryWrapper<LcForceCondition>()
                    .eq(LcForceCondition::getId, reqVo.getConditionId()));
        }

        // 挂载新增和修改
        BeanUtil.copyProperties(reqVo, lcForcePayloadMounting);
        lcForcePayloadMounting.setConditionId(lcForceCondition.getId());
        if (mFlag) {
            lcForcePayloadMountingMapper.insert(lcForcePayloadMounting);
        } else {
            lcForcePayloadMountingMapper.update(lcForcePayloadMounting, new LambdaQueryWrapper<LcForcePayloadMounting>()
                    .eq(LcForcePayloadMounting::getId, lcForcePayloadMounting.getId()));
        }
        // 能力-条件
        for (LcForcePayloadListVo.PayloadCapacity payloadCapacity : reqVo.getPayloadList()) {
            // 能力新增修改
            LcForcePayloadCapacity capacityNew1 = new LcForcePayloadCapacity();
            BeanUtil.copyProperties(payloadCapacity, capacityNew1);
            capacityNew1.setPayloadMountingType(reqVo.getPayloadMountingType());
            boolean pFlag1 = payloadCapacity.getPayloadCapacityId() == null;
            capacityNew1.setId(pFlag1 ? UuidUtil.uuid() : payloadCapacity.getPayloadCapacityId());
            if (pFlag1) {
                lcForcePayloadCapacityMapper.insert(capacityNew1);
            } else {
                lcForcePayloadCapacityMapper.update(capacityNew1, new LambdaQueryWrapper<LcForcePayloadCapacity>()
                        .eq(LcForcePayloadCapacity::getId, payloadCapacity.getPayloadCapacityId()));
            }

            // 扩展载荷能力字段数据
            initExpandParams(payloadCapacity.getExpandList(), capacityNew1.getId());

            // 条件新增和修改
            LcForceCondition lcForceConditionNew = new LcForceCondition();
            BeanUtil.copyProperties(payloadCapacity, lcForceConditionNew);
            lcForceConditionNew.setPayloadMountedId(lcForcePayloadMounting.getId());
            lcForceConditionNew.setPayloadCapacityId(capacityNew1.getId());
            boolean cFlag1 = payloadCapacity.getConditionId() == null;
            lcForceConditionNew.setId(cFlag1 ? UuidUtil.uuid() : payloadCapacity.getConditionId());
            if (cFlag1) {
                lcForceConditionMapper.insert(lcForceConditionNew);
            } else {
                lcForceConditionMapper.update(lcForceConditionNew, new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getId, payloadCapacity.getConditionId()));
            }
        }
    }

    @Override
    public List<LcForcePayloadListVo> getPayload() {
        List<LcForcePayloadListVo> vos = new ArrayList<>();

        List<LcForcePayloadMounting> mountingList = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<>());
        if (!CollectionUtils.isEmpty(mountingList)) {
            for (LcForcePayloadMounting mounting : mountingList) {
                LcForcePayloadListVo vo = new LcForcePayloadListVo();

                Long mountingId = mounting.getId();
                // 查询载荷的条件和能力
                LcForceCondition lcForceConditionNew = lcForceConditionMapper.selectOne(new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getId, mounting.getConditionId()));

                BeanUtil.copyProperties(lcForceConditionNew, vo);

                LcForcePayloadCapacity capacity = lcForcePayloadCapacityMapper.selectOne(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                        .eq(LcForcePayloadCapacity::getId, lcForceConditionNew.getPayloadCapacityId()));

                BeanUtil.copyProperties(capacity, vo);
                BeanUtil.copyProperties(mounting, vo);

                // 获取能力list
                List<LcForcePayloadListVo.PayloadCapacity> payloadCapacityList = new ArrayList<>();
                List<LcForceCondition> lcForceConditions = lcForceConditionMapper.selectList(new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getPayloadMountedId, mountingId));
                if (!CollectionUtils.isEmpty(lcForceConditions)) {
                    for (LcForceCondition lcForceCondition : lcForceConditions) {
                        List<LcForcePayloadCapacity> capacityList = lcForcePayloadCapacityMapper.selectList(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                                .eq(LcForcePayloadCapacity::getId, lcForceCondition.getPayloadCapacityId())
                                .eq(LcForcePayloadCapacity::getPayloadMountingType, mounting.getPayloadMountingType()));

                        for (LcForcePayloadCapacity lcForcePayloadCapacity : capacityList) {
                            LcForcePayloadListVo.PayloadCapacity payloadCapacity = new LcForcePayloadListVo.PayloadCapacity();
                            BeanUtil.copyProperties(lcForcePayloadCapacity, payloadCapacity);
                            BeanUtil.copyProperties(lcForceCondition, payloadCapacity);
                            payloadCapacity.setConditionId(lcForceCondition.getId());
                            payloadCapacity.setPayloadCapacityId(lcForcePayloadCapacity.getId());
                            payloadCapacityList.add(payloadCapacity);
                        }
                    }
                }
                vo.setPayloadMountingId(mountingId);
                vo.setPayloadList(payloadCapacityList);
                vos.add(vo);
            }
        }
        return vos;
    }

    @Override
    public void deletePayload(Long payloadMountingId, Long conditionId) {
        if (payloadMountingId != null) {
            List<LcForceCondition> lcForceConditions = lcForceConditionMapper.selectList(new LambdaQueryWrapper<LcForceCondition>()
                    .eq(LcForceCondition::getPayloadMountedId, payloadMountingId));
            if (!CollectionUtils.isEmpty(lcForceConditions)) {
                for (LcForceCondition lcForceCondition : lcForceConditions) {
                    // 删除应用条件和载荷能力
                    deleteConditionPayload(lcForceCondition);
                }
            }
            lcForcePayloadMountingMapper.delete(new LambdaQueryWrapper<LcForcePayloadMounting>()
                    .eq(LcForcePayloadMounting::getId, payloadMountingId));
        }
        if (conditionId != null) {
            LcForceCondition lcForceCondition = lcForceConditionMapper.selectOne(new LambdaQueryWrapper<LcForceCondition>()
                    .eq(LcForceCondition::getId, conditionId));
            // 删除应用条件和载荷能力
            deleteConditionPayload(lcForceCondition);
        }
    }

    @Override
    public Map<String, Map<String, LcForceCountVo>> count(LcForceOrgReqVo reqVo) {
        Map<String, Map<String, LcForceCountVo>> resultMap = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(reqVo.getTheaterList())) {
            List<LcForceDict> theaterList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "THEATER"));
            Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
            for (LcForceDict theaterData : theaterList) {
                LcForceCountVo perVo = sumPerByTheater(theaterData.getDictCode());
                countMap.put(theaterData.getDictDesc(), perVo);
                resultMap.put("PersonnelTheater", countMap);
            }
            Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
            for (LcForceDict theaterData : theaterList) {
                LcForceCountVo eqiVo = sumEquByTheater(theaterData.getDictCode());
                countMap1.put(theaterData.getDictDesc(), eqiVo);
                resultMap.put("EquipmentTheater", countMap1);
            }
        } else {
            List<LcForceDict> LcForceDictList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "THEATER")
                    .in(LcForceDict::getDictDesc, reqVo.getTheaterList()));

            for (LcForceDict lcForceDict : LcForceDictList) {
                LcForceCountVo perVo = sumPerByTheater(lcForceDict.getDictCode());
                LcForceCountVo eqiVo = sumEquByTheater(lcForceDict.getDictCode());
                Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
                countMap.put(lcForceDict.getDictDesc(), perVo);
                resultMap.put("PersonnelTheater", countMap);
                Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
                countMap1.put(lcForceDict.getDictDesc(), eqiVo);
                resultMap.put("EquipmentTheater", countMap1);
            }

        }
        if (CollectionUtils.isEmpty(reqVo.getForceArmsList())) {
            List<LcForceDict> armyTypeList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "ARMY_TYPE"));
            Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
            for (LcForceDict armyTypeData : armyTypeList) {
                LcForceCountVo perVo = sumPerByForceArms(armyTypeData.getDictCode());
                countMap.put(armyTypeData.getDictDesc(), perVo);
                resultMap.put("PersonnelArmyType", countMap);
            }
            Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
            for (LcForceDict armyTypeData : armyTypeList) {
                LcForceCountVo eqiVo = sumEquByForceArms(armyTypeData.getDictCode());
                countMap1.put(armyTypeData.getDictDesc(), eqiVo);
                resultMap.put("EquipmentArmyType", countMap1);
            }
        } else {
            List<LcForceDict> LcForceDictList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "ARMY_TYPE")
                    .in(LcForceDict::getDictDesc, reqVo.getForceArmsList()));

            for (LcForceDict lcForceDict : LcForceDictList) {
                LcForceCountVo perVo = sumPerByForceArms(lcForceDict.getDictCode());
                LcForceCountVo eqiVo = sumEquByForceArms(lcForceDict.getDictCode());
                Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
                countMap.put(lcForceDict.getDictDesc(), perVo);
                resultMap.put("PersonnelArmyType", countMap);
                Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
                countMap1.put(lcForceDict.getDictDesc(), eqiVo);
                resultMap.put("EquipmentArmyType", countMap1);
            }
        }
        if (CollectionUtils.isEmpty(reqVo.getForceLevelList())) {
            List<LcForceDict> forceLevelList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "ARMY_LEVEL"));
            Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
            for (LcForceDict forceLevelData : forceLevelList) {
                LcForceCountVo perVo = sumPerByForceLevel(forceLevelData.getDictCode());
                countMap.put(forceLevelData.getDictDesc(), perVo);
                resultMap.put("PersonnelForceLevel", countMap);
            }
            Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
            for (LcForceDict forceLevelData : forceLevelList) {
                LcForceCountVo eqiVo = sumEquByForceLevel(forceLevelData.getDictCode());
                countMap1.put(forceLevelData.getDictDesc(), eqiVo);
                resultMap.put("EquipmentForceLevel", countMap1);
            }
        } else {
            List<LcForceDict> LcForceDictList = lcForceDictMapper.selectList(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, "ARMY_LEVEL")
                    .in(LcForceDict::getDictDesc, reqVo.getForceLevelList()));

            for (LcForceDict lcForceDict : LcForceDictList) {
                LcForceCountVo perVo = sumPerByForceLevel(lcForceDict.getDictCode());
                LcForceCountVo eqiVo = sumEquByForceLevel(lcForceDict.getDictCode());
                Map<String, LcForceCountVo> countMap = new LinkedHashMap<>();
                countMap.put(lcForceDict.getDictDesc(), perVo);
                resultMap.put("PersonnelForceLevel", countMap);
                Map<String, LcForceCountVo> countMap1 = new LinkedHashMap<>();
                countMap1.put(lcForceDict.getDictDesc(), eqiVo);
                resultMap.put("EquipmentForceLevel", countMap1);
            }
        }
        return resultMap;
    }

    @SneakyThrows
    @Override
    public void exportExcel(HttpServletResponse response) {
        // 查询
        List<LcForceOrganization> lcForceOrganizations = lcForceOrganizationMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForceRel> lcForceRels = lcForceRelMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForcePersonnel> lcForcePersonnels = lcForcePersonnelMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForceEquipment> equipmentList = lcForceEquipmentMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForceLocationDTO> locationList = lcForceLocationMapper.getLocationList();
        List<LcForceModuleInfo> lcForceModuleInfos = lcForceModuleInfoMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForceMobility> lcForceMobilities = lcForceMobilityMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForcePayloadMounting> mountingList = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForceCondition> lcForceConditions = lcForceConditionMapper.selectList(new LambdaQueryWrapper<>());
        List<LcForcePayloadCapacity> capacityList = lcForcePayloadCapacityMapper.selectList(new LambdaQueryWrapper<>());
        // 目标类
        List<LcForceOrganizationReport> lcForceOrganizationReports = new ArrayList<>();
        List<LcForceRelReport> lcForceRelReports = new ArrayList<>();
        List<LcForcePersonnelReport> lcForcePersonnelReports = new ArrayList<>();
        List<LcForceEquipmentReport> lcForceEquipmentReports = new ArrayList<>();
        List<LcForceLocationReport> lcForceLocationReports = new ArrayList<>();
        List<LcForceModuleInfoReport> lcForceModuleInfoReports = new ArrayList<>();
        List<LcForceMobilityReport> lcForceMobilityReports = new ArrayList<>();
        List<LcForcePayloadMountingReport> lcForcePayloadMountingReports = new ArrayList<>();
        List<LcForceConditionReport> lcForceConditionReports = new ArrayList<>();
        List<LcForcePayloadCapacityReport> lcForcePayloadCapacityReports = new ArrayList<>();
        // 赋值
        BeanMainUtil.copyPropertiesList(lcForceOrganizations, lcForceOrganizationReports, LcForceOrganizationReport::new);
        BeanMainUtil.copyPropertiesList(lcForceRels, lcForceRelReports, LcForceRelReport::new);
        BeanMainUtil.copyPropertiesList(lcForcePersonnels, lcForcePersonnelReports, LcForcePersonnelReport::new);
        BeanMainUtil.copyPropertiesList(equipmentList, lcForceEquipmentReports, LcForceEquipmentReport::new);
        BeanMainUtil.copyPropertiesList(locationList, lcForceLocationReports, LcForceLocationReport::new);
        BeanMainUtil.copyPropertiesList(lcForceModuleInfos, lcForceModuleInfoReports, LcForceModuleInfoReport::new);
        BeanMainUtil.copyPropertiesList(lcForceMobilities, lcForceMobilityReports, LcForceMobilityReport::new);
        BeanMainUtil.copyPropertiesList(mountingList, lcForcePayloadMountingReports, LcForcePayloadMountingReport::new);
        BeanMainUtil.copyPropertiesList(lcForceConditions, lcForceConditionReports, LcForceConditionReport::new);
        BeanMainUtil.copyPropertiesList(capacityList, lcForcePayloadCapacityReports, LcForcePayloadCapacityReport::new);
        // 生成文件
        String fileName = "strength_statistics_template";
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment;filename= " + fileName + UuidUtil.uuid() + ".xlsx");
        ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();
        // 维护sheet表格
        WriteSheet writeSheet = EasyExcel.writerSheet("部队编成").head(LcForceOrganizationReport.class).build();
        excelWriter.write(lcForceOrganizationReports, writeSheet);
        WriteSheet writeSheet1 = EasyExcel.writerSheet("部队力量关系").head(LcForceRelReport.class).build();
        excelWriter.write(lcForceRelReports, writeSheet1);
        WriteSheet writeSheet2 = EasyExcel.writerSheet("人员编制").head(LcForcePersonnelReport.class).build();
        excelWriter.write(lcForcePersonnelReports, writeSheet2);
        WriteSheet writeSheet3 = EasyExcel.writerSheet("装备编制").head(LcForceEquipmentReport.class).build();
        excelWriter.write(lcForceEquipmentReports, writeSheet3);
        WriteSheet writeSheet4 = EasyExcel.writerSheet("驻地信息").head(LcForceLocationReport.class).build();
        excelWriter.write(lcForceLocationReports, writeSheet4);
        WriteSheet writeSheet5 = EasyExcel.writerSheet("模型装备信息").head(LcForceModuleInfoReport.class).build();
        excelWriter.write(lcForceModuleInfoReports, writeSheet5);
        WriteSheet writeSheet6 = EasyExcel.writerSheet("机动能力").head(LcForceMobilityReport.class).build();
        excelWriter.write(lcForceMobilityReports, writeSheet6);
        WriteSheet writeSheet7 = EasyExcel.writerSheet("载荷挂载").head(LcForcePayloadMountingReport.class).build();
        excelWriter.write(lcForcePayloadMountingReports, writeSheet7);
        WriteSheet writeSheet8 = EasyExcel.writerSheet("应用条件").head(LcForceConditionReport.class).build();
        excelWriter.write(lcForceConditionReports, writeSheet8);
        WriteSheet writeSheet9 = EasyExcel.writerSheet("载荷能力").head(LcForcePayloadCapacityReport.class).build();
        excelWriter.write(lcForcePayloadCapacityReports, writeSheet9);
        excelWriter.finish();
        excelWriter.close();
    }

    @SneakyThrows
    @Override
    public void importExcel(MultipartFile file) {
        // 解析excel
        List<LcForceOrganizationImport> lcForceOrganizationImports = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, LcForceOrganizationImport.class);
        List<LcForceRelImport> lcForceRelImports = ExcelUtil.importExcelToObject(file.getInputStream(), 1, 1, LcForceRelImport.class);
        List<LcForcePersonnelImport> lcForcePersonnelImports = ExcelUtil.importExcelToObject(file.getInputStream(), 2, 1, LcForcePersonnelImport.class);
        List<LcForceEquipmentImport> lcForceEquipmentImports = ExcelUtil.importExcelToObject(file.getInputStream(), 3, 1, LcForceEquipmentImport.class);
        List<LcForceLocationImport> lcForceLocationImports = ExcelUtil.importExcelToObject(file.getInputStream(), 4, 1, LcForceLocationImport.class);
        List<LcForceModuleInfoImport> lcForceModuleInfoImports = ExcelUtil.importExcelToObject(file.getInputStream(), 5, 1, LcForceModuleInfoImport.class);
        List<LcForceMobilityImport> lcForceMobilityImports = ExcelUtil.importExcelToObject(file.getInputStream(), 6, 1, LcForceMobilityImport.class);
        List<LcForcePayloadMountingImport> lcForcePayloadMountingImports = ExcelUtil.importExcelToObject(file.getInputStream(), 7, 1, LcForcePayloadMountingImport.class);
        List<LcForceConditionImport> lcForceConditionImports = ExcelUtil.importExcelToObject(file.getInputStream(), 8, 1, LcForceConditionImport.class);
        List<LcForcePayloadCapacityImport> lcForcePayloadCapacityImports = ExcelUtil.importExcelToObject(file.getInputStream(), 9, 1, LcForcePayloadCapacityImport.class);
        // 目标类
        List<LcForceOrganization> lcForceOrganizations = new ArrayList<>();
        List<LcForceRel> lcForceRels = new ArrayList<>();
        List<LcForcePersonnel> lcForcePersonnels = new ArrayList<>();
        List<LcForceEquipment> lcForceEquipments = new ArrayList<>();
        List<LcForceLocationDTO> lcForceLocationDTOS = new ArrayList<>();
        List<LcForceModuleInfo> lcForceModuleInfos = new ArrayList<>();
        List<LcForceMobility> lcForceMobilities = new ArrayList<>();
        List<LcForcePayloadMounting> lcForcePayloadMountings = new ArrayList<>();
        List<LcForceCondition> lcForceConditions = new ArrayList<>();
        List<LcForcePayloadCapacity> lcForcePayloadCapacities = new ArrayList<>();
        // 赋值
        BeanMainUtil.copyPropertiesList(lcForceOrganizationImports, lcForceOrganizations, LcForceOrganization::new);
        BeanMainUtil.copyPropertiesList(lcForceRelImports, lcForceRels, LcForceRel::new);
        BeanMainUtil.copyPropertiesList(lcForcePersonnelImports, lcForcePersonnels, LcForcePersonnel::new);
        BeanMainUtil.copyPropertiesList(lcForceEquipmentImports, lcForceEquipments, LcForceEquipment::new);
        for (LcForceLocationImport lcForceLocationImport : lcForceLocationImports) {
            LcForceLocationDTO lcForceLocationDTO = new LcForceLocationDTO();
            BeanUtil.copyProperties(lcForceLocationImport, lcForceLocationDTO);
            String location = transformDataLonAndLat(lcForceLocationImport.getLon(), lcForceLocationImport.getLat());
            lcForceLocationDTO.setStationLocation(location);
            lcForceLocationDTOS.add(lcForceLocationDTO);
        }
        BeanMainUtil.copyPropertiesList(lcForceModuleInfoImports, lcForceModuleInfos, LcForceModuleInfo::new);
        BeanMainUtil.copyPropertiesList(lcForceMobilityImports, lcForceMobilities, LcForceMobility::new);
        BeanMainUtil.copyPropertiesList(lcForcePayloadMountingImports, lcForcePayloadMountings, LcForcePayloadMounting::new);
        BeanMainUtil.copyPropertiesList(lcForceConditionImports, lcForceConditions, LcForceCondition::new);
        BeanMainUtil.copyPropertiesList(lcForcePayloadCapacityImports, lcForcePayloadCapacities, LcForcePayloadCapacity::new);
        // 入库
        for (LcForceOrganization lcForceOrganization : lcForceOrganizations) {
            LcForceOrganization lcForceOrganization1 = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                    .eq(LcForceOrganization::getForceId, lcForceOrganization.getForceId()));
            if (Objects.isNull(lcForceOrganization1)) {
                lcForceOrganizationMapper.insert(lcForceOrganization);
            } else {
                lcForceOrganizationMapper.update(lcForceOrganization, new LambdaQueryWrapper<LcForceOrganization>()
                        .eq(LcForceOrganization::getForceId, lcForceOrganization.getForceId()));
            }
        }
        for (LcForceRel lcForceRel : lcForceRels) {
            LcForceRel lcForceRel1 = lcForceRelMapper.selectOne(new LambdaQueryWrapper<LcForceRel>()
                    .eq(LcForceRel::getId, lcForceRel.getId()));
            if (Objects.isNull(lcForceRel1)) {
                lcForceRelMapper.insert(lcForceRel);
            } else {
                lcForceRelMapper.update(lcForceRel, new LambdaQueryWrapper<LcForceRel>()
                        .eq(LcForceRel::getId, lcForceRel.getId()));
            }
        }
        for (LcForcePersonnel lcForcePersonnel : lcForcePersonnels) {
            LcForcePersonnel lcForcePersonnel1 = lcForcePersonnelMapper.selectOne(new LambdaQueryWrapper<LcForcePersonnel>()
                    .eq(LcForcePersonnel::getId, lcForcePersonnel.getId()));
            if (Objects.isNull(lcForcePersonnel1)) {
                lcForcePersonnelMapper.insert(lcForcePersonnel);
            } else {
                lcForcePersonnelMapper.update(lcForcePersonnel, new LambdaQueryWrapper<LcForcePersonnel>()
                        .eq(LcForcePersonnel::getId, lcForcePersonnel.getId()));
            }
        }
        for (LcForceEquipment lcForceEquipment : lcForceEquipments) {
            LcForceEquipment lcForceEquipment1 = lcForceEquipmentMapper.selectOne(new LambdaQueryWrapper<LcForceEquipment>()
                    .eq(LcForceEquipment::getId, lcForceEquipment.getId()));
            if (Objects.isNull(lcForceEquipment1)) {
                lcForceEquipmentMapper.insert(lcForceEquipment);
            } else {
                lcForceEquipment.setModuleId(lcForceEquipment1.getModuleId());
                lcForceEquipmentMapper.update(lcForceEquipment, new LambdaQueryWrapper<LcForceEquipment>()
                        .eq(LcForceEquipment::getId, lcForceEquipment.getId()));
            }
        }
        for (LcForceLocationDTO lcForceLocationDTO : lcForceLocationDTOS) {
            LcForceLocationDTO location = lcForceLocationMapper.getLocationByLocationId(lcForceLocationDTO.getId());
            if (Objects.isNull(location)) {
                lcForceLocationMapper.insertLocation(lcForceLocationDTO);
            } else {
                lcForceLocationMapper.updateLocation(lcForceLocationDTO);
            }
        }
        for (LcForceModuleInfo lcForceModuleInfo : lcForceModuleInfos) {
            LcForceModuleInfo lcForceModuleInfo1 = lcForceModuleInfoMapper.selectOne(new LambdaQueryWrapper<LcForceModuleInfo>()
                    .eq(LcForceModuleInfo::getModuleName, lcForceModuleInfo.getModuleName()));
            if (Objects.isNull(lcForceModuleInfo1)) {
                lcForceModuleInfoMapper.insert(lcForceModuleInfo);
            } else {
                lcForceModuleInfo.setModuleId(lcForceModuleInfo1.getModuleId());
                lcForceModuleInfoMapper.update(lcForceModuleInfo, new LambdaQueryWrapper<LcForceModuleInfo>()
                        .eq(LcForceModuleInfo::getModuleName, lcForceModuleInfo.getModuleName()));
            }
        }
        for (LcForceMobility lcForceMobility : lcForceMobilities) {
            LcForceMobility lcForceMobility1 = lcForceMobilityMapper.selectOne(new LambdaQueryWrapper<LcForceMobility>()
                    .eq(LcForceMobility::getId, lcForceMobility.getId()));
            if (Objects.isNull(lcForceMobility1)) {
                lcForceMobilityMapper.insert(lcForceMobility);
            } else {
                lcForceMobility.setModuleId(lcForceMobility1.getModuleId());
                lcForceMobilityMapper.update(lcForceMobility, new LambdaQueryWrapper<LcForceMobility>()
                        .eq(LcForceMobility::getId, lcForceMobility.getId()));
            }
        }
        for (LcForcePayloadMounting lcForcePayloadMounting : lcForcePayloadMountings) {
            LcForcePayloadMounting lcForcePayloadMounting1 = lcForcePayloadMountingMapper.selectOne(new LambdaQueryWrapper<LcForcePayloadMounting>()
                    .eq(LcForcePayloadMounting::getId, lcForcePayloadMounting.getId()));
            if (Objects.isNull(lcForcePayloadMounting1)) {
                lcForcePayloadMountingMapper.insert(lcForcePayloadMounting);
            } else {
                lcForcePayloadMounting.setModuleId(lcForcePayloadMounting1.getModuleId());
                lcForcePayloadMountingMapper.update(lcForcePayloadMounting, new LambdaQueryWrapper<LcForcePayloadMounting>()
                        .eq(LcForcePayloadMounting::getId, lcForcePayloadMounting.getId()));
            }
        }
        for (LcForceCondition lcForceCondition : lcForceConditions) {
            LcForceCondition lcForceCondition1 = lcForceConditionMapper.selectOne(new LambdaQueryWrapper<LcForceCondition>()
                    .eq(LcForceCondition::getId, lcForceCondition.getId()));
            if (Objects.isNull(lcForceCondition1)) {
                lcForceConditionMapper.insert(lcForceCondition);
            } else {
                lcForceConditionMapper.update(lcForceCondition, new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getId, lcForceCondition.getId()));
            }

        }
        for (LcForcePayloadCapacity lcForcePayloadCapacity : lcForcePayloadCapacities) {
            LcForcePayloadCapacity capacity = lcForcePayloadCapacityMapper.selectOne(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                    .eq(LcForcePayloadCapacity::getId, lcForcePayloadCapacity.getId()));
            if (Objects.isNull(capacity)) {
                lcForcePayloadCapacityMapper.insert(lcForcePayloadCapacity);
            } else {
                // 检查数据为空不走修改，id之外数据
                boolean onlyIdNotNull = BeanMainUtil.isOnlyIdNotNull(lcForcePayloadCapacity);
                if (!onlyIdNotNull) {
                    lcForcePayloadCapacityMapper.update(lcForcePayloadCapacity, new LambdaQueryWrapper<LcForcePayloadCapacity>()
                            .eq(LcForcePayloadCapacity::getId, lcForcePayloadCapacity.getId()));
                }
            }
        }

        // 处理模型库
        List<LcForceModuleInfo> lcForceModuleInfos1 = lcForceModuleInfoMapper.selectList(new LambdaQueryWrapper<>());
        for (LcForceModuleInfo lcForceModuleInfo : lcForceModuleInfos1) {
            Long initModuleId = lcForceModuleInfo.getModuleId();
            ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>().eq(ParaModule::getModule, lcForceModuleInfo.getModuleName())
                    .eq(ParaModule::getIsDeleted, 2));
            if (Objects.nonNull(paraModule)) {
                // 更新数据
                updateModuleId(lcForceModuleInfo, paraModule.getId(), initModuleId);
            } else {
                ParaModuleAddForm addForm = new ParaModuleAddForm();
                List<ModelLibrary> modelLibraries = modelLibraryMapper.selectList(new LambdaQueryWrapper<>());
                addForm.setLibraryId(modelLibraries.get(modelLibraries.size() - 1).getId());
                addForm.setModule(lcForceModuleInfo.getModuleName());
                addForm.setState(lcForceModuleInfo.getCountry());
                addForm.setType(1);
                addForm.setModelClassification(checkPlatFormType(lcForceModuleInfo.getScoutType()));
                // 新增模型库
                Long moduleId = paraModuleService.addPara(addForm, LoginUtil.currentUserId());
                // 更新数据
                updateModuleId(lcForceModuleInfo, moduleId, initModuleId);
            }
        }
    }

    @Override
    public void deleteExpand(Long expandId) {
        lcForceExpandMapper.delete(new LambdaQueryWrapper<LcForceExpand>().eq(LcForceExpand::getId, expandId));
    }

    @Override
    public void deleteEquipment(Long equipmentId) {
        lcForceEquipmentMapper.delete(new LambdaQueryWrapper<LcForceEquipment>().eq(LcForceEquipment::getId, equipmentId));
    }

    /**
     * 解决更新因导入导致模型id不存在问题，moduleId生成新的
     *
     * @param lcForceModuleInfo
     * @param moduleId
     * @param initModuleId
     */
    private void updateModuleId(LcForceModuleInfo lcForceModuleInfo, Long moduleId, Long initModuleId) {
        lcForceModuleInfo.setModuleId(moduleId);
        lcForceModuleInfoMapper.update(lcForceModuleInfo, new LambdaQueryWrapper<LcForceModuleInfo>()
                .eq(LcForceModuleInfo::getModuleId, initModuleId));

        List<LcForceEquipment> lcForceEquipments1 = lcForceEquipmentMapper.selectList(new LambdaQueryWrapper<LcForceEquipment>().eq(LcForceEquipment::getModuleId, initModuleId));
        for (LcForceEquipment lcForceEquipment : lcForceEquipments1) {
            lcForceEquipment.setModuleId(moduleId);
            lcForceEquipmentMapper.update(lcForceEquipment, new LambdaQueryWrapper<LcForceEquipment>()
                    .eq(LcForceEquipment::getModuleId, initModuleId)
                    .eq(LcForceEquipment::getId, lcForceEquipment.getId()));
        }

        LcForceMobility lcForceMobility = lcForceMobilityMapper.selectOne(new LambdaQueryWrapper<LcForceMobility>().eq(LcForceMobility::getModuleId, initModuleId));
        if (Objects.nonNull(lcForceMobility)) {
            lcForceMobility.setModuleId(moduleId);
            lcForceMobilityMapper.update(lcForceMobility, new LambdaQueryWrapper<LcForceMobility>()
                    .eq(LcForceMobility::getModuleId, initModuleId));
        }

        List<LcForcePayloadMounting> lcForcePayloadMountings1 = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<LcForcePayloadMounting>().eq(LcForcePayloadMounting::getModuleId, initModuleId));
        for (LcForcePayloadMounting lcForcePayloadMounting : lcForcePayloadMountings1) {
            lcForcePayloadMounting.setModuleId(moduleId);
            lcForcePayloadMountingMapper.update(lcForcePayloadMounting, new LambdaQueryWrapper<LcForcePayloadMounting>()
                    .eq(LcForcePayloadMounting::getModuleId, initModuleId)
                    .eq(LcForcePayloadMounting::getId, lcForcePayloadMounting.getId()));
        }
    }


    /**
     * 按照战区统计人员
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumPerByTheater(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> personnelCountByTheater = lcForceOrganizationMapper.getPersonnelCountByTheater(dictCode);
        if (!CollectionUtils.isEmpty(personnelCountByTheater)) {
            String theater = personnelCountByTheater.stream().map(LcForceCountDTO::getTheater).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = personnelCountByTheater.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getPersonnelCount().equals("0") && lcForceCountDTO.getCurrentlyCount().equals("0") && lcForceCountDTO.getIntelligenceCount().equals("0")) {
                    getPerSumItem(lcForceCountDTO, personnelCountByTheater, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getPersonnelCount())) {
                    sum = Long.parseLong(p.getPersonnelCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getCurrentlyCount())) {
                    sum = Long.parseLong(c.getCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getIntelligenceCount())) {
                    sum = Long.parseLong(t.getIntelligenceCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setTheater(theater);
            lcForceCountVo.setPersonnelCount(count);
            lcForceCountVo.setCurrentlyCount(currSum);
            lcForceCountVo.setIntelligenceCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 按照战区统计装备
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumEquByTheater(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> equipmentCountByTheater = lcForceOrganizationMapper.getEquipmentCountByTheater(dictCode);
        if (!CollectionUtils.isEmpty(equipmentCountByTheater)) {
            String theater = equipmentCountByTheater.stream().map(LcForceCountDTO::getTheater).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = equipmentCountByTheater.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getEquipmentCount().equals("0") && lcForceCountDTO.getEqCurrentlyCount().equals("0") && lcForceCountDTO.getUsableCount().equals("0")) {
                    getEquSumItem(lcForceCountDTO, equipmentCountByTheater, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getEquipmentCount())) {
                    sum = Long.parseLong(p.getEquipmentCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getEqCurrentlyCount())) {
                    sum = Long.parseLong(c.getEqCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getUsableCount())) {
                    sum = Long.parseLong(t.getUsableCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setTheater(theater);
            lcForceCountVo.setEquipmentCount(count);
            lcForceCountVo.setEqCurrentlyCount(currSum);
            lcForceCountVo.setUsableCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 按照军兵种统计人员
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumPerByForceArms(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> personnelCountByForceArms = lcForceOrganizationMapper.getPersonnelCountByForceArms(dictCode);
        if (!CollectionUtils.isEmpty(personnelCountByForceArms)) {
            String arms = personnelCountByForceArms.stream().map(LcForceCountDTO::getForceArms).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = personnelCountByForceArms.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getPersonnelCount().equals("0") && lcForceCountDTO.getCurrentlyCount().equals("0") && lcForceCountDTO.getIntelligenceCount().equals("0")) {
                    getPerSumItem(lcForceCountDTO, personnelCountByForceArms, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getPersonnelCount())) {
                    sum = Long.parseLong(p.getPersonnelCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getCurrentlyCount())) {
                    sum = Long.parseLong(c.getCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getIntelligenceCount())) {
                    sum = Long.parseLong(t.getIntelligenceCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setForceArms(arms);
            lcForceCountVo.setPersonnelCount(count);
            lcForceCountVo.setCurrentlyCount(currSum);
            lcForceCountVo.setIntelligenceCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 按照军兵种统计装备
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumEquByForceArms(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> equipmentCountByForceArms = lcForceOrganizationMapper.getEquipmentCountByForceArms(dictCode);
        if (!CollectionUtils.isEmpty(equipmentCountByForceArms)) {
            String arms = equipmentCountByForceArms.stream().map(LcForceCountDTO::getForceArms).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = equipmentCountByForceArms.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getEquipmentCount().equals("0") && lcForceCountDTO.getEqCurrentlyCount().equals("0") && lcForceCountDTO.getUsableCount().equals("0")) {
                    getEquSumItem(lcForceCountDTO, equipmentCountByForceArms, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getEquipmentCount())) {
                    sum = Long.parseLong(p.getEquipmentCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getEqCurrentlyCount())) {
                    sum = Long.parseLong(c.getEqCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getUsableCount())) {
                    sum = Long.parseLong(t.getUsableCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setForceArms(arms);
            lcForceCountVo.setEquipmentCount(count);
            lcForceCountVo.setEqCurrentlyCount(currSum);
            lcForceCountVo.setUsableCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 按照部队层级统计人员
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumPerByForceLevel(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> personnelCountByForceLevel= lcForceOrganizationMapper.getPersonnelCountByForceLevel(dictCode);
        if (!CollectionUtils.isEmpty(personnelCountByForceLevel)) {
            String level = personnelCountByForceLevel.stream().map(LcForceCountDTO::getForceLevel).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = personnelCountByForceLevel.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getPersonnelCount().equals("0") && lcForceCountDTO.getCurrentlyCount().equals("0") && lcForceCountDTO.getIntelligenceCount().equals("0")) {
                    getPerSumItem(lcForceCountDTO, personnelCountByForceLevel, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getPersonnelCount())) {
                    sum = Long.parseLong(p.getPersonnelCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getCurrentlyCount())) {
                    sum = Long.parseLong(c.getCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getIntelligenceCount())) {
                    sum = Long.parseLong(t.getIntelligenceCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setForceLevel(level);
            lcForceCountVo.setPersonnelCount(count);
            lcForceCountVo.setCurrentlyCount(currSum);
            lcForceCountVo.setIntelligenceCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 按照部队层级统计装备
     *
     * @param dictCode
     * @return
     */
    private LcForceCountVo sumEquByForceLevel(String dictCode) {
        LcForceCountVo lcForceCountVo = new LcForceCountVo();
        List<LcForceCountDTO> equipmentCountByForceLevel = lcForceOrganizationMapper.getEquipmentCountByForceLevel(dictCode);
        if (!CollectionUtils.isEmpty(equipmentCountByForceLevel)) {
            String level = equipmentCountByForceLevel.stream().map(LcForceCountDTO::getForceArms).collect(Collectors.toList()).get(0);

            List<LcForceCountDTO> result = new ArrayList<>();
            List<LcForceCountDTO> sumList = equipmentCountByForceLevel.stream().filter(x -> x.getParentId().equals(0L)).collect(Collectors.toList());
            for (LcForceCountDTO lcForceCountDTO : sumList) {
                LcForceCountDTO dto = new LcForceCountDTO();
                if (lcForceCountDTO.getEquipmentCount().equals("0") && lcForceCountDTO.getEqCurrentlyCount().equals("0") && lcForceCountDTO.getUsableCount().equals("0")) {
                    getEquSumItem(lcForceCountDTO, equipmentCountByForceLevel, dto);
                } else {
                    BeanUtil.copyProperties(lcForceCountDTO, dto);
                }
                result.add(dto);
            }
            long count = result.stream().mapToLong(p -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(p.getEquipmentCount())) {
                    sum = Long.parseLong(p.getEquipmentCount());
                }
                return sum;
            }).sum();
            long currSum = result.stream().mapToLong(c -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(c.getEqCurrentlyCount())) {
                    sum = Long.parseLong(c.getEqCurrentlyCount());
                }
                return sum;
            }).sum();
            long count1 = result.stream().mapToLong(t -> {
                long sum = 0L;
                if (!StringUtils.isEmpty(t.getUsableCount())) {
                    sum = Long.parseLong(t.getUsableCount());
                }
                return sum;
            }).sum();
            lcForceCountVo.setForceLevel(level);
            lcForceCountVo.setEquipmentCount(count);
            lcForceCountVo.setEqCurrentlyCount(currSum);
            lcForceCountVo.setUsableCount(count1);
        }
        return lcForceCountVo;
    }

    /**
     * 递归向下查询人员数量有值
     *
     * @param lcForceCountDTO
     * @param countList
     * @param dto
     */
    private void getPerSumItem(LcForceCountDTO lcForceCountDTO, List<LcForceCountDTO> countList, LcForceCountDTO dto) {
        Long forceId = lcForceCountDTO.getForceId();
        List<LcForceCountDTO> collect = countList.stream().filter(x -> x.getParentId().equals(forceId)).collect(Collectors.toList());
        for (LcForceCountDTO forceCountDTO : collect) {
            if (!lcForceCountDTO.getPersonnelCount().equals("0") || !lcForceCountDTO.getCurrentlyCount().equals("0") || !lcForceCountDTO.getIntelligenceCount().equals("0")) {
                BeanUtil.copyProperties(forceCountDTO, dto);
                break;
            } else {
                getPerSumItem(forceCountDTO, countList, dto);
            }
        }
    }

    /**
     * 递归向下查询装备数量有值
     *
     * @param lcForceCountDTO
     * @param countList
     * @param dto
     */
    private void getEquSumItem(LcForceCountDTO lcForceCountDTO, List<LcForceCountDTO> countList, LcForceCountDTO dto) {
        Long forceId = lcForceCountDTO.getForceId();
        List<LcForceCountDTO> collect = countList.stream().filter(x -> x.getParentId().equals(forceId)).collect(Collectors.toList());
        for (LcForceCountDTO forceCountDTO : collect) {
            if (!lcForceCountDTO.getEquipmentCount().equals("0") || !lcForceCountDTO.getEqCurrentlyCount().equals("0") || !lcForceCountDTO.getUsableCount().equals("0")) {
                BeanUtil.copyProperties(forceCountDTO, dto);
                break;
            } else {
                getEquSumItem(forceCountDTO, countList, dto);
            }
        }
    }

    /**
     * 查询载荷相关
     *
     * @param moduleId
     * @param lcForceModelInfoVo
     */
    private void getPayLoadInfo(Long moduleId, LcForceModelInfoVo lcForceModelInfoVo) {
        List<LcForcePayloadListVo> vos = new ArrayList<>();

        List<LcForcePayloadMounting> mountingList = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<LcForcePayloadMounting>()
                .eq(LcForcePayloadMounting::getModuleId, moduleId));

        if (!CollectionUtils.isEmpty(mountingList)) {
            for (LcForcePayloadMounting mounting : mountingList) {
                LcForcePayloadListVo vo = new LcForcePayloadListVo();

                Long mountingId = mounting.getId();
                // 查询载荷的条件和能力
                LcForceCondition lcForceConditionNew = lcForceConditionMapper.selectOne(new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getId, mounting.getConditionId()));

                BeanUtil.copyProperties(lcForceConditionNew, vo);

                LcForcePayloadCapacity capacity = lcForcePayloadCapacityMapper.selectOne(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                        .eq(LcForcePayloadCapacity::getId, lcForceConditionNew.getPayloadCapacityId()));

                BeanUtil.copyProperties(capacity, vo);
                BeanUtil.copyProperties(mounting, vo);
                vo.setPayloadCapacityId(capacity.getId());

                // 查询载荷信息基本参数扩展
                List<LcForceExpandListVo> expandParams = getExpandParams(lcForceConditionNew.getPayloadCapacityId(), CAPACITY_BASE_PARAM);

                // 获取能力list
                List<LcForcePayloadListVo.PayloadCapacity> payloadCapacityList = new ArrayList<>();
                List<LcForceCondition> lcForceConditions = lcForceConditionMapper.selectList(new LambdaQueryWrapper<LcForceCondition>()
                        .eq(LcForceCondition::getPayloadMountedId, mountingId));
                if (!CollectionUtils.isEmpty(lcForceConditions)) {
                    for (LcForceCondition lcForceCondition : lcForceConditions) {
                        List<LcForcePayloadCapacity> capacityList = lcForcePayloadCapacityMapper.selectList(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                                .eq(LcForcePayloadCapacity::getId, lcForceCondition.getPayloadCapacityId())
                                .eq(LcForcePayloadCapacity::getPayloadMountingType, mounting.getPayloadMountingType()));

                        for (LcForcePayloadCapacity lcForcePayloadCapacity : capacityList) {
                            LcForcePayloadListVo.PayloadCapacity payloadCapacity = new LcForcePayloadListVo.PayloadCapacity();
                            BeanUtil.copyProperties(lcForcePayloadCapacity, payloadCapacity);
                            BeanUtil.copyProperties(lcForceCondition, payloadCapacity);
                            payloadCapacity.setConditionId(lcForceCondition.getId());
                            payloadCapacity.setPayloadCapacityId(lcForcePayloadCapacity.getId());

                            // 查询载荷信息基本参数扩展
                            List<LcForceExpandListVo> expandParamsNew = getExpandParams(lcForcePayloadCapacity.getId(), CAPACITY_TARGET_DETECTION);
                            payloadCapacity.setExpandList(expandParamsNew);

                            payloadCapacityList.add(payloadCapacity);
                        }
                    }
                }
                vo.setExpandList(expandParams);
                vo.setPayloadMountingId(mountingId);
                vo.setPayloadList(payloadCapacityList);
                vos.add(vo);
            }
        }
        lcForceModelInfoVo.setPayloadCapacityList(vos);
    }

    /**
     * 根据条件删除应用条件和载荷能力
     *
     * @param lcForceCondition
     */
    private void deleteConditionPayload(LcForceCondition lcForceCondition) {
        if (Objects.nonNull(lcForceCondition)) {
            LcForcePayloadCapacity capacity = lcForcePayloadCapacityMapper.selectOne(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                    .eq(LcForcePayloadCapacity::getId, lcForceCondition.getPayloadCapacityId()));
            if (Objects.nonNull(capacity)) {
                lcForcePayloadCapacityMapper.delete(new LambdaQueryWrapper<LcForcePayloadCapacity>()
                        .eq(LcForcePayloadCapacity::getId, capacity.getId()));
            }
            lcForceConditionMapper.delete(new LambdaQueryWrapper<LcForceCondition>()
                    .eq(LcForceCondition::getId, lcForceCondition.getId()));
        }
    }

    /**
     * 编制实体类转换
     *
     * @param queryList
     * @return
     */
    private List<LcForceOrgVo> transformData(List<LcForceOrgDTO> queryList) {
        List<LcForceOrgVo> topList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(queryList)) {
            for (LcForceOrgDTO dto : queryList) {
                LcForceOrgVo lcForceOrgVo = new LcForceOrgVo();
                BeanUtil.copyProperties(dto, lcForceOrgVo);
                LcForceRel lcForceRel = lcForceRelMapper.selectOne(new LambdaQueryWrapper<LcForceRel>()
                        .eq(LcForceRel::getForceId, lcForceOrgVo.getForceId()));

                LcForceLocationDTO location = lcForceLocationMapper.getLocationByLocationId(lcForceRel.getLocationId());
                lcForceOrgVo.setLon(location.getLon());
                lcForceOrgVo.setLat(location.getLat());
                lcForceOrgVo.setRelId(lcForceRel.getId());

                List<LcForceOrgVo.Radius> radiusList = new ArrayList<>();

                Long forceId = lcForceRel.getForceId();
                List<LcForceEquipment> lcForceEquipments = lcForceEquipmentMapper.selectList(new LambdaQueryWrapper<LcForceEquipment>().eq(LcForceEquipment::getForceId, forceId));
                for (LcForceEquipment lcForceEquipment : lcForceEquipments) {
                    LcForceOrgVo.Radius radius = new LcForceOrgVo.Radius();
                    Long moduleId = lcForceEquipment.getModuleId();

                    LcForceModuleInfo lcForceModuleInfo = lcForceModuleInfoMapper.selectOne(new LambdaQueryWrapper<LcForceModuleInfo>().eq(LcForceModuleInfo::getModuleId, moduleId));
                    List<LcForcePayloadMounting> lcForcePayloadMountings = lcForcePayloadMountingMapper.selectList(new LambdaQueryWrapper<LcForcePayloadMounting>().eq(LcForcePayloadMounting::getModuleId, moduleId));
                    for (LcForcePayloadMounting lcForcePayloadMounting : lcForcePayloadMountings) {
                        List<LcForceCondition> lcForceConditions = lcForceConditionMapper.selectList(new LambdaQueryWrapper<LcForceCondition>().eq(LcForceCondition::getPayloadMountedId, lcForcePayloadMounting.getId()));
                        for (LcForceCondition lcForceCondition : lcForceConditions) {
                            List<LcForcePayloadCapacity> capacityList = lcForcePayloadCapacityMapper.selectList(new LambdaQueryWrapper<LcForcePayloadCapacity>().eq(LcForcePayloadCapacity::getId, lcForceCondition.getPayloadCapacityId()));
                            for (LcForcePayloadCapacity capacity : capacityList) {
                                if (Objects.nonNull(capacity)) {
                                    if (capacity.getScoutRadius() != null) {
                                        radius.setScoutRadius(capacity.getScoutRadius());
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    List<LcForceMobility> lcForceMobilities = lcForceMobilityMapper.selectList(new LambdaQueryWrapper<LcForceMobility>().eq(LcForceMobility::getModuleId, moduleId));
                    for (LcForceMobility lcForceMobility : lcForceMobilities) {
                        if (Objects.nonNull(lcForceMobility)) {
                            if (lcForceMobility.getCombatRadius() != null) {
                                radius.setCombatRadius(lcForceMobility.getCombatRadius());
                                break;
                            }
                        }
                    }
                    radius.setModuleId(moduleId);
                    if (Objects.nonNull(lcForceModuleInfo)) {
                        radius.setModuleName(lcForceModuleInfo.getModuleName());
                    }

                    List<LcForcePayloadListVo> payload = getPayload();
                    List<LcForcePayloadListVo> filterPayloadList = payload.stream().filter(x -> x.getModuleId().equals(moduleId)).collect(Collectors.toList());
                    radius.setPayloadMountingList(filterPayloadList);
                    radiusList.add(radius);
                }
                lcForceOrgVo.setRadiusList(radiusList);
                topList.add(lcForceOrgVo);
            }
        }
        return topList;
    }

    /**
     * 递归查询下级信息
     *
     * @param lcForceOrganization
     * @param list
     */
    private void getOrgNext(LcForceOrganization lcForceOrganization, List<LcForceOrganization> list) {
        Long forceId = lcForceOrganization.getForceId();
        List<LcForceOrganization> getNextData = lcForceOrganizationMapper.selectList(new LambdaQueryWrapper<LcForceOrganization>()
                .eq(LcForceOrganization::getParentId, forceId));
        if (Objects.isNull(getNextData)) {
            return;
        }
        list.addAll(getNextData);
        for (LcForceOrganization getNextDatum : getNextData) {
            getOrgNext(getNextDatum, list);
        }
    }

    /**
     * 树形结构模糊检索
     *
     * @param node
     * @param keyword
     * @return
     */
    private TreeUtil.Node<LcForceOrgVo> findMatchingNodes(TreeUtil.Node<LcForceOrgVo> node, String keyword) {
        if (node.getNodeValue().getForceName().contains(keyword)) {
            return cloneTree(node);
        }
        TreeUtil.Node<LcForceOrgVo> lcForceOrgVoNode = new TreeUtil.Node<>();

        BeanUtil.copyProperties(node, lcForceOrgVoNode);
        lcForceOrgVoNode.setChildren(null);

        List<TreeUtil.Node<LcForceOrgVo>> children = node.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (TreeUtil.Node<LcForceOrgVo> child : children) {
                TreeUtil.Node<LcForceOrgVo> matchedChild = findMatchingNodes(child, keyword);
                if (matchedChild != null) {
                    lcForceOrgVoNode.addChild(matchedChild);
                }
            }
        }

        try {
            if (CollectionUtils.isEmpty(lcForceOrgVoNode.getChildren())) {
                return null;
            } else {
                return cloneTree(lcForceOrgVoNode);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private TreeUtil.Node<LcForceOrgVo> cloneTree(TreeUtil.Node<LcForceOrgVo> node) {
        TreeUtil.Node<LcForceOrgVo> lcForceOrgVoNode = new TreeUtil.Node<>();
        BeanUtil.copyProperties(node, lcForceOrgVoNode);
        lcForceOrgVoNode.setChildren(null);

        List<TreeUtil.Node<LcForceOrgVo>> children = lcForceOrgVoNode.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (TreeUtil.Node<LcForceOrgVo> child : children) {
                TreeUtil.Node<LcForceOrgVo> cloneChild = cloneTree(child);
                lcForceOrgVoNode.addChild(cloneChild);
            }
        }
        return lcForceOrgVoNode;
    }


    /**
     * 转换空间数据经纬度格式
     *
     * @param lon
     * @param lat
     * @return
     */
    private String transformDataLonAndLat(String lon, String lat) {
        return "point(" + lon + " " + lat + ")";
    }

    /**
     * 转换成平台类型
     *
     * @param scoutType
     * @return
     */
    private String checkPlatFormType(String scoutType) {
        switch (scoutType) {
            case "1":
                return "太空平台";
            case "2":
            case "3":
                return "地面平台";
            case "4":
                return "水面平台";
            case "5":
                return "陆上平台";
            default:
                return "空中平台";
        }
    }

    /**
     * 查询字典类型
     *
     * @param dictType
     * @param dictDescList
     * @return
     */
    private List<String> getDictCodeListByFilter(String dictType, List<String> dictDescList) {
        List<String> list = new ArrayList<>();
        for (String dictDesc : dictDescList) {
            LcForceDict lcForceDict = lcForceDictMapper.selectOne(new LambdaQueryWrapper<LcForceDict>()
                    .eq(LcForceDict::getDictType, dictType)
                    .eq(LcForceDict::getDictDesc, dictDesc));
            list.add(lcForceDict.getDictCode());
        }
        return list;
    }

    /**
     * 新增或修改扩展表属性
     *
     * @param expandList
     * @param operationId
     */
    private void initExpandParams(List<LcForceExpandListVo> expandList, Long operationId) {
        if (!CollectionUtils.isEmpty(expandList)) {
            for (LcForceExpandListVo lcForceExpandListVo : expandList) {
                if (lcForceExpandListVo.getExpandId() == null) {
                    LcForceExpand lcForceExpand = new LcForceExpand();
                    BeanUtil.copyProperties(lcForceExpandListVo, lcForceExpand);
                    lcForceExpand.setId(UuidUtil.uuid());
                    lcForceExpand.setOperationId(operationId);
                    lcForceExpandMapper.insert(lcForceExpand);
                } else {
                    LcForceExpand lcForceExpand = new LcForceExpand();
                    BeanUtil.copyProperties(lcForceExpandListVo, lcForceExpand);
                    lcForceExpand.setId(lcForceExpandListVo.getExpandId());
                    lcForceExpandMapper.update(lcForceExpand, new LambdaQueryWrapper<LcForceExpand>()
                            .eq(LcForceExpand::getId, lcForceExpand.getId()));
                }
            }
        }
    }

    /**
     * 查询扩展属性
     *
     * @param operationId
     * @param operationName
     * @return
     */
    private List<LcForceExpandListVo> getExpandParams(Long operationId, String operationName) {
        List<LcForceExpandListVo> lcForceExpandListVos = new ArrayList<>();
        List<LcForceExpand> lcForceExpands = lcForceExpandMapper.selectList(new LambdaQueryWrapper<LcForceExpand>()
                .eq(LcForceExpand::getOperationId, operationId)
                .eq(LcForceExpand::getOperationName, operationName));
        if (!CollectionUtils.isEmpty(lcForceExpands)) {
            for (LcForceExpand lcForceExpand : lcForceExpands) {
                LcForceExpandListVo lcForceExpandListVo = new LcForceExpandListVo();
                BeanUtil.copyProperties(lcForceExpand, lcForceExpandListVo);
                lcForceExpandListVo.setExpandId(lcForceExpand.getId());
                lcForceExpandListVos.add(lcForceExpandListVo);
            }
        }
        return lcForceExpandListVos;
    }

    private List<List<String>> parseWordTable(InputStream inputStream) {
        List<List<String>> tableList = new ArrayList<>();
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    List<String> rowList = new ArrayList<>();
                    for (XWPFTableCell tableCell : row.getTableCells()) {
                        String text = tableCell.getText().trim();
                        rowList.add(text.isEmpty() ? "" : text);
                    }
                    tableList.add(rowList);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tableList;
    }

    /**
     * 拼装sql前缀
     *
     * @param fields
     * @return
     */
    private Map<String, String> startWithMap(List<String> fields) {
        Map<String, String> map = new HashMap<>();
        if (!CollectionUtils.isEmpty(fields)) {
            for (String field : fields) {
                if (field.equals("FORCE_ARMS") || field.equals("THEATER")) {
                    map.put(field, "A");
                } else if (field.equals("SCOUT_TYPE")) {
                    map.put(field, "D");
                }
            }
        }
        return map;
    }

    /**
     * 校验数据是否为空
     *
     * @param tableDatum
     * @return
     */
    private boolean checkAllIsEmpty(List<String> tableDatum) {
        if (tableDatum == null || tableDatum.isEmpty()) {
            return true;
        }
        for (String table : tableDatum) {
            if (table == null || table.trim().isEmpty()) {
                continue;
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * 检验前7列是否为空
     *
     * @param tableDatum
     * @return
     */
    private boolean checkBefore7IsEmpty(List<String> tableDatum) {
        if (tableDatum == null || tableDatum.size() <= 7) {
            return false;
        }
        for (int i = 0; i <= 7; i++) {
            String str = tableDatum.get(i);
            if (str == null || str.trim().isEmpty()) {
                continue;
            } else {
                return false;
            }
        }
        return true;
    }

}
