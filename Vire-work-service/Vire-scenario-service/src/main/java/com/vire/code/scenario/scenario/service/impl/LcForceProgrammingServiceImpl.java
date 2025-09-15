package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.HexUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.enums.ModelCategoryEnum;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.mapper.ModelCategoryFormMapper;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.mapper.ResourceMapper;
import com.vire.code.scenario.scenario.entity.convert.ModelCategoryConstant;
import com.vire.code.scenario.scenario.entity.dto.*;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.LcForceAttribute;
import com.vire.code.scenario.scenario.entity.model.LcForceProgramming;
import com.vire.code.scenario.scenario.entity.model.LcForceScenarioList;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.enums.LcForceTypeEnum;
import com.vire.code.scenario.scenario.enums.FormationEnum;
import com.vire.code.scenario.scenario.mapper.LcForceAttributeMapper;
import com.vire.code.scenario.scenario.mapper.LcForceProgrammingMapper;
import com.vire.code.scenario.scenario.mapper.LcForceScenarioListMapper;
import com.vire.code.scenario.scenario.service.ILcForceProgrammingService;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class LcForceProgrammingServiceImpl implements ILcForceProgrammingService {

    @Autowired
    private LcForceProgrammingMapper lcForceProgrammingMapper;

    @Autowired
    private LcForceAttributeMapper lcForceAttributeMapper;

    @Autowired
    private LcForceScenarioListMapper forceScenarioListMapper;

    @Autowired
    private IPlatformService iPlatformService;

    @Autowired
    private ModelCategoryFormMapper modelCategoryFormMapper;

    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    private ModelLibraryMapper modelLibraryMapper;

    @Autowired
    private ResourceMapper resourceMapper;


    @Override
    public Long save(LcForceProgrammingDTO addDTO) {
        if (addDTO.getType().equals("GROUP")) {
            List<LcForceProgramming> forceScenarioLists = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getParentId, addDTO.getParentId())
                    .eq(LcForceProgramming::getForceName, addDTO.getForceName())
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            if (!CollectionUtils.isEmpty(forceScenarioLists)) {
                throw new ServiceException("编组名称重复");
            }
        }

        LcForceProgramming lcForceProgramming = new LcForceProgramming();
        BeanUtil.copyProperties(addDTO, lcForceProgramming);
        if (addDTO.getType().equals("TROOP")) {
            List<LcForceProgramming> queryForceNameList = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                    .like(LcForceProgramming::getForceName, lcForceProgramming.getForceName())
                    .eq(LcForceProgramming::getParentId, lcForceProgramming.getParentId())
                    .eq(LcForceProgramming::getType, "TROOP")
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

            String forceName = checkForceName(lcForceProgramming.getForceName(), queryForceNameList);
            lcForceProgramming.setForceName(forceName);
        }
        // 获取当前用户（权限使用）
        Long userId = LoginUtil.currentUserId();
        lcForceProgramming.setUserId(userId);
        lcForceProgramming.setForceId(UuidUtil.uuid());
        lcForceProgrammingMapper.insert(lcForceProgramming);
        return lcForceProgramming.getForceId();
    }

    @Override
    public List<LcForceProgrammingListDTO> list(String forceName, String formation, Long parentId, String scenarioId) {
        List<LcForceProgrammingListDTO> all = new ArrayList<>();
        List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(StringUtils.isNotBlank(formation), LcForceProgramming::getFormation, formation)
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        for (LcForceProgramming lcForceProgramming : lcForceProgrammings) {
            LcForceProgrammingListDTO lcForceProgrammingListDTO = new LcForceProgrammingListDTO();
            BeanUtils.copyProperties(lcForceProgramming, lcForceProgrammingListDTO);
            all.add(lcForceProgrammingListDTO);
        }

        List<LcForceProgrammingListDTO> result = queryForceList(all, parentId, scenarioId);
        if (StringUtils.isBlank(forceName)) {
            return result;
        } else {
            // 内存处理搜索框模糊搜索
            List<LcForceProgrammingListDTO> tree = new ArrayList<>();
            if (!CollectionUtils.isEmpty(result)) {
                for (LcForceProgrammingListDTO lcForceProgrammingListDTO : result) {
                    LcForceProgrammingListDTO matchingNodes = findMatchingNodesNew(lcForceProgrammingListDTO, forceName);
                    if (Objects.nonNull(matchingNodes)) {
                        tree.add(matchingNodes);
                    }
                }
            }
            return tree;
        }
    }

    @Override
    public Set<Long> delete(Long id) {
        LcForceProgramming lcForceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, id)
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

        // 最终删除id列表
        Set<Long> attributeDelIds = new HashSet<>();
        // 查询最后一层平台数据
        if (lcForceProgramming.getType().equals("TROOP")) {
            lcForceProgrammingMapper.delete(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getForceId, id)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            attributeDelIds.add(id);
        } else {
            Set<Long> ids = new HashSet<>();
            getChildrenForceId(lcForceProgramming.getForceId(), ids);
            for (Long pid : ids) {
                lcForceProgrammingMapper.delete(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getForceId, pid)
                        .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            }
            attributeDelIds.addAll(ids);
        }
        for (Long attributeDelId : attributeDelIds) {
            lcForceAttributeMapper.delete(new LambdaQueryWrapper<LcForceAttribute>()
                    .eq(LcForceAttribute::getForceId, attributeDelId));

        }
        return attributeDelIds;
    }

    @Override
    public Long update(LcForceProgrammingDTO updateDTO) {
        LcForceProgramming forceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, updateDTO.getForceId())
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

        LcForceProgramming lcForceProgramming = new LcForceProgramming();
        BeanUtils.copyProperties(updateDTO, lcForceProgramming);
        lcForceProgramming.setUpdateTime(LocalDateTime.now());
        if (!forceProgramming.getParentId().equals(updateDTO.getParentId())) {
            Integer checkNameNum = lcForceProgrammingMapper.selectCount(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getParentId, updateDTO.getParentId())
                    .eq(LcForceProgramming::getType, "TROOP")
                    .eq(LcForceProgramming::getForceName, updateDTO.getForceName())
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

            if (checkNameNum > 0) {
                throw new ServiceException("兵力编成名称重复，不可更新");
            }
        } else {
            Integer checkNameNum = lcForceProgrammingMapper.selectCount(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getParentId, updateDTO.getParentId())
                    .eq(LcForceProgramming::getType, "TROOP")
                    .eq(LcForceProgramming::getForceName, updateDTO.getForceName())
                    .ne(LcForceProgramming::getForceId, updateDTO.getForceId())
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            if (checkNameNum > 0) {
                throw new ServiceException("兵力编成名称重复，不可更新");
            }
        }
        lcForceProgrammingMapper.update(lcForceProgramming, new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, updateDTO.getForceId())
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        return lcForceProgramming.getForceId();
    }

    @Override
    public List<Long> saveAttribute(List<LcForceAttributeDTO> lcForceAttributeDTOS) {
        for (LcForceAttributeDTO lcForceAttributeDTO : lcForceAttributeDTOS) {
            LcForceAttribute lcForceAttribute = new LcForceAttribute();
            BeanUtils.copyProperties(lcForceAttributeDTO, lcForceAttribute);
            lcForceAttributeMapper.insert(lcForceAttribute);
        }
        return lcForceAttributeDTOS.stream().map(LcForceAttributeDTO::getForceId).collect(Collectors.toList());
    }

    @Override
    public void deleteAttribute(Long id) {
        lcForceAttributeMapper.delete(new LambdaQueryWrapper<LcForceAttribute>()
                .eq(LcForceAttribute::getId, id));
    }

    @Override
    public Long updateAttribute(List<LcForceAttributeDTO> lcForceAttributeDTOS) {
        for (LcForceAttributeDTO lcForceAttributeDTO : lcForceAttributeDTOS) {
            LcForceAttribute lcForceAttribute = new LcForceAttribute();
            BeanUtils.copyProperties(lcForceAttributeDTO, lcForceAttribute);
            lcForceAttributeMapper.update(lcForceAttribute, new LambdaQueryWrapper<LcForceAttribute>()
                    .eq(LcForceAttribute::getId, lcForceAttributeDTO.getId()));
        }
        return lcForceAttributeDTOS.get(0).getForceId();
    }

    @Override
    public void copy(LcForceProgrammingCopyDTO copyDTO) {
        List<LcForceProgramming> list = new ArrayList<>();
        List<LcForceAttribute> attributes = new ArrayList<>();
        LcForceProgramming lcForceProgramming = new LcForceProgramming();
        BeanUtils.copyProperties(copyDTO, lcForceProgramming);

        List<LcForceProgramming> queryForceNameList = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .like(LcForceProgramming::getForceName, lcForceProgramming.getForceName())
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

        String newName = checkForceName(lcForceProgramming.getForceName(), queryForceNameList);
        lcForceProgramming.setForceName(newName);

        Long uuid = UuidUtil.uuid();
        lcForceProgramming.setForceId(uuid);
        lcForceProgramming.setUserId(LoginUtil.currentUserId());
        getChildrenCopy(copyDTO.getChildren(), uuid, list, attributes);
        list.add(lcForceProgramming);
        for (LcForceProgramming forceProgramming : list) {
            lcForceProgrammingMapper.insert(forceProgramming);
        }
        if (!CollectionUtils.isEmpty(attributes)) {
            for (LcForceAttribute attribute : attributes) {
                lcForceAttributeMapper.insert(attribute);
            }
        } else {
            List<LcForceAttributeDTO> attributeList = copyDTO.getAttributeList();
            for (LcForceAttributeDTO attribute : attributeList) {
                LcForceAttribute lcForceAttribute = new LcForceAttribute();
                BeanUtils.copyProperties(attribute, lcForceAttribute);
                lcForceAttribute.setForceId(uuid);
                lcForceAttributeMapper.insert(lcForceAttribute);
            }
        }
    }

    @Override
    public List<LcForceAttributeDTO> detailAttribute(Long id) {
        List<LcForceAttributeDTO> detailList = new ArrayList<>();
        List<LcForceAttribute> lcForceAttributes = lcForceAttributeMapper.selectList(new LambdaQueryWrapper<LcForceAttribute>()
                .eq(LcForceAttribute::getForceId, id));
        for (LcForceAttribute lcForceAttribute : lcForceAttributes) {
            LcForceAttributeDTO lcForceAttributeDTO = new LcForceAttributeDTO();
            BeanUtils.copyProperties(lcForceAttribute, lcForceAttributeDTO);
            detailList.add(lcForceAttributeDTO);
        }
        return detailList;
    }

    @Override
    public void importForceJson(String json, Boolean flag, Long forceId) {
        List<LcForceProgrammingListDTO> list = JSONObject.parseObject(json, new TypeReference<List<LcForceProgrammingListDTO>>() {
        });
        for (LcForceProgrammingListDTO programmingListDTO : list) {
            List<LcForceProgrammingListDTO> listDTOList = treeToList(programmingListDTO);

            // 导入数据时生成新的id，使用map映射替换
            Map<Long, Long> idMap = new HashMap<>();
            listDTOList.forEach(x -> {
                idMap.put(x.getForceId(), UuidUtil.uuid());
            });
            for (LcForceProgrammingListDTO dto : listDTOList) {
                LcForceProgramming lcForceProgramming = new LcForceProgramming();
                BeanUtils.copyProperties(dto, lcForceProgramming);
                if (forceId != null) {
                    // 取map中生成新的forceId和parentId
                    lcForceProgramming.setForceId(idMap.get(dto.getForceId()));
                    lcForceProgramming.setParentId(Objects.isNull(idMap.get(dto.getParentId())) ? forceId : idMap.get(dto.getParentId()));

                    LcForceProgramming lcForceProgrammingNew = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getForceId, forceId)
                            .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                    if (Objects.nonNull(lcForceProgrammingNew)) {
                        lcForceProgramming.setFormation(lcForceProgrammingNew.getFormation());
                    }
                    //经纬度转度分秒（如有excel里手动添加的经纬度进行转换，页面默认度分秒）
                    if (lcForceProgramming.getLon().contains(":")) {
                        lcForceProgramming.setLon(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLon()));
                    }
                    if (lcForceProgramming.getLat().contains(":")) {
                        lcForceProgramming.setLat(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLat()));
                    }
                }
                if (flag) {
                    importData(dto, lcForceProgramming);
                } else {
                    if (lcForceProgramming.getPlatformId() == null) {
                        importData(dto, lcForceProgramming);
                    }
                }
            }
        }
    }

    @Override
    public void generateForceJson(HttpServletResponse response, Boolean flag, Long forceId) {
        List<LcForceProgrammingListDTO> all = new ArrayList<>();
        List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        for (LcForceProgramming lcForceProgramming : lcForceProgrammings) {
            LcForceProgrammingListDTO lcForceProgrammingListDTO = new LcForceProgrammingListDTO();
            BeanUtils.copyProperties(lcForceProgramming, lcForceProgrammingListDTO);
            //经纬度转度分秒
            if (lcForceProgrammingListDTO.getLon().contains(".")) {
                double lon = Double.parseDouble(lcForceProgrammingListDTO.getLon());
                lcForceProgrammingListDTO.setLon(EarthPositionCalculateUtil.decimalToDms(lon));
            }
            if (lcForceProgrammingListDTO.getLat().contains(".")) {
                double lat = Double.parseDouble(lcForceProgrammingListDTO.getLat());
                lcForceProgrammingListDTO.setLat(EarthPositionCalculateUtil.decimalToDms(lat));
            }
            all.add(lcForceProgrammingListDTO);
        }
        List<LcForceProgrammingListDTO> result = queryForceList(all, forceId, null);
        List<LcForceProgrammingListDTO> finalResult;
        List<LcForceProgrammingListDTO> finalNewList = new ArrayList<>();
        List<LcForceProgramming> lcForceProgrammingsNew = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, forceId)
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        if (forceId != null) {
            for (LcForceProgramming lcForceProgramming : lcForceProgrammingsNew) {
                LcForceProgrammingListDTO programmingListDTO = new LcForceProgrammingListDTO();
                BeanUtils.copyProperties(lcForceProgramming, programmingListDTO);
                finalNewList.add(programmingListDTO);
            }
            List<LcForceProgramming> lcForceProgrammingsParent = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getParentId, forceId)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            for (LcForceProgrammingListDTO programmingListDTO : finalNewList) {
                programmingListDTO.setChildren(CollectionUtils.isEmpty(lcForceProgrammingsParent) ? new ArrayList<>() : result);
            }
        }
        finalResult = CollectionUtils.isEmpty(finalNewList) ? result : finalNewList;
        if (!flag) {
            forceFalse(finalResult);
        }
        // 生成json文件
        String json = JSONObject.toJSONString(finalResult, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue,
                SerializerFeature.WriteDateUseDateFormat);
        String fileName = "force_template_" + UuidUtil.uuid() + ".json";
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            fileWriter.write(json);
            response.setContentType("application/json;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            ServletOutputStream out = response.getOutputStream();
            byte[] buf = json.getBytes();
            out.write(buf);
            out.flush();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Result saveForcePlat(ForcePlatformListDTO dto) {
        List<LcForceScenarioList> list = new ArrayList<>();

        LcForceProgrammingListDTO result = dto.getResult();
        List<LcForceProgrammingListDTO> dtos = new ArrayList<>();
        findLastLevel(result, dtos);

        Map<String, String> map = new HashMap<>();
        for (LcForceProgrammingListDTO programmingListDTO : dtos) {
            List<String> listStr = new ArrayList<>();

            // 循环去根据兵力池数量生成相对平台数量
            Integer platformNum = programmingListDTO.getPlatformNum();
            List<PlatformVo> platformVos = iPlatformService.platformList(dto.getScenarioEditId(), null);
            Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());

            // 生成平台名称不能重复，生成新的
            String genName = iPlatformService.getGenName(platformNames, programmingListDTO.getForceName());
            listStr.add(genName);
            List<PlatformMultiAddForm.PlatformInfo> platformList = new ArrayList<>();
            for (int i = 0; i < platformNum; i++) {
                PlatformAddForm platformAddForm = new PlatformAddForm();
                platformAddForm.setAltitude(new BigDecimal(programmingListDTO.getAlt()));
                platformAddForm.setLatitude(new BigDecimal(programmingListDTO.getLat()));
                platformAddForm.setLongitude(new BigDecimal(programmingListDTO.getLon()));
                platformAddForm.setPlatType(programmingListDTO.getPlatformName());
                platformAddForm.setSide(programmingListDTO.getFormation());
                platformAddForm.setName(genName);
                platformAddForm.setScenarioEditId(dto.getScenarioEditId());
                platformList.add(BeanUtil.copyProperties(platformAddForm, PlatformMultiAddForm.PlatformInfo.class));

                String[] nameArr = genName.split("_");
                String num = nameArr[nameArr.length - 1];
                int nameNum = Integer.parseInt(num) + 1;
                genName = programmingListDTO.getForceName().toLowerCase() + "_" + nameNum;
                listStr.add(genName);
            }
            batchAddPlatform(platformList, dto.getScenarioEditId());

//            // 生成平台名称不能重复，生成新的
//            String genName = iPlatformService.getGenName(platformNames, programmingListDTO.getForceName());
//            listStr.add(genName);
//            for (int i = 0; i < platformNum; i++) {
//                PlatformAddForm platformAddForm = new PlatformAddForm();
//                platformAddForm.setAltitude(new BigDecimal(programmingListDTO.getAlt()));
//                platformAddForm.setLatitude(new BigDecimal(programmingListDTO.getLat()));
//                platformAddForm.setLongitude(new BigDecimal(programmingListDTO.getLon()));
//                platformAddForm.setPlatType(programmingListDTO.getPlatformName());
//                platformAddForm.setSide(programmingListDTO.getFormation());
//                platformAddForm.setName(genName);
//                platformAddForm.setScenarioEditId(dto.getScenarioEditId());
//                iPlatformService.savePlatform(platformAddForm);
//                String[] nameArr = genName.split("_");
//                String num = nameArr[nameArr.length - 1];
//                Integer nameNum = Integer.parseInt(num) + 1;
//                genName = programmingListDTO.getForceName() + "_" + nameNum;
//                listStr.add(genName);
//            }
            if (!CollectionUtils.isEmpty(listStr)) {
                listStr.remove(listStr.size() - 1);
                String sub = String.join(",", listStr);
                map.put(dto.getScenarioId() + "-" + programmingListDTO.getForceId(), sub);
            }
        }
        LcForceScenarioList forceScenarioList = new LcForceScenarioList();
        BeanUtils.copyProperties(result, forceScenarioList);
        list.add(forceScenarioList);
        getForcePlatSave(result.getChildren(), list);
        for (LcForceScenarioList forceScenarioListNew : list) {
            String forceNewId = dto.getScenarioId() + "-" + forceScenarioListNew.getForceId();
            if (map.get(forceNewId) != null) {
                String forceGenId = map.get(forceNewId);
                forceScenarioListNew.setForceGenId(forceGenId);
            }
            forceScenarioListNew.setScenarioId(dto.getScenarioId());
            LcForceScenarioList checkData = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<LcForceScenarioList>()
                    .eq(LcForceScenarioList::getForceId, forceScenarioListNew.getForceId())
                    .eq(LcForceScenarioList::getScenarioId, dto.getScenarioId()));
            if (Objects.nonNull(checkData)) {
                LcForceProgramming forceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getForceId, forceScenarioListNew.getForceId())
                        .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                Integer checkNum = checkData.getPlatformNum();
                Integer oldNum = forceScenarioListNew.getPlatformNum();
                Integer finalNum = checkNum + oldNum;
                if (finalNum > (forceProgramming.getPlatformNum() == null ? 0 : forceProgramming.getPlatformNum())) {
                    forceScenarioListNew.setPlatformNum(forceProgramming.getPlatformNum());
                } else {
                    forceScenarioListNew.setPlatformNum(finalNum);
                }
                if (checkData.getScenarioId().equals(dto.getScenarioId())) {
                    if (checkData.getForceGenId() != null) {
                        String idUpdate = checkData.getForceGenId() + "," + forceScenarioListNew.getForceGenId();
                        forceScenarioListNew.setForceGenId(idUpdate);
                    }
                    forceScenarioListMapper.update(forceScenarioListNew, new LambdaQueryWrapper<LcForceScenarioList>()
                            .eq(LcForceScenarioList::getForceId, forceScenarioListNew.getForceId())
                            .eq(LcForceScenarioList::getScenarioId, forceScenarioListNew.getScenarioId()));
                } else {
                    forceScenarioListMapper.insert(forceScenarioListNew);
                }
            } else {
                forceScenarioListMapper.insert(forceScenarioListNew);
            }
        }
        return Result.success();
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
    public List<LcForcePlatformQueryDTO> listForcePlat(String scenarioEditId, String scenarioId) {
        List<LcForcePlatformQueryDTO> all = new ArrayList<>();
        List<LcForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                .eq(LcForceScenarioList::getScenarioId, scenarioId));
        for (LcForceScenarioList forceScenarioList : forceScenarioLists) {
            LcForcePlatformQueryDTO forcePlatformQueryDTO = new LcForcePlatformQueryDTO();
            BeanUtils.copyProperties(forceScenarioList, forcePlatformQueryDTO);
            all.add(forcePlatformQueryDTO);
        }

        List<PlatformVo> platformVos = iPlatformService.platformList(scenarioEditId, new PlatformListPara());

        List<LcForcePlatformQueryDTO> topList = all.stream().filter(x -> x.getParentId() == 0L).collect(Collectors.toList());
        for (LcForcePlatformQueryDTO forcePlatformQueryDTO : topList) {
            if (forcePlatformQueryDTO.getAttributeList() == null) {
                forcePlatformQueryDTO.setAttributeList(new ArrayList<>());
            }
        }
        List<LcForcePlatformQueryDTO> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(topList)) {
            for (LcForcePlatformQueryDTO forcePlatformQueryDTO : topList) {
                LcForcePlatformQueryDTO children = getChildrenNew(forcePlatformQueryDTO, all, platformVos);
                result.add(children);
            }
        } else {
            List<Long> forceIds = all.stream().map(LcForcePlatformQueryDTO::getForceId).collect(Collectors.toList());
            List<LcForcePlatformQueryDTO> finalList = all.stream().filter(x -> !forceIds.contains(x.getParentId())).collect(Collectors.toList());
            for (LcForcePlatformQueryDTO forcePlatformQueryDTO : finalList) {
                LcForcePlatformQueryDTO children = getChildrenNew(forcePlatformQueryDTO, all, platformVos);
                result.add(children);
            }
        }
        for (LcForcePlatformQueryDTO programmingListDTO : result) {
            updateSumToRootNew(programmingListDTO);
        }
        return result;
    }

    @Override
    public List<ForcePlatformNumDTO> numForcePlat(Long forceId, String type, String scenarioEditId, String scenarioId) {
        List<ForcePlatformNumDTO> list = new ArrayList<>();
        if (type.equals("GROUP")) {
            List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getParentId, forceId)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            List<LcForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                    .eq(LcForceScenarioList::getParentId, forceId)
                    .eq(LcForceScenarioList::getScenarioId, scenarioId));
            if (!CollectionUtils.isEmpty(lcForceProgrammings) && !CollectionUtils.isEmpty(forceScenarioLists)) {
                lcForceProgrammings.forEach(lc -> {
                    List<LcForceScenarioList> collect = forceScenarioLists.stream().filter(x -> x.getForceId().equals(lc.getForceId())).collect(Collectors.toList());
                    collect.forEach(s -> {
                        ForcePlatformNumDTO forcePlatformNumDTO = new ForcePlatformNumDTO();
                        forcePlatformNumDTO.setForceId(lc.getForceId());
                        forcePlatformNumDTO.setForceName(lc.getForceName());
                        forcePlatformNumDTO.setNumber(s.getPlatformNum());
                        forcePlatformNumDTO.setTotal(lc.getPlatformNum());
                        list.add(forcePlatformNumDTO);
                    });
                });
            }
        } else if (type.equals("TROOP")) {
            LcForceProgramming lcForceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getForceId, forceId)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            LcForceScenarioList forceScenarioList = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<LcForceScenarioList>()
                    .eq(LcForceScenarioList::getForceId, forceId)
                    .eq(LcForceScenarioList::getScenarioId, scenarioId));
            if (!Objects.isNull(lcForceProgramming) && !Objects.isNull(forceScenarioList)) {
                ForcePlatformNumDTO forcePlatformNumDTO = new ForcePlatformNumDTO();
                forcePlatformNumDTO.setForceId(lcForceProgramming.getForceId());
                forcePlatformNumDTO.setForceName(lcForceProgramming.getForceName());
                forcePlatformNumDTO.setNumber(forceScenarioList.getPlatformNum());
                forcePlatformNumDTO.setTotal(lcForceProgramming.getPlatformNum());
                list.add(forcePlatformNumDTO);
            }
        }
        return list;
    }

    @Override
    public List<LcModelCategoryFormTreeVo> lcModelTree(ModelTreeForm modelTreeForm) {
        //1.查询topId模型
        ModelCategoryForm categoryFormTop = modelCategoryFormMapper.selectOne(new QueryWrapper<ModelCategoryForm>().lambda()
                .eq(ModelCategoryForm::getCategoryId, modelTreeForm.getTopId())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));

        //2.处理分类树
        List<LcModelCategoryFormTreeVo> modelCategoryFormTree = getModelCategoryFormTree(modelTreeForm, categoryFormTop, true);
        if (modelCategoryFormTree == null) return null;
        //3.拼接模型分类下面的实例模型
        List<LcModelCategoryFormTreeVo> result = new ArrayList<>();
        for (LcModelCategoryFormTreeVo modelCategoryFormTreeVo : modelCategoryFormTree) {
            List<LcModelCategoryFormTreeVo> modelCategoryFormTreeNew = handleParaModuleToTree(
                    modelTreeForm,
                    categoryFormTop,
                    modelCategoryFormTreeVo.getChildren(),
                    modelTreeForm.getTopId(),
                    modelCategoryFormTreeVo.getName()
            );
            LcModelCategoryFormTreeVo modelCategoryFormTreeVo1 = new LcModelCategoryFormTreeVo();
            modelCategoryFormTreeVo1.setName(modelCategoryFormTreeVo.getName());
            modelCategoryFormTreeVo1.setChildren(new ArrayList<>(modelCategoryFormTreeNew));
            result.add(modelCategoryFormTreeVo1);
        }
        result.sort(Comparator.comparing(r -> "其他".equals(r.getName()) ? "\uFFFF" + r.getName() : r.getName()));
        List<LcModelCategoryFormTreeVo> selectList;
        if (com.vire.code.utils.StringUtils.isNoneBlank(modelTreeForm.getCountrySelect())) {
            selectList = result.stream().filter(obj -> modelTreeForm.getCountrySelect().equals(obj.getName())).collect(Collectors.toList());
        } else {
            selectList = result;
        }
        //modelCategoryFormTree = handleParaModuleToTree(modelTreeForm, categoryFormTop, modelCategoryFormTree, modelTreeForm.getTopId());
        if (com.vire.code.utils.StringUtils.isBlank(modelTreeForm.getPlatformSelect())) {
            return selectList;
        } else {
            //4.内存处理搜索框模糊搜索
            List<LcModelCategoryFormTreeVo> tree = new ArrayList<>();
            if (!CollectionUtils.isEmpty(selectList)) {
                for (LcModelCategoryFormTreeVo categoryFormTreeVo : selectList) {
                    LcModelCategoryFormTreeVo matchingNodes = findMatchingNodes(categoryFormTreeVo, modelTreeForm.getPlatformSelect());
                    if (Objects.nonNull(matchingNodes)) {
                        tree.add(matchingNodes);
                    }
                }
            }
            return tree;
        }
    }

    @Override
    public List<LcForceModelDetailDTO> lcModelById(String platformName) {
        List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getPlatformName, platformName)
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        List<LcForceModelDetailDTO> childList = new ArrayList<>();
        for (LcForceProgramming lcForceProgramming : lcForceProgrammings) {
            LcForceModelDetailDTO lcForceModelDetailDTO = new LcForceModelDetailDTO();
            BeanUtils.copyProperties(lcForceProgramming, lcForceModelDetailDTO);
            childList.add(lcForceModelDetailDTO);
        }
        LcForceModelDetailDTO lcForceModelDetailDTO = modelParentId(childList);

        return lcForceModelDetailDTO.getChildren();
    }

    @Override
    public Set<Long> delForcePlat(Long forceId, String forceName, String scenarioId, String scenarioEditId) {
        LcForceScenarioList forceScenarioList = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<LcForceScenarioList>()
                .eq(LcForceScenarioList::getForceId, forceId)
                .eq(LcForceScenarioList::getScenarioId, scenarioId));

        Set<Long> result = new LinkedHashSet<>();

        if (!StringUtils.isBlank(forceName) && forceScenarioList.getType().equals("TROOP")) {
            result.add(forceId);
            List<String> nameList = Arrays.asList(forceScenarioList.getForceGenId().split(","));
            List<String> filterList = nameList.stream().filter(x -> x.equals(forceName)).collect(Collectors.toList());
            // 批量删除平台
            PlatformDeleteBatchPara platformDeleteBatchPara = new PlatformDeleteBatchPara();
            platformDeleteBatchPara.setScenarioEditId(scenarioEditId);
            platformDeleteBatchPara.setPlatformNames(filterList);
            iPlatformService.deletePlatformBatch(platformDeleteBatchPara);

            if (StringUtils.isBlank(forceScenarioList.getForceGenId()) || nameList.size() == 1) {
                forceScenarioListMapper.delete(new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getForceId, forceScenarioList.getForceId())
                        .eq(LcForceScenarioList::getScenarioId, forceScenarioList.getScenarioId()));

                LcForceScenarioList forceScenarioListUp = new LcForceScenarioList();
                forceScenarioListUp.setPlatformNum(0);
                forceScenarioListMapper.update(forceScenarioListUp, new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getForceId, forceScenarioList.getParentId())
                        .eq(LcForceScenarioList::getScenarioId, scenarioId));
            } else {
                List<String> updateGenId = nameList.stream().filter(x -> !x.equals(forceName)).collect(Collectors.toList());
                forceScenarioList.setForceGenId(String.join(",", updateGenId));
                forceScenarioList.setPlatformNum(forceScenarioList.getPlatformNum() - 1);
                forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getForceId, forceId)
                        .eq(LcForceScenarioList::getScenarioId, scenarioId));
            }
        } else {
            Set<LcForceScenarioList> forceScenarioListSet = new LinkedHashSet<>();
            getChildrenForceIdNew(forceScenarioList.getForceId(), forceScenarioListSet);
            LcForceScenarioList forceScenarioListNew = new LcForceScenarioList();
            BeanUtils.copyProperties(forceScenarioList, forceScenarioListNew);
            forceScenarioListSet.add(forceScenarioListNew);
            for (LcForceScenarioList forceScenarioList1 : forceScenarioListSet) {
                result.add(forceScenarioList1.getForceId());
                if (forceScenarioList1.getType().equals("TROOP")) {
                    List<String> nameList = Arrays.asList(forceScenarioList1.getForceGenId().split(","));
                    // 批量删除平台
                    PlatformDeleteBatchPara platformDeleteBatchPara = new PlatformDeleteBatchPara();
                    platformDeleteBatchPara.setScenarioEditId(scenarioEditId);
                    platformDeleteBatchPara.setPlatformNames(nameList);
                    iPlatformService.deletePlatformBatch(platformDeleteBatchPara);
                }
                forceScenarioListMapper.delete(new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getForceId, forceScenarioList1.getForceId())
                        .eq(LcForceScenarioList::getScenarioId, forceScenarioList1.getScenarioId()));

                if (forceScenarioList1.getParentId() != 0L) {
                    LcForceScenarioList forceScenarioListUp = new LcForceScenarioList();
                    forceScenarioListUp.setPlatformNum(0);
                    forceScenarioListMapper.update(forceScenarioListUp, new LambdaQueryWrapper<LcForceScenarioList>()
                            .eq(LcForceScenarioList::getForceId, forceScenarioList1.getParentId())
                            .eq(LcForceScenarioList::getScenarioId, scenarioId));
                }
            }
        }
        return result;
    }

    @Override
    public void exportScenarioJson(HttpServletResponse response, Boolean flag, Long forceId, String scenarioId) {
        List<LcForceProgrammingListDTO> all = new ArrayList<>();
        List<LcForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                .eq(LcForceScenarioList::getScenarioId, scenarioId));
        for (LcForceScenarioList forceScenarioList : forceScenarioLists) {
            LcForceProgrammingListDTO lcForceProgrammingListDTO = new LcForceProgrammingListDTO();
            BeanUtils.copyProperties(forceScenarioList, lcForceProgrammingListDTO);
            all.add(lcForceProgrammingListDTO);
        }
        List<LcForceProgrammingListDTO> result = queryForceList(all, forceId, null);
        List<LcForceProgrammingListDTO> finalResult;
        List<LcForceProgrammingListDTO> finalNewList = new ArrayList<>();
        List<LcForceScenarioList> forceScenarioLists1 = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                .eq(LcForceScenarioList::getForceId, forceId)
                .eq(LcForceScenarioList::getScenarioId, scenarioId));
        if (forceId != null) {
            for (LcForceScenarioList forceScenarioList : forceScenarioLists1) {
                LcForceProgrammingListDTO programmingListDTO = new LcForceProgrammingListDTO();
                BeanUtils.copyProperties(forceScenarioList, programmingListDTO);
                finalNewList.add(programmingListDTO);
            }
            List<LcForceScenarioList> lcForceProgrammingsParent = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                    .eq(LcForceScenarioList::getParentId, forceId)
                    .eq(LcForceScenarioList::getScenarioId, scenarioId));
            for (LcForceProgrammingListDTO programmingListDTO : finalNewList) {
                programmingListDTO.setChildren(CollectionUtils.isEmpty(lcForceProgrammingsParent) ? new ArrayList<>() : result);
            }
        }
        if (flag) {
            finalResult = CollectionUtils.isEmpty(finalNewList) ? result : finalNewList;
        } else {
            finalResult = CollectionUtils.isEmpty(finalNewList) ? result : finalNewList;
            forceFalse(finalResult);
        }
        String json = JSONObject.toJSONString(finalResult, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue,
                SerializerFeature.WriteDateUseDateFormat);
        String fileName = "force_scenario_template.json";
        try (FileWriter fileWriter = new FileWriter(fileName)) {
            fileWriter.write(json);
            response.setContentType("application/json;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            ServletOutputStream out = response.getOutputStream();
            byte[] buf = json.getBytes();
            out.write(buf);
            out.flush();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SneakyThrows
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file) {
        List<LcForceProgrammingImportDTO> importForceList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, LcForceProgrammingImportDTO.class);
        //List<LcForceAttributeImportDTO> importAttributeList = ExcelUtil.importExcelToObject(file.getInputStream(), 1, 1, LcForceAttributeImportDTO.class);

        Map<String, Long> idMap = new HashMap<>();
        for (int i = 0; i < importForceList.size(); i++) {
            idMap.put(genPath(importForceList, i), UuidUtil.uuid());
        }

        // 将属性与兵力属性关联起来
//        for (LcForceAttributeImportDTO lcForceAttributeImportDTO : importAttributeList) {
//            List<LcForceProgrammingImportDTO> collect = importForceList.stream().filter(x -> x.getForceName().equals(lcForceAttributeImportDTO.getForceName())).collect(Collectors.toList());
//            String parentName = CollectionUtils.isEmpty(collect) ? null : collect.get(collect.size() - 1).getTmpPath();
//            String newParenName = lcForceAttributeImportDTO.getForceName() + "," + parentName;
//            lcForceAttributeImportDTO.setForceId(idMap.get(newParenName));
//        }

        // 监测导入数据的父类
//        for (LcForceProgrammingImportDTO lcForceProgrammingImportDTO : importForceList) {
//            String parentPath = lcForceProgrammingImportDTO.getTmpPath();
//            String newForceName = lcForceProgrammingImportDTO.getForceName() + "," + parentPath;
//            lcForceProgrammingImportDTO.setForceId(idMap.get(newForceName));
//            if (StringUtils.isNotBlank(parentPath)) {
//                Long parentId = idMap.get(parentPath);
//                if (Objects.isNull(parentId)) {
//                    // 检查数据库中是否存在，不存在则报错
//                    Long parentId1 = findParentId(parentPath, lcForceProgrammingImportDTO.getForceName());
//                    lcForceProgrammingImportDTO.setForceName(genName(parentId1, lcForceProgrammingImportDTO.getForceName(), "copy"));
//                    lcForceProgrammingImportDTO.setParentId(parentId1);
//                } else {
//                    lcForceProgrammingImportDTO.setParentId(parentId);
//                }
//            } else {
//                // 检查数据库中是否存在同名根目录，否则改名
//                lcForceProgrammingImportDTO.setForceName(genName(0L, lcForceProgrammingImportDTO.getForceName(), "copy"));
//                lcForceProgrammingImportDTO.setParentId(0L);
//            }
//        }
//        ModelLibrary library = modelLibraryMapper.selectOne(new LambdaQueryWrapper<ModelLibrary>().eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
//                .eq(ModelLibrary::getName, "示例模型库"));
//        if (Objects.isNull(library)) {
//            throw new ServiceException("示例模型库不存在");
//        }
//
//        List<LcForceProgrammingImportDTO> collect2 = importForceList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
//                new TreeSet<>(Comparator.comparingLong(LcForceProgrammingImportDTO::getForceId))), LinkedList::new));
//        for (LcForceProgrammingImportDTO lcForceProgrammingImportDTO : collect2) {
//            LcForceProgramming lcForceProgramming = new LcForceProgramming();
//            BeanUtils.copyProperties(lcForceProgrammingImportDTO, lcForceProgramming);
//
//            if (!StringUtils.isEmpty(lcForceProgrammingImportDTO.getInfrastructure())) {
//                lcForceProgramming.setInfrastructure(lcForceProgrammingImportDTO.getInfrastructure().equals("是") ? "0" : "1");
//            }
//            lcForceProgramming.setType(LcForceTypeEnum.getForceTypeEnumByMsg(lcForceProgrammingImportDTO.getType()));
//            lcForceProgramming.setFormation(FormationEnum.getFormationEnumByMsg(lcForceProgrammingImportDTO.getFormation()));
//            //经纬度转度分秒（如有excel里手动添加的经纬度进行转换，页面默认度分秒）
//            if (lcForceProgramming.getLon().contains(":")) {
//                lcForceProgramming.setLon(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLon()));
//            }
//            if (lcForceProgramming.getLat().contains(":")) {
//                lcForceProgramming.setLat(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLat()));
//            }
//            // 需要考虑是否存在，存在则复制
//
//            // 示例模型库
//            ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>()
//                    .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
//                    .eq(ParaModule::getModule, lcForceProgramming.getPlatformName())
//                    .eq(ParaModule::getLibraryId, library.getId()));
//            if (Objects.nonNull(paraModule)) {
//                lcForceProgramming.setPlatformId(String.valueOf(paraModule.getId()));
//                lcForceProgramming.setPlatformType(paraModule.getClassification());
//            }
//
//            Resource resource = resourceMapper.selectOne(new LambdaQueryWrapper<Resource>()
//                    .eq(Resource::getName, lcForceProgramming.getResource3dName()));
//            if (Objects.nonNull(resource)) {
//                lcForceProgramming.setResource3dId(String.valueOf(resource.getId()));
//                lcForceProgramming.setResource3d(String.valueOf(resource.getFileId()));
//            }
//            lcForceProgramming.setUserId(LoginUtil.currentUserId());
//            lcForceProgrammingMapper.insert(lcForceProgramming);
//        }
//        for (LcForceAttributeImportDTO lcForceAttributeImportDTO : importAttributeList) {
//            LcForceAttribute lcForceAttribute = new LcForceAttribute();
//            BeanUtils.copyProperties(lcForceAttributeImportDTO, lcForceAttribute);
//            lcForceAttribute.setKeyType("文本");
//            lcForceAttributeMapper.insert(lcForceAttribute);
//        }

    }

    @SneakyThrows
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel2(MultipartFile file) {
        List<LcForceProgrammingImportDTO> importForceList = ExcelUtil.importExcelToObject(file.getInputStream(), 0, 1, LcForceProgrammingImportDTO.class);

        ModelLibrary library = modelLibraryMapper.selectOne(new LambdaQueryWrapper<ModelLibrary>().eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getName, "示例模型库"));
        if (Objects.isNull(library)) {
            throw new ServiceException("示例模型库不存在");
        }
        Map<Long, Long> idMap = new HashMap<>();
        for (LcForceProgrammingImportDTO dto : importForceList) {
            idMap.put(Long.parseLong(dto.getForceId()), UuidUtil.uuid());
        }

        // 根据用户查询数据
        List<LcForceProgramming> finalForce = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        if (CollectionUtils.isEmpty(finalForce)) {
            for (LcForceProgrammingImportDTO lcForceProgrammingImportDTO : importForceList) {

                LcForceProgramming lcForceProgramming = new LcForceProgramming();
                BeanUtils.copyProperties(lcForceProgrammingImportDTO, lcForceProgramming);

                if (!StringUtils.isEmpty(lcForceProgrammingImportDTO.getInfrastructure())) {
                    lcForceProgramming.setInfrastructure(lcForceProgrammingImportDTO.getInfrastructure().equals("是") ? "0" : "1");
                }
                lcForceProgramming.setType(LcForceTypeEnum.getForceTypeEnumByMsg(lcForceProgrammingImportDTO.getType()));
                lcForceProgramming.setFormation(FormationEnum.getFormationEnumByMsg(lcForceProgrammingImportDTO.getFormation()));
                //经纬度转度分秒（如有excel里手动添加的经纬度进行转换，页面默认度分秒）
                if (lcForceProgramming.getLon().contains(":")) {
                    lcForceProgramming.setLon(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLon()));
                }
                if (lcForceProgramming.getLat().contains(":")) {
                    lcForceProgramming.setLat(EarthPositionCalculateUtil.dmsToDecimal(lcForceProgramming.getLat()));
                }

                // 示例模型库
                ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>()
                        .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                        .eq(ParaModule::getModule, lcForceProgramming.getPlatformName())
                        .eq(ParaModule::getLibraryId, library.getId()));
                if (Objects.nonNull(paraModule)) {
                    lcForceProgramming.setPlatformId(String.valueOf(paraModule.getId()));
                    lcForceProgramming.setPlatformType(paraModule.getClassification());
                }

                Resource resource = resourceMapper.selectOne(new LambdaQueryWrapper<Resource>()
                        .eq(Resource::getName, lcForceProgramming.getResource3dName()));
                if (Objects.nonNull(resource)) {
                    lcForceProgramming.setResource3dId(String.valueOf(resource.getId()));
                    lcForceProgramming.setResource3d(String.valueOf(resource.getFileId()));
                }
                lcForceProgramming.setUserId(LoginUtil.currentUserId());
                String forceId;
                if (lcForceProgrammingImportDTO.getForceId().contains(".")) {
                    forceId = lcForceProgrammingImportDTO.getForceId().split("\\.")[0];
                } else {
                    forceId = lcForceProgrammingImportDTO.getForceId();
                }

                String parentId;
                if (lcForceProgrammingImportDTO.getParentId().contains(".")) {
                    parentId = lcForceProgrammingImportDTO.getParentId().split("\\.")[0];
                } else {
                    parentId = lcForceProgrammingImportDTO.getParentId();
                }
                long forceIdLong = Long.parseLong(forceId);
                long parentIdLong = Long.parseLong(parentId);

                LcForceProgramming checkForce = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getForceId, forceIdLong)
                        .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

                LcForceProgramming checkForceNew = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getForceId, forceIdLong));
                if (Objects.nonNull(checkForceNew)) {
                    forceIdLong = idMap.get(forceIdLong);
                    if (parentIdLong != 0L) {
                        parentIdLong = idMap.get(parentIdLong);
                    }
                }
                lcForceProgramming.setForceId(forceIdLong);
                lcForceProgramming.setParentId(parentIdLong);

                if (Objects.isNull(checkForce)) {
                    lcForceProgrammingMapper.insert(lcForceProgramming);
                } else {
                    lcForceProgrammingMapper.update(lcForceProgramming, new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getForceId, lcForceProgramming.getForceId()));
                }
            }
        } else {
            // excel 树形列表
            List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree = TreeUtil.listToTree(importForceList,
                    LcForceProgrammingImportDTO::getForceId, LcForceProgrammingImportDTO::getParentId);
            // 数据库查询 树形列表
            List<TreeUtil.Node<LcForceProgramming>> forceTree = TreeUtil.listToTree(finalForce,
                    LcForceProgramming::getForceId, LcForceProgramming::getParentId);

            List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree2 = new ArrayList<>(excelTree);
            List<TreeUtil.Node<LcForceProgramming>> forceTree2 = new ArrayList<>(forceTree);
            // 整理成树形结构，对比差异，进行更新
            List<TreeUtil.Node<LcForceProgramming>> mergedTree = compareAndUpdate(excelTree, forceTree, idMap, excelTree2, forceTree2, importForceList);
            List<LcForceProgramming> finalForceProgrammings = new ArrayList<>();
            mergeDataList(mergedTree, finalForceProgrammings);

            for (LcForceProgramming finalForceProgramming : finalForceProgrammings) {
                LcForceProgramming checkForce = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getForceId, finalForceProgramming.getForceId())
                        .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

                if (Objects.isNull(checkForce)) {
                    LcForceProgramming checkName = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getForceId, finalForceProgramming.getForceId()));
                    if (!Objects.isNull(checkName)) {
                        Long newForceId = idMap.get(checkName.getForceId());
                        finalForceProgramming.setForceId(newForceId);
                    }
                    lcForceProgrammingMapper.insert(finalForceProgramming);
                } else {
                    lcForceProgrammingMapper.update(finalForceProgramming, new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getForceId, finalForceProgramming.getForceId()));
                }
            }
        }

    }

    @Override
    public void editPlatformLocation(EditPlatformLocationPara editPlatformLocationPara) {
        LcForceProgramming lcForceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, editPlatformLocationPara.getForceId()));

        List<EditPlatformLocationPara.Param> params = editPlatformLocationPara.getParams();
        for (EditPlatformLocationPara.Param param : params) {
            if (param.getParamName().equals("longitude")) {
                lcForceProgramming.setLon(param.getValue());
            }
            if (param.getParamName().equals("latitude")) {
                lcForceProgramming.setLat(param.getValue());
            }
            if (param.getParamName().equals("altitude")) {
                String altStr = param.getValue();
                String alt;
                if (altStr.contains(" ")) {
                    alt = altStr.split(" ")[0];
                } else {
                    alt = altStr;
                }
                lcForceProgramming.setAlt(alt);
            }
        }
        lcForceProgrammingMapper.update(lcForceProgramming, new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getForceId, editPlatformLocationPara.getForceId()));
    }

    private List<TreeUtil.Node<LcForceProgramming>> compareAndUpdate(List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree,
                                                                     List<TreeUtil.Node<LcForceProgramming>> forceTree,
                                                                     Map<Long, Long> idMap,
                                                                     List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree2,
                                                                     List<TreeUtil.Node<LcForceProgramming>> forceTree2,
                                                                     List<LcForceProgrammingImportDTO> importForceList) {
        List<TreeUtil.Node<LcForceProgramming>> result = new ArrayList<>();
        for (TreeUtil.Node<LcForceProgrammingImportDTO> excelNode : excelTree) {
            syncNode(excelNode, forceTree, result, idMap, excelTree2, forceTree2, importForceList);
        }
        return result;
    }

    private void syncNode(TreeUtil.Node<LcForceProgrammingImportDTO> excelNode,
                          List<TreeUtil.Node<LcForceProgramming>> forceTree,
                          List<TreeUtil.Node<LcForceProgramming>> result,
                          Map<Long, Long> idMap,
                          List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree,
                          List<TreeUtil.Node<LcForceProgramming>> forceTree2,
                          List<LcForceProgrammingImportDTO> importForceList) {
        String nodeName = excelNode.getNodeValue().getForceName();

        TreeUtil.Node<LcForceProgramming> targetNode = forceTree.stream().filter(f -> f.getNodeValue().getForceName().equals(nodeName) &&
                f.getNodeValue().getUserId().equals(LoginUtil.currentUserId())).findFirst().orElse(null);
        if (targetNode != null) {
            List<TreeUtil.Node<LcForceProgramming>> mergedChildren = compareAndUpdate(excelNode.getChildren(),
                    targetNode.getChildren(), idMap, excelTree, forceTree2, importForceList);
            targetNode.setChildren(mergedChildren);
            result.add(targetNode);
        } else {

            TreeUtil.Node<LcForceProgramming> newNode = createNewNode(excelNode, idMap, excelTree, forceTree2);
            result.add(newNode);
        }
    }

    private static void findDiffExcelParentId(List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree,
                                              TreeUtil.Node<LcForceProgrammingImportDTO> excelNode,
                                              List<LcForceLevelNameDTO> dtos,
                                              int i) {
        for (TreeUtil.Node<LcForceProgrammingImportDTO> lcForceProgrammingImportDTONode : excelTree) {
            String parentId = excelNode.getNodeValue().getParentId();
            if (lcForceProgrammingImportDTONode.getNodeValue().getForceId().equals(parentId)) {
                i += 1;
                LcForceLevelNameDTO dto = new LcForceLevelNameDTO();
                dto.setForceName(lcForceProgrammingImportDTONode.getNodeValue().getForceName());
                dto.setLevel(i);
                dtos.add(dto);
            } else {
                findDiffExcelParentId(lcForceProgrammingImportDTONode.getChildren(), excelNode, dtos, i + 1);
            }
        }
    }

    private static Long findParentId1(LcForceLevelNameDTO dto,
                                      TreeUtil.Node<LcForceProgramming> lcForceProgrammingNode,
                                      int currLevel) {
        if (currLevel == dto.getLevel() - 1 && lcForceProgrammingNode.getNodeValue().getForceName().equals(dto.getForceName())) {
            return lcForceProgrammingNode.getNodeValue().getForceId();
        }
        for (TreeUtil.Node<LcForceProgramming> child : lcForceProgrammingNode.getChildren()) {
            findParentId1(dto, child, currLevel + 1);
        }
        return null;
    }

    private static TreeUtil.Node<LcForceProgramming> createNewNode(TreeUtil.Node<LcForceProgrammingImportDTO> excelNode,
                                                                   Map<Long, Long> idMap,
                                                                   List<TreeUtil.Node<LcForceProgrammingImportDTO>> excelTree,
                                                                   List<TreeUtil.Node<LcForceProgramming>> forceTree2) {
        List<LcForceProgramming> programmings = new ArrayList<>();
        LcForceProgramming lcForceProgramming = new LcForceProgramming();
        LcForceProgrammingImportDTO nodeValue = excelNode.getNodeValue();
        BeanUtil.copyProperties(nodeValue, lcForceProgramming);
        lcForceProgramming.setForceId(idMap.get(Long.parseLong(nodeValue.getForceId())));

        List<LcForceLevelNameDTO> dtos = new ArrayList<>();
        int i = 0;
        findDiffExcelParentId(excelTree, excelNode, dtos, i);

        Long parentId1 = null;
        for (TreeUtil.Node<LcForceProgramming> lcForceProgrammingNode : forceTree2) {
            for (LcForceLevelNameDTO dto : dtos) {
                int currLevel = 0;
                parentId1 = findParentId1(dto, lcForceProgrammingNode, currLevel);
            }
        }
        Long newId = idMap.get(Long.parseLong(nodeValue.getParentId()));
        lcForceProgramming.setParentId(
                parentId1 == null ?
                        newId == null ? 0 : newId :
                        parentId1);
        lcForceProgramming.setUserId(LoginUtil.currentUserId());
        lcForceProgramming.setType(LcForceTypeEnum.getForceTypeEnumByMsg(excelNode.getNodeValue().getType()));
        lcForceProgramming.setFormation(FormationEnum.getFormationEnumByMsg(excelNode.getNodeValue().getFormation()));
        programmings.add(lcForceProgramming);
        List<TreeUtil.Node<LcForceProgramming>> nodeList = TreeUtil.listToTree(programmings, LcForceProgramming::getId, LcForceProgramming::getParentId);
        TreeUtil.Node<LcForceProgramming> newNode = nodeList.get(0);
        List<TreeUtil.Node<LcForceProgramming>> newChildren = excelNode.getChildren().stream().map(node ->
                LcForceProgrammingServiceImpl.createNewNode(node, idMap, excelTree, forceTree2)).collect(Collectors.toList());

        newNode.setChildren(newChildren);
        return newNode;
    }

    /**
     * 根据数形式平铺成list
     *
     * @param mergedTree
     * @param finalForceProgrammings
     */
    private void mergeDataList(List<TreeUtil.Node<LcForceProgramming>> mergedTree, List<LcForceProgramming> finalForceProgrammings) {
        for (TreeUtil.Node<LcForceProgramming> lcForceProgrammingNode : mergedTree) {
            if (CollectionUtils.isEmpty(lcForceProgrammingNode.getChildren())) {
                finalForceProgrammings.add(lcForceProgrammingNode.getNodeValue());
            } else {
                finalForceProgrammings.add(lcForceProgrammingNode.getNodeValue());
                mergeDataList(lcForceProgrammingNode.getChildren(), finalForceProgrammings);
            }
        }
    }

    private Long findParentId(String parentPath, String name) {
        String[] split = parentPath.split(",");
        List<String> strings = Arrays.asList(split);
        Long parentId = 0L;
        for (int i = strings.size() - 1; i >= 0; i--) {
            LcForceProgramming lcForceProgramming = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getForceName, strings.get(i))
                    .eq(LcForceProgramming::getParentId, parentId)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            if (Objects.isNull(lcForceProgramming)) {
                throw new ServiceException(String.format("未在数据库中找到数据[%s]的父类", name));
            }
            parentId = lcForceProgramming.getForceId();
        }
        return parentId;
    }

    private String genName(Long parentId, String name, String attach) {
        String tmpName = null;
        Integer count;
        do {
            tmpName = StringUtils.isBlank(tmpName) ? name : tmpName + "_" + attach;
            count = lcForceProgrammingMapper.selectCount(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getForceName, tmpName)
                    .eq(LcForceProgramming::getParentId, parentId)
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        } while (count > 0);
        return tmpName;
    }

    /**
     * 填充全路径
     *
     * @param dtos
     * @param i
     * @return
     */
    private String genPath(List<LcForceProgrammingImportDTO> dtos, int i) {
        LcForceProgrammingImportDTO dto = dtos.get(i);
        String parentName = dto.getParentName();
        List<LcForceProgrammingImportDTO> forceScenarioImportDTOS = dtos.subList(0, i);
        StringBuilder parentBuilder = new StringBuilder();
        int prefixIndex = forceScenarioImportDTOS.size() - 1;
        while (StringUtils.isNotBlank(parentName)) {
            LcForceProgrammingImportDTO forceScenarioImportDTO = null;
            // 从上一次获取到的地方往上找
            for (int k = prefixIndex; k >= 0; k--) {
                LcForceProgrammingImportDTO dto1 = forceScenarioImportDTOS.get(k);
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

    @Override
    public void exportExcel(HttpServletResponse response, boolean flag, Long forceId) {
        try {
            List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));

            Map<Long, List<LcForceProgramming>> parentIdMap = lcForceProgrammings.stream().collect(Collectors.groupingBy(LcForceProgramming::getParentId));
            Map<Long, LcForceProgramming> idMap = lcForceProgrammings.stream().collect(Collectors.toMap(LcForceProgramming::getForceId, a -> a, (a1, a2) -> a2));

            List<LcForceProgramming> rootList = new ArrayList<>();
            // 筛选指定forceId的数据
            if (Objects.nonNull(forceId)) {
                List<LcForceProgramming> tmpList = lcForceProgrammings.stream()
                        .filter(forceScenarioList -> forceScenarioList.getForceId().equals(forceId)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(tmpList)) {
                    LcForceProgramming targetForce = tmpList.get(0);
                    rootList.add(targetForce);
                }
            } else {
                rootList = parentIdMap.get(0L);
            }

            List<LcForceProgrammingReportDTO> reportDTOList = new ArrayList<>();
            traverse(parentIdMap, idMap, rootList, reportDTOList);

//            List<Long> forceIds = reportDTOList.stream().map(LcForceProgrammingReportDTO::getForceId).collect(Collectors.toList());
//            List<LcForceAttribute> lcForceAttributes = lcForceAttributeMapper.selectList(new LambdaQueryWrapper<LcForceAttribute>().in(CollectionUtil.isNotEmpty(forceIds), LcForceAttribute::getForceId, forceIds));
//
//            List<LcForceAttributeReportDTO> attributeReportDTOS = new ArrayList<>();
//            for (LcForceAttribute lcForceAttribute : lcForceAttributes) {
//                LcForceAttributeReportDTO lcForceAttributeReportDTO = new LcForceAttributeReportDTO();
//                BeanUtils.copyProperties(lcForceAttribute, lcForceAttributeReportDTO);
//
//                LcForceProgramming lcForceProgramming1 = idMap.get(lcForceAttribute.getForceId());
//                if (Objects.nonNull(lcForceProgramming1)) {
//                    lcForceAttributeReportDTO.setForceName(lcForceProgramming1.getForceName());
//                }
//                attributeReportDTOS.add(lcForceAttributeReportDTO);
//            }

            String fileName = "force_template";
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename= " + fileName + UuidUtil.uuid() + ".xlsx");

            ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();

            WriteSheet writeSheet = EasyExcel.writerSheet("兵力编成").head(LcForceProgrammingReportDTO.class).build();
            excelWriter.write(reportDTOList, writeSheet);
            // WriteSheet writeSheet1 = EasyExcel.writerSheet("属性").head(LcForceAttributeReportDTO.class).build();
            //excelWriter.write(attributeReportDTOS, writeSheet1);
            excelWriter.finish();
            excelWriter.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void traverse(Map<Long, List<LcForceProgramming>> childrenMap, Map<Long, LcForceProgramming> idMap, List<LcForceProgramming> tmpList, List<LcForceProgrammingReportDTO> reportDTOList) {
        if (CollectionUtil.isEmpty(tmpList)) {
            return;
        }

        for (LcForceProgramming forceProgramming : tmpList) {
            LcForceProgrammingReportDTO lcForceProgrammingReportDTO = new LcForceProgrammingReportDTO();
            BeanUtils.copyProperties(forceProgramming, lcForceProgrammingReportDTO);
            if (!StringUtils.isBlank(forceProgramming.getInfrastructure())) {
                lcForceProgrammingReportDTO.setInfrastructure(forceProgramming.getInfrastructure().equals("0") ? "是" : "否");
            }
            lcForceProgrammingReportDTO.setType(LcForceTypeEnum.getForceTypeEnumByCode(forceProgramming.getType()));
            lcForceProgrammingReportDTO.setFormation(FormationEnum.getFormationEnumByCode(forceProgramming.getFormation()));
            if (forceProgramming.getParentId() != 0L) {
                lcForceProgrammingReportDTO.setParentName(idMap.get(forceProgramming.getParentId()).getForceName());
            }
            //经纬度转度分秒
            if (lcForceProgrammingReportDTO.getLon().contains(".")) {
                double lon = Double.parseDouble(lcForceProgrammingReportDTO.getLon());
                lcForceProgrammingReportDTO.setLon(EarthPositionCalculateUtil.decimalToDms(lon));
            }
            if (lcForceProgrammingReportDTO.getLat().contains(".")) {
                double lat = Double.parseDouble(lcForceProgrammingReportDTO.getLat());
                lcForceProgrammingReportDTO.setLat(EarthPositionCalculateUtil.decimalToDms(lat));
            }
            lcForceProgrammingReportDTO.setForceId(String.valueOf(forceProgramming.getForceId()));
            lcForceProgrammingReportDTO.setParentId(String.valueOf(forceProgramming.getParentId()));
            reportDTOList.add(lcForceProgrammingReportDTO);

            traverse(childrenMap, idMap, childrenMap.get(forceProgramming.getForceId()), reportDTOList);
        }
    }

    /**
     * 根据当前数据往上查询父级信息
     *
     * @param result
     * @return
     */
    private LcForceModelDetailDTO modelParentId(List<LcForceModelDetailDTO> result) {
        int num = 0;
        List<LcForceModelDetailDTO> list = new ArrayList<>();

        for (LcForceModelDetailDTO lcForceModelDetailDTO : result) {
            if (lcForceModelDetailDTO.getParentId().equals(0L)) {
                /*return result.get(0);*/
                num++;
                List<LcForceModelDetailDTO> children = lcForceModelDetailDTO.getChildren();
                list.addAll(children);

            }
        }
        if (num >= result.size()) {
            LcForceModelDetailDTO lcForceModelDetailDTO = new LcForceModelDetailDTO();
            lcForceModelDetailDTO.setChildren(result);
            return lcForceModelDetailDTO;
        } else {
            result.addAll(list);
            result = result.stream().filter(x -> x.getParentId() != 0).collect(Collectors.toList());
        }
        Map<Long, List<LcForceModelDetailDTO>> map = result.stream().collect(Collectors.groupingBy(LcForceModelDetailDTO::getParentId));
        List<LcForceModelDetailDTO> parList = new ArrayList<>();
        for (Map.Entry<Long, List<LcForceModelDetailDTO>> longListEntry : map.entrySet()) {
            List<LcForceModelDetailDTO> value = longListEntry.getValue();

            LcForceProgramming byParentId = lcForceProgrammingMapper.selectOne(new LambdaQueryWrapper<LcForceProgramming>()
                    .eq(LcForceProgramming::getForceId, value.get(0).getParentId())
                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
            LcForceModelDetailDTO lcForceModelDetailDTO2 = new LcForceModelDetailDTO();
            BeanUtils.copyProperties(byParentId, lcForceModelDetailDTO2);
            lcForceModelDetailDTO2.setChildren(value);
            parList.add(lcForceModelDetailDTO2);
        }
        return modelParentId(parList);
    }

    /**
     * 部署后兵力编成递归获取树形结构
     *
     * @param entity
     * @param list
     * @return
     */
    private LcForcePlatformQueryDTO getChildrenNew(LcForcePlatformQueryDTO entity, List<LcForcePlatformQueryDTO> list, List<PlatformVo> platformVos) {
        LcForcePlatformQueryDTO forcePlatformQueryDTO = new LcForcePlatformQueryDTO();
        try {
            BeanUtils.copyProperties(entity, forcePlatformQueryDTO);
            List<LcForcePlatformQueryDTO> childList = new ArrayList<>();
            for (LcForcePlatformQueryDTO listDTO : list) {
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
                            LcForcePlatformQueryDTO forcePlatformQueryDTO1 = new LcForcePlatformQueryDTO();
                            BeanUtils.copyProperties(listDTO, forcePlatformQueryDTO1);
                            forcePlatformQueryDTO1.setForceName(s);
                            forcePlatformQueryDTO1.setPlatformNum(1);
                            childList.add(forcePlatformQueryDTO1);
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
            List<LcForcePlatformQueryDTO> finalList = new ArrayList<>();
            for (LcForcePlatformQueryDTO dto : childList) {
                List<LcForceAttribute> lcForceAttributes = lcForceAttributeMapper.selectList(new LambdaQueryWrapper<LcForceAttribute>()
                        .eq(LcForceAttribute::getForceId, dto.getForceId()));

                List<LcForcePlatformQueryDTO> childrenList = new ArrayList<>();

                List<LcForceAttributeDTO> attributeDTOS = new ArrayList<>();
                if (!CollectionUtils.isEmpty(lcForceAttributes)) {
                    for (LcForceAttribute lcForceAttribute : lcForceAttributes) {
                        LcForceAttributeDTO lcForceAttributeDTO = new LcForceAttributeDTO();
                        BeanUtils.copyProperties(lcForceAttribute, lcForceAttributeDTO);
                        attributeDTOS.add(lcForceAttributeDTO);
                    }
                }

                LcForcePlatformQueryDTO children = getChildrenNew(dto, list, platformVos);
                children.setAttributeList(attributeDTOS);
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
     * @param attributes
     */
    private void getChildrenCopy(List<LcForceProgrammingListDTO> children, Long uuid, List<LcForceProgramming> list, List<LcForceAttribute> attributes) {
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (LcForceProgrammingListDTO child : children) {
            LcForceProgramming lcForceProgramming = new LcForceProgramming();
            BeanUtils.copyProperties(child, lcForceProgramming);
            Long uuidNew = UuidUtil.uuid();
            lcForceProgramming.setForceId(uuidNew);
            lcForceProgramming.setParentId(uuid);
            lcForceProgramming.setUserId(LoginUtil.currentUserId());
            list.add(lcForceProgramming);
            if (child.getType().equals("TROOP")) {
                if (!CollectionUtils.isEmpty(child.getAttributeList())) {
                    for (LcForceAttributeDTO lcForceAttributeDTO : child.getAttributeList()) {
                        LcForceAttribute attribute = new LcForceAttribute();
                        BeanUtils.copyProperties(lcForceAttributeDTO, attribute);
                        attribute.setForceId(uuidNew);
                        attributes.add(attribute);
                    }
                }
            }
            getChildrenCopy(child.getChildren(), uuidNew, list, attributes);
        }
    }

    /**
     * 根据节点查询列表数据
     *
     * @param children
     * @param list
     */
    private void getForcePlatSave(List<LcForceProgrammingListDTO> children, List<LcForceScenarioList> list) {
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (LcForceProgrammingListDTO child : children) {
            LcForceScenarioList forceScenarioList = new LcForceScenarioList();
            BeanUtils.copyProperties(child, forceScenarioList);
            list.add(forceScenarioList);
            getForcePlatSave(child.getChildren(), list);
        }
    }


    private List<LcForceProgrammingListDTO> queryForceList(List<LcForceProgrammingListDTO> all, Long parentId, String scenarioId) {
        List<LcForceProgrammingListDTO> topList = all.stream().filter(x -> x.getParentId().equals(parentId == null ? 0L : parentId)).collect(Collectors.toList());
        // 编组正序排序
        List<LcForceProgrammingListDTO> sortTopList = topList.stream().sorted(Comparator.comparing(LcForceProgrammingListDTO::getUpdateTime)).collect(Collectors.toList());

        for (LcForceProgrammingListDTO lcForceProgrammingListDTO : sortTopList) {
            if (lcForceProgrammingListDTO.getAttributeList() == null) {
                lcForceProgrammingListDTO.setAttributeList(new ArrayList<>());
            }
        }
        List<LcForceProgrammingListDTO> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(sortTopList)) {
            for (LcForceProgrammingListDTO lcForceProgrammingListDTO : sortTopList) {
                LcForceProgrammingListDTO children = getChildren(lcForceProgrammingListDTO, all, scenarioId);
                result.add(children);
            }
        } else {
            List<Long> forceIds = all.stream().map(LcForceProgrammingListDTO::getForceId).collect(Collectors.toList());
            List<LcForceProgrammingListDTO> finalList = all.stream().filter(x -> !forceIds.contains(x.getParentId())).collect(Collectors.toList());
            for (LcForceProgrammingListDTO lcForceProgrammingListDTO : finalList) {
                LcForceProgrammingListDTO children = getChildren(lcForceProgrammingListDTO, all, scenarioId);
                result.add(children);
            }
        }
        for (LcForceProgrammingListDTO programmingListDTO : result) {
            updateSumToRoot(programmingListDTO, scenarioId);
        }
        return result;
    }

    /**
     * 递归获取树形结构
     *
     * @param entity
     * @param list
     * @param scenarioId
     * @return
     */
    private LcForceProgrammingListDTO getChildren(LcForceProgrammingListDTO entity, List<LcForceProgrammingListDTO> list, String scenarioId) {
        LcForceProgrammingListDTO lcForceProgrammingListDTO = new LcForceProgrammingListDTO();
        try {
            BeanUtils.copyProperties(entity, lcForceProgrammingListDTO);
            if (!StringUtils.isBlank(scenarioId) && entity.getType().equals("TROOP")) {
                LcForceScenarioList forceScenarioList = forceScenarioListMapper.selectOne(new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getForceId, entity.getForceId())
                        .eq(LcForceScenarioList::getScenarioId, scenarioId));
                // 剩余数量
                if (!Objects.isNull(forceScenarioList) && forceScenarioList.getPlatformNum() != null) {
                    int remainNum = lcForceProgrammingListDTO.getPlatformNum() - forceScenarioList.getPlatformNum();
                    lcForceProgrammingListDTO.setRemainNum(remainNum);
                } else {
                    lcForceProgrammingListDTO.setRemainNum(lcForceProgrammingListDTO.getPlatformNum());
                }
            }
            List<LcForceProgrammingListDTO> childList = new ArrayList<>();
            for (LcForceProgrammingListDTO listDTO : list) {
                if (Objects.nonNull(listDTO.getParentId()) && entity.getForceId().equals(listDTO.getParentId())) {
                    childList.add(listDTO);
                }
            }
            lcForceProgrammingListDTO.setChildren(childList);
            if (CollectionUtils.isEmpty(childList)) {
                return lcForceProgrammingListDTO;
            }
            List<LcForceProgrammingListDTO> finalList = new ArrayList<>();
            // 平台装备正序排序
            List<LcForceProgrammingListDTO> sortList = childList.stream().sorted(Comparator.comparing(LcForceProgrammingListDTO::getUpdateTime)).collect(Collectors.toList());
            for (LcForceProgrammingListDTO dto : sortList) {
                List<LcForceAttribute> lcForceAttributes = lcForceAttributeMapper.selectList(new LambdaQueryWrapper<LcForceAttribute>()
                        .eq(LcForceAttribute::getForceId, dto.getForceId()));

                List<LcForceProgrammingListDTO> childrenList = new ArrayList<>();
                List<LcForceAttributeDTO> attributeDTOS = new ArrayList<>();
                if (!CollectionUtils.isEmpty(lcForceAttributes)) {
                    for (LcForceAttribute lcForceAttribute : lcForceAttributes) {
                        LcForceAttributeDTO lcForceAttributeDTO = new LcForceAttributeDTO();
                        BeanUtils.copyProperties(lcForceAttribute, lcForceAttributeDTO);
                        attributeDTOS.add(lcForceAttributeDTO);
                    }
                }
                LcForceProgrammingListDTO children = getChildren(dto, list, scenarioId);
                children.setAttributeList(attributeDTOS);
                childrenList.add(children);
                finalList.addAll(childrenList);
            }
            lcForceProgrammingListDTO.setChildren(finalList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lcForceProgrammingListDTO;
    }

    /**
     * 根据id查询下级节点id
     *
     * @param id
     * @param ids
     */
    private void getChildrenForceId(Long id, Set<Long> ids) {

        List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                .eq(LcForceProgramming::getParentId, id)
                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
        ids.add(id);
        for (LcForceProgramming lcForceProgramming : lcForceProgrammings) {
            if (lcForceProgramming.getParentId().equals(id)) {
                ids.add(lcForceProgramming.getForceId());
                getChildrenForceId(lcForceProgramming.getForceId(), ids);
            }
        }

    }

    /**
     * 根据id查询上级节点数据
     *
     * @param id
     * @param list
     */
    private void getChildrenForceIdNew(Long id, Set<LcForceScenarioList> list) {
        List<LcForceScenarioList> forceScenarioLists = forceScenarioListMapper.selectList(new LambdaQueryWrapper<LcForceScenarioList>()
                .eq(LcForceScenarioList::getParentId, id));
        for (LcForceScenarioList forceScenarioList : forceScenarioLists) {
            if (forceScenarioList.getParentId().equals(id)) {
                LcForceScenarioList forceScenarioList2 = new LcForceScenarioList();
                BeanUtils.copyProperties(forceScenarioList, forceScenarioList2);
                list.add(forceScenarioList2);
                getChildrenForceIdNew(forceScenarioList.getForceId(), list);
            }
        }

    }

    /**
     * 递归树类型转为list
     *
     * @param dto
     * @return
     */
    private List<LcForceProgrammingListDTO> treeToList(LcForceProgrammingListDTO dto) {
        List<LcForceProgrammingListDTO> list = new ArrayList<>();
        if (dto == null) return list;
        addNodesToList(dto, list);
        return list;
    }

    private void addNodesToList(LcForceProgrammingListDTO node, List<LcForceProgrammingListDTO> list) {
        if (node == null) return;
        list.add(node);
        if (node.getChildren() != null) {
            for (LcForceProgrammingListDTO child : node.getChildren()) {
                addNodesToList(child, list);
            }
        }
    }

    /**
     * 导入入库数据
     *
     * @param dto
     * @param lcForceProgramming
     */
    private void importData(LcForceProgrammingListDTO dto, LcForceProgramming lcForceProgramming) {
        if (!CollectionUtils.isEmpty(dto.getAttributeList())) {
            for (LcForceAttributeDTO lcForceAttributeDTO : dto.getAttributeList()) {
                LcForceAttribute lcForceAttribute = new LcForceAttribute();
                BeanUtils.copyProperties(lcForceAttributeDTO, lcForceAttribute);
                lcForceAttribute.setForceId(lcForceProgramming.getForceId());
                lcForceAttributeMapper.insert(lcForceAttribute);
            }
        }
        lcForceProgrammingMapper.insert(lcForceProgramming);
    }

    /**
     * 兵力编成树形式向上统计数量
     *
     * @param node
     */
    private void updateSumToRoot(LcForceProgrammingListDTO node, String scenarioId) {
        if (node.getPlatformNum() == null) {
            node.setPlatformNum(0);
        }
        if (node.getRemainNum() == null) {
            node.setRemainNum(0);
        }
        int sum = 0;
        if (!CollectionUtils.isEmpty(node.getChildren())) {
            if (StringUtils.isNotBlank(scenarioId)) {
                for (LcForceProgrammingListDTO child : node.getChildren()) {
                    updateSumToRoot(child, scenarioId);

                    sum += child.getRemainNum();
                }
                node.setRemainNum(sum);
            } else {
                for (LcForceProgrammingListDTO child : node.getChildren()) {
                    updateSumToRoot(child, null);
                    sum += child.getPlatformNum();
                    LcForceProgramming lcForceProgramming = new LcForceProgramming();
                    lcForceProgramming.setPlatformNum(sum);
                    lcForceProgrammingMapper.update(lcForceProgramming, new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getForceId, node.getForceId())
                            .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                }
                node.setPlatformNum(sum);
            }
        }
    }

    /**
     * 部署后兵力编成树形式向上统计数量
     *
     * @param node
     */
    private void updateSumToRootNew(LcForcePlatformQueryDTO node) {
        if (node.getPlatformNum() == null) {
            node.setPlatformNum(0);
        }
        int sum = 0;
        if (!CollectionUtils.isEmpty(node.getChildren())) {
            for (LcForcePlatformQueryDTO child : node.getChildren()) {
                updateSumToRootNew(child);
                sum += child.getPlatformNum();
                LcForceScenarioList forceScenarioList = new LcForceScenarioList();
                forceScenarioList.setPlatformNum(sum);
                forceScenarioListMapper.update(forceScenarioList, new LambdaQueryWrapper<LcForceScenarioList>()
                        .eq(LcForceScenarioList::getScenarioId, node.getScenarioId())
                        .eq(LcForceScenarioList::getForceId, node.getForceId()));
            }
            node.setPlatformNum(sum);
        }
    }

    private void forceFalse(List<LcForceProgrammingListDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (LcForceProgrammingListDTO programmingListDTO : list) {
            List<LcForceProgrammingListDTO> children = programmingListDTO.getChildren();
            programmingListDTO.setChildren(children.stream().filter(x -> x.getPlatformId() == null).collect(Collectors.toList()));
            forceFalse(children);
        }
    }

    /**
     * 根据数形式平铺成list
     *
     * @param dto
     * @param dtos
     */
    private void findLastLevel(LcForceProgrammingListDTO dto, List<LcForceProgrammingListDTO> dtos) {
        if (CollectionUtils.isEmpty(dto.getChildren())) {
            dtos.add(dto);
        } else {
            for (LcForceProgrammingListDTO child : dto.getChildren()) {
                findLastLevel(child, dtos);
            }
        }
    }

    /**
     * 处理分类树[1查询数据库符合条件的集合 2构建分类树 ]
     *
     * @param modelTreeForm
     * @return
     */
    private List<LcModelCategoryFormTreeVo> getModelCategoryFormTree(ModelTreeForm modelTreeForm, ModelCategoryForm categoryFormTop, Boolean isNeedIcon) {
        // 1查询数据库符合条件的集合
        //设置分类过滤条件:传为空数组时则不过滤,传空对象时设置默认过滤值,传其他数组则过滤数组
        boolean filterListFlag = true;
        if (CollectionUtils.isEmpty(modelTreeForm.getFilterList())) {
            if (Objects.nonNull(modelTreeForm.getFilterList()) && modelTreeForm.getFilterList().size() == 0) {
                filterListFlag = false;
            } else {
                modelTreeForm.setFilterList(Collections.singletonList(ModelCategoryEnum.WEAPON_MODEL.getMsg()));
            }
        }

        // 查询模型库的分类
        LambdaQueryWrapper<ModelCategoryForm> queryWrapper = new QueryWrapper<ModelCategoryForm>().lambda()
                .notIn(filterListFlag, ModelCategoryForm::getCategoryName, modelTreeForm.getFilterList())
                .eq(ModelCategoryForm::getLibraryId, modelTreeForm.getLibraryId())
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (modelTreeForm.isFilterVisible()) {
            queryWrapper.eq(ModelCategoryForm::getVisibility, CommonConstants.TRUE);
        }
        List<ModelCategoryForm> moduleCategoryFormList = modelCategoryFormMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(moduleCategoryFormList)) return null;

        //2 构建分类树
        //映射树模型集合
        List<LcModelCategoryFormTreeVo> modelCategoryFormList = moduleCategoryFormList.stream().map(modelCategory -> {
            LcModelCategoryFormTreeVo node = new LcModelCategoryFormTreeVo();
            node.setId(modelCategory.getCategoryId());
            node.setParentId(modelCategory.getParentId());
            node.setName(modelCategory.getCategoryName());

            if (isNeedIcon) {
                if (Objects.nonNull(HexUtil.decodeHex(modelCategory.getIcon()))) {
                    node.setIcon(new String(HexUtil.decodeHex(modelCategory.getIcon())));
                }
            }
            node.setIsLastNode(false);
            node.setCurrentCategory(modelCategory.getCurrentCategory());
            node.setType(modelCategory.getType());
            node.setPath(modelCategory.getEnginePath());
            node.setVisibility(modelCategory.getVisibility());
            node.setLabel(modelCategory.getLabel());
            return node;
        }).collect(Collectors.toList());

        ArrayList<LcModelCategoryFormTreeVo> trees = new ArrayList<>();
        //处理父级路径
        String baseName = "";
        if (Objects.nonNull(categoryFormTop)) {
            baseName = categoryFormTop.getCategoryName() + ".";
        }
        List<LcModelCategoryFormTreeVo> resultList = new ArrayList<>();

        List<ParaModule> paraModules = paraModuleMapper.selectList(new LambdaQueryWrapper<>());
        List<String> states = paraModules.stream().map(ParaModule::getState).distinct().filter(x -> !org.apache.commons.lang.StringUtils.isEmpty(x)).collect(Collectors.toList());

        //递归查找子集
        for (LcModelCategoryFormTreeVo treeNode : modelCategoryFormList) {
            if (!String.valueOf(modelTreeForm.getTopId()).equals(String.valueOf(treeNode.getParentId()))) {
                continue;
            }
            // 根节点
            treeNode.setParentPath(baseName + treeNode.getName());
            if (containFilterItem(treeNode.getPath())) {
                continue;
            }
            trees.add(findChildren(treeNode, modelCategoryFormList));
        }
        trees.sort(ModelCategoryConstant.comparator);
        for (String state : states) {
            LcModelCategoryFormTreeVo modelCategoryFormTreeVo = new LcModelCategoryFormTreeVo();
            modelCategoryFormTreeVo.setChildren(trees);
            boolean flag = state.equals("未定义");
            modelCategoryFormTreeVo.setName(flag ? "其他" : state);
            resultList.add(modelCategoryFormTreeVo);
        }
        resultList.sort(ModelCategoryConstant.comparator);
        return resultList;
    }

    private static boolean containFilterItem(String parentPath) {
        // 平台排除武器平台下的分类
        // 组件排除其他组件.天线模式
        if (com.vire.code.utils.StringUtils.isEmpty(parentPath)) {
            return false;
        }
        return parentPath.contains("其他组件.天线模式");
    }

    /**
     * 分类递归查找分类树子节点
     *
     * @param treeNodes
     * @return
     */
    private static LcModelCategoryFormTreeVo findChildren(LcModelCategoryFormTreeVo treeNode, List<LcModelCategoryFormTreeVo> treeNodes) {
        for (LcModelCategoryFormTreeVo it : treeNodes) {
            if (!String.valueOf(treeNode.getId()).equals(String.valueOf(it.getParentId()))) {
                continue;
            }
            if (treeNode.getChildren() == null) {
                treeNode.setChildren(new ArrayList<>());
            }
            it.setParentPath(treeNode.getParentPath() + "." + it.getName());
            if (containFilterItem(it.getPath())) {
                continue;
            }
            treeNode.add(findChildren(it, treeNodes));
        }
        // 这里获取到treeNode的children
        ArrayList<LcModelCategoryFormTreeVo> children = treeNode.getChildren();
        if (CollectionUtil.isNotEmpty(children)) {
            treeNode.getChildren().sort(ModelCategoryConstant.comparator);
        }
        return treeNode;
    }

    /**
     * 拼接模型分类下面的实例模型[1 查询符合条件的模型 2拼接模型子节点]
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private List<LcModelCategoryFormTreeVo> handleParaModuleToTree(ModelTreeForm modelTreeForm, ModelCategoryForm categoryForm,
                                                                   List<LcModelCategoryFormTreeVo> lcModelCategoryFormTreeVos,
                                                                   Long topId, String state) {
        // 查询符合条件的模型
        // 模型列表根据名称进行排序
        List<ParaModule> paraModuleList = paraModuleMapper.selectSimpleList(modelTreeForm.getSideSelect(), 1L);
        // 过滤 武器平台、其他组件.天线模式
        paraModuleList = paraModuleList.stream().filter(module -> !com.vire.code.utils.StringUtils.isBlank(module.getClassification())).collect(Collectors.toList());

        //2拼接模型子节点
        //映射树模型集合
//        List<LcModelCategoryFormTreeVo> paraNodeVos = paraModuleList.stream().map(paraModule -> {
//            List<LcForceProgramming> forceList = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
//                    .eq(LcForceProgramming::getType, "TROOP")
//                    .eq(LcForceProgramming::getPlatformType, paraModule.getClassification())
//                    .eq(LcForceProgramming::getPlatformName, paraModule.getModule())
//                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
//            LcModelCategoryFormTreeVo nodeVo = new LcModelCategoryFormTreeVo();
//            if (!CollectionUtils.isEmpty(forceList)) {
//                for (LcForceProgramming lcForceProgramming : forceList) {
//                    nodeVo.setParentPath(paraModule.getClassification());
//
//                    nodeVo.setName(paraModule.getModule());
//                    nodeVo.setId(paraModule.getId());
//                    if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
//                        nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
//                    }
//                    nodeVo.setState(paraModule.getState());
//                    nodeVo.setImage(paraModule.getImage());
//                    nodeVo.setSide(paraModule.getSide());
//                    nodeVo.setIsLastNode(true);
//                    nodeVo.setDescribed(paraModule.getDescribed());
//                    nodeVo.setCreatedBy(paraModule.getCreatedBy());
//                    nodeVo.setCreatedTime(paraModule.getCreatedTime());
//                    nodeVo.setForceId(lcForceProgramming.getForceId());
//
//                    List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
//                            .eq(LcForceProgramming::getPlatformName, lcForceProgramming.getPlatformName()));
//                    int sum = 0;
//                    if (!CollectionUtils.isEmpty(lcForceProgrammings)) {
//                        for (LcForceProgramming forceProgrammingNum : lcForceProgrammings) {
//                            sum += forceProgrammingNum.getPlatformNum();
//                        }
//                    }
//                    nodeVo.setPlatformNum(sum == 0 ? lcForceProgramming.getPlatformNum() : sum);
//                }
//            }
//            return nodeVo;
//        }).collect(Collectors.toList());

        List<LcModelCategoryFormTreeVo> paraNodeVos = new ArrayList<>();
        for (ParaModule paraModule : paraModuleList) {
            if (paraModule.getState().equals(state)) {
                List<LcForceProgramming> forceList = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                        .eq(LcForceProgramming::getType, "TROOP")
                        .eq(LcForceProgramming::getPlatformType, paraModule.getClassification())
                        .eq(LcForceProgramming::getPlatformName, paraModule.getModule())
                        .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                LcModelCategoryFormTreeVo nodeVo = new LcModelCategoryFormTreeVo();
                if (!CollectionUtils.isEmpty(forceList)) {
                    for (LcForceProgramming lcForceProgramming : forceList) {
                        nodeVo.setParentPath(paraModule.getClassification());

                        nodeVo.setName(paraModule.getModule());
                        nodeVo.setId(paraModule.getId());
                        if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
                            nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
                        }
                        nodeVo.setState(paraModule.getState());
                        nodeVo.setImage(paraModule.getImage());
                        nodeVo.setSide(paraModule.getSide());
                        nodeVo.setIsLastNode(true);
                        nodeVo.setDescribed(paraModule.getDescribed());
                        nodeVo.setCreatedBy(paraModule.getCreatedBy());
                        nodeVo.setCreatedTime(paraModule.getCreatedTime());
                        nodeVo.setForceId(lcForceProgramming.getForceId());

                        List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                                .eq(LcForceProgramming::getPlatformName, lcForceProgramming.getPlatformName())
                                .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                        int sum = 0;
                        if (!CollectionUtils.isEmpty(lcForceProgrammings)) {
                            for (LcForceProgramming forceProgrammingNum : lcForceProgrammings) {
                                sum += forceProgrammingNum.getPlatformNum();
                            }
                        }
                        nodeVo.setPlatformNum(sum == 0 ? lcForceProgramming.getPlatformNum() : sum);
                        paraNodeVos.add(nodeVo);
                    }
                }
            } else if (state.equals("其他")) {
                if (paraModule.getState().equals("未定义") || paraModule.getState().isEmpty()) {
                    List<LcForceProgramming> forceList = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                            .eq(LcForceProgramming::getType, "TROOP")
                            .eq(LcForceProgramming::getPlatformType, paraModule.getClassification())
                            .eq(LcForceProgramming::getPlatformName, paraModule.getModule())
                            .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                    LcModelCategoryFormTreeVo nodeVo = new LcModelCategoryFormTreeVo();
                    if (!CollectionUtils.isEmpty(forceList)) {
                        for (LcForceProgramming lcForceProgramming : forceList) {
                            nodeVo.setParentPath(paraModule.getClassification());

                            nodeVo.setName(paraModule.getModule());
                            nodeVo.setId(paraModule.getId());
                            if (Objects.nonNull(HexUtil.decodeHex(paraModule.getIcon()))) {
                                nodeVo.setIcon(new String(Base64.getEncoder().encode(HexUtil.decodeHex(paraModule.getIcon()))));
                            }
                            nodeVo.setState(paraModule.getState());
                            nodeVo.setImage(paraModule.getImage());
                            nodeVo.setSide(paraModule.getSide());
                            nodeVo.setIsLastNode(true);
                            nodeVo.setDescribed(paraModule.getDescribed());
                            nodeVo.setCreatedBy(paraModule.getCreatedBy());
                            nodeVo.setCreatedTime(paraModule.getCreatedTime());
                            nodeVo.setForceId(lcForceProgramming.getForceId());

                            List<LcForceProgramming> lcForceProgrammings = lcForceProgrammingMapper.selectList(new LambdaQueryWrapper<LcForceProgramming>()
                                    .eq(LcForceProgramming::getPlatformName, lcForceProgramming.getPlatformName())
                                    .eq(LcForceProgramming::getUserId, LoginUtil.currentUserId()));
                            int sum = 0;
                            if (!CollectionUtils.isEmpty(lcForceProgrammings)) {
                                for (LcForceProgramming forceProgrammingNum : lcForceProgrammings) {
                                    sum += forceProgrammingNum.getPlatformNum();
                                }
                            }
                            nodeVo.setPlatformNum(sum == 0 ? lcForceProgramming.getPlatformNum() : sum);
                            paraNodeVos.add(nodeVo);
                        }
                    }

                }
            }
        }
        // 去重
        List<LcModelCategoryFormTreeVo> paraNodeVoList = paraNodeVos.stream().distinct().collect(Collectors.toList());
        //处理base路径,顶级父路径默认为空字符串,不是顶级时,把父级路径加上
        String basePath = "";
        if (Objects.nonNull(categoryForm) && categoryForm.getParentId() != 0) {
            ModelCategoryForm one = modelCategoryFormMapper.selectOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, categoryForm.getParentId()));
            basePath = getBaseShowPath(one);
        }
        basePath = com.vire.code.utils.StringUtils.isBlank(basePath) ? basePath : basePath + ".";
        //通过parentPath拼接分类树的最后一个模型节点
        return this.handleParaModule(lcModelCategoryFormTreeVos, paraNodeVoList, basePath, topId);
    }

    private String getBaseShowPath(ModelCategoryForm one) {
        String basePath = one.getCategoryName();
        if (one.getParentId() != 0) {
            basePath = getBaseShowPathChild(basePath, one);
        }
        return basePath;
    }

    private String getBaseShowPathChild(String basePath, ModelCategoryForm one) {
        ModelCategoryForm two = modelCategoryFormMapper.selectOne(new QueryWrapper<ModelCategoryForm>().lambda().eq(ModelCategoryForm::getCategoryId, one.getParentId()));
        basePath = two.getCategoryName() + "." + basePath;
        if (two.getParentId() != 0) {
            basePath = getBaseShowPathChild(basePath, two);
        }
        return basePath;
    }

    /**
     * 通过parentPath拼接分类树的最后一个模型节点
     *
     * @author madan
     * @date 2023/3/22 18:51
     */
    private ArrayList<LcModelCategoryFormTreeVo> handleParaModule(List<LcModelCategoryFormTreeVo> lcModelCategoryFormTreeVos,
                                                                  List<LcModelCategoryFormTreeVo> paraNodeVos,
                                                                  String parentPath,
                                                                  Long topId) {

        ArrayList<LcModelCategoryFormTreeVo> filteredList = new ArrayList<>();

        List<LcModelCategoryFormTreeVo> trees = new ArrayList<>();
        for (LcModelCategoryFormTreeVo modelCategoryFormTreeVo : lcModelCategoryFormTreeVos) {
            LcModelCategoryFormTreeVo modelCategoryFormTreeVo1 = new LcModelCategoryFormTreeVo();
            BeanUtil.copyProperties(modelCategoryFormTreeVo, modelCategoryFormTreeVo1);
            trees.add(modelCategoryFormTreeVo1);
        }

        for (LcModelCategoryFormTreeVo categoryFormTreeVo : trees) {
            ArrayList<LcModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                categoryFormTreeVo.setChildren(children);
            }

            ArrayList<LcModelCategoryFormTreeVo> tmpChildren = this.handleParaModule(categoryFormTreeVo.getChildren(), paraNodeVos, parentPath, topId);

            // 添加模型列表
            ArrayList<LcModelCategoryFormTreeVo> currentModelList = new ArrayList<>();
            for (LcModelCategoryFormTreeVo paraNodeVo : paraNodeVos) {
                String showPath = parentPath + categoryFormTreeVo.getParentPath();
                String tmpShowPath = paraNodeVo.getParentPath();
                if (showPath.equals(tmpShowPath)) {
                    paraNodeVo.setPath(categoryFormTreeVo.getPath());
                    currentModelList.add(paraNodeVo);
                }
            }
            tmpChildren.addAll(currentModelList);

            // 平台列表, 如果当前节点下没有任何子节点, 则不将该节点展示出来
            if (Long.valueOf(ModelCategoryEnum.MODEL.getCode()).equals(topId) && CollectionUtil.isEmpty(tmpChildren)) {
                continue;
            }
            categoryFormTreeVo.setChildren(tmpChildren);
            filteredList.add(categoryFormTreeVo);
        }

        return filteredList;
    }

    private LcModelCategoryFormTreeVo findMatchingNodes(LcModelCategoryFormTreeVo categoryFormTreeVo, String platformSelect) {
        if (categoryFormTreeVo.getName().contains(platformSelect)) {
            return cloneTree(categoryFormTreeVo);
        }
        LcModelCategoryFormTreeVo newCategoryFormTreeVo = BeanUtil.copyProperties(categoryFormTreeVo, LcModelCategoryFormTreeVo.class);
        newCategoryFormTreeVo.setChildren(null);

        ArrayList<LcModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (LcModelCategoryFormTreeVo child : children) {
                LcModelCategoryFormTreeVo matchedChild = findMatchingNodes(child, platformSelect);
                if (matchedChild != null) {
                    newCategoryFormTreeVo.addChild(matchedChild);
                }
            }
        }

        try {
            if (CollectionUtils.isEmpty(newCategoryFormTreeVo.getChildren())) {
                return null;
            } else {
                return cloneTree(newCategoryFormTreeVo);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private LcForceProgrammingListDTO findMatchingNodesNew(LcForceProgrammingListDTO listDTO, String forceName) {
        if (listDTO.getForceName().contains(forceName)) {
            return cloneTreeNew(listDTO);
        }
        LcForceProgrammingListDTO lcForceProgrammingListDTO = BeanUtil.copyProperties(listDTO, LcForceProgrammingListDTO.class);
        lcForceProgrammingListDTO.setChildren(null);

        List<LcForceProgrammingListDTO> children = listDTO.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (LcForceProgrammingListDTO child : children) {
                LcForceProgrammingListDTO matchedChild = findMatchingNodesNew(child, forceName);
                if (matchedChild != null) {
                    lcForceProgrammingListDTO.addChild(matchedChild);
                }
            }
        }

        try {
            if (CollectionUtils.isEmpty(lcForceProgrammingListDTO.getChildren())) {
                return null;
            } else {
                return cloneTreeNew(lcForceProgrammingListDTO);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private LcForceProgrammingListDTO cloneTreeNew(LcForceProgrammingListDTO lcForceProgrammingListDTO) {
        LcForceProgrammingListDTO lcForceProgrammingListDTO1 = BeanUtil.copyProperties(lcForceProgrammingListDTO, LcForceProgrammingListDTO.class);
        lcForceProgrammingListDTO1.setChildren(null);

        List<LcForceProgrammingListDTO> children = lcForceProgrammingListDTO.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (LcForceProgrammingListDTO child : children) {
                LcForceProgrammingListDTO cloneChild = cloneTreeNew(child);
                lcForceProgrammingListDTO1.addChild(cloneChild);
            }
        }
        return lcForceProgrammingListDTO1;
    }

    private LcModelCategoryFormTreeVo cloneTree(LcModelCategoryFormTreeVo categoryFormTreeVo) {
        LcModelCategoryFormTreeVo newCategoryFormTreeVo = BeanUtil.copyProperties(categoryFormTreeVo, LcModelCategoryFormTreeVo.class);
        newCategoryFormTreeVo.setChildren(null);

        ArrayList<LcModelCategoryFormTreeVo> children = categoryFormTreeVo.getChildren();
        if (!CollectionUtils.isEmpty(children)) {
            for (LcModelCategoryFormTreeVo child : children) {
                LcModelCategoryFormTreeVo cloneChild = cloneTree(child);
                newCategoryFormTreeVo.addChild(cloneChild);
            }
        }
        return newCategoryFormTreeVo;
    }

    private String checkForceName(String checkName, List<LcForceProgramming> queryForceNameList) {
        String tarName = null;
        for (int i = 0; i < 10000; i++) {
            String name = checkName + "_" + (i + 1);
            List<String> nameList = queryForceNameList.stream().map(LcForceProgramming::getForceName).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(nameList)) {
                tarName = name;
                break;
            }
            if (!nameList.contains(name)) {
                tarName = name;
                break;
            }
        }
        if (StringUtils.isEmpty(tarName)) {
            throw new ServiceException("校验当前名字为空");
        }
        return tarName;
    }


}
