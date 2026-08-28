package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.UnitUtil;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.scenario.entity.dto.TroopFormationAddDto;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.TroopFormationLayout;
import com.vire.code.scenario.scenario.entity.model.TroopFormationPlatformInfo;
import com.vire.code.scenario.scenario.entity.model.TroopFormationRelation;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationLayoutVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationPlatformInfoVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationTreeVo;
import com.vire.code.scenario.scenario.enums.TroopFormationAssociateEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import com.vire.code.scenario.scenario.mapper.TroopFormationRelationMapper;
import com.vire.code.scenario.scenario.service.*;
import com.vire.code.scenario.scenario.service.provider.TroopFormationLayoutProvider;
import com.vire.code.scenario.scenario.service.provider.TroopFormationPlatformInfoProvider;
import com.vire.code.scenario.scenario.service.provider.TroopFormationRelationProvider;
import com.vire.code.scenario.scenario.utils.GisUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.utils.BaseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/4 10:08
 */
@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class TroopFormationServiceImpl implements ITroopFormationService {
    @Autowired
    private IModelLibraryService modelLibraryService;
    @Autowired
    private TroopFormationRelationProvider troopFormationRelationProvider;
    @Autowired
    private TroopFormationLayoutProvider troopFormationLayoutProvider;
    @Autowired
    private TroopFormationPlatformInfoProvider troopFormationPlatformInfoProvider;
    @Autowired
    private IPlatformService platformService;
    @Autowired
    private IScenarioService scenarioService;
    @Autowired
    private ICommanderChainService commanderChainService;

    @Autowired
    private IScenarioCalculationService calculationService;

    @Autowired
    private TroopFormationRelationMapper troopFormationRelationMapper;


    @Override
    public TroopFormationTreeVo addGroup(TroopFormationAddGroupReq req) {
        validateAddGroupParent(req.getParentRelationId());
        TroopFormationAddDto addDto = BeanUtil.copyProperties(req, TroopFormationAddDto.class);
        if(req.getCols() == null) addDto.setCols(15);
        if(req.getRows() == null) addDto.setRows(15);
        TroopFormationRelation relation = addFormation(addDto);
        return BeanUtil.copyProperties(relation, TroopFormationTreeVo.class);
    }


    @Override
    public TroopFormationTreeVo addTroopToGroup(TroopFormationAddTroopReq req) {
        //检查编组内是否存在子编组
        Long parentRelationId = req.getParentRelationId();
        TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(parentRelationId);
        if (parentRelation == null) {
            throw new ServiceException("编组不存在");
        }
        if (parentRelation.getType() == TroopFormationTypeEnum.TROOP) {
            throw new ServiceException("兵力下不能添加兵力");
        }
        validateSecondLevelGroup(parentRelation, "请选择二级编组添加兵力");
        int count = troopFormationRelationProvider.lambdaQuery()
                .eq(parentRelationId != null, TroopFormationRelation::getParentRelationId, parentRelationId)
                .isNull(parentRelationId == null, TroopFormationRelation::getParentRelationId)
                .eq(TroopFormationRelation::getType, TroopFormationTypeEnum.GROUP)
                .count();
        if (count > 0) {
            throw new ServiceException("已经添加子编组，不能添加兵力");
        }

        TroopFormationAddDto addDto = BeanUtil.copyProperties(req, TroopFormationAddDto.class);
        TroopFormationRelation relation = addFormation(addDto);
        return BeanUtil.copyProperties(relation, TroopFormationTreeVo.class);
    }

    private void validateAddGroupParent(Long parentRelationId) {
        if (parentRelationId == null) {
            return;
        }

        TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(parentRelationId);
        if (parentRelation == null || parentRelation.getType() != TroopFormationTypeEnum.GROUP
                || parentRelation.getParentRelationId() != null) {
            throw new ServiceException("只能在一级编组下添加二级编组");
        }

        int troopCount = troopFormationRelationProvider.lambdaQuery()
                .eq(TroopFormationRelation::getParentRelationId, parentRelationId)
                .eq(TroopFormationRelation::getType, TroopFormationTypeEnum.TROOP)
                .count();
        if (troopCount > 0) {
            throw new ServiceException("一级编组下已有兵力，不能添加二级编组");
        }
    }

    private void validateSecondLevelGroup(TroopFormationRelation relation, String message) {
        if (relation == null || relation.getType() != TroopFormationTypeEnum.GROUP
                || relation.getParentRelationId() == null) {
            throw new ServiceException(message);
        }

        TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(relation.getParentRelationId());
        if (parentRelation == null || parentRelation.getType() != TroopFormationTypeEnum.GROUP
                || parentRelation.getParentRelationId() != null) {
            throw new ServiceException(message);
        }
    }

    @Override
    public TroopFormationTreeVo editAll(TroopFormationEditAllReq req) {
        Long relationId = req.getRelationId();
        TroopFormationRelation oldRelation = troopFormationRelationProvider.getById(relationId);
        if (oldRelation == null) {
            throw new ServiceException("节点不存在");
        }

        //更新节点信息
        TroopFormationRelation newRelation = new TroopFormationRelation();

        BeanUtil.copyProperties(req, newRelation);

        if (req.getOrderNum() != null) {
            //更新顺序,将后面的值依此往后移一位
            troopFormationRelationProvider.update()
                    .eq(oldRelation.getParentRelationId() != null, "parent_relation_id", oldRelation.getParentRelationId())
                    .isNull(oldRelation.getParentRelationId() == null, "parent_relation_id")
                    .ge("order_num", req.getOrderNum())
                    .setSql("order_num = order_num + 1")
                    .update();
            //更新自身位置
            newRelation.setOrderNum(req.getOrderNum());
            // 更新行和列
//            newRelation.setRows(req.getRows() == null ? 15 : req.getRows());
//            newRelation.setCols(req.getCols() == null ? 15 : req.getCols());
        }

        boolean update = CommonUtil.hasNonNullField(req, "relationId");
        if (update) {
            troopFormationRelationProvider.updateById(newRelation);
        }

        newRelation = troopFormationRelationProvider.getById(relationId);

        //更新布局
//        if (newRelation.getLayoutMethod() != null && oldRelation.getLayoutMethod() != newRelation.getLayoutMethod() || update) {
//            //重新计算子级的布局
//            TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(oldRelation.getRelationId());
//            layoutAllChildren(oldRelation.getRelationId(), layoutMethod);
//        }
//        if (req.getQuantity() != null && !Objects.equals(oldRelation.getQuantity(), newRelation.getQuantity())) {
//            //重新计算父级的布局
//            TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(oldRelation.getParentRelationId());
//            layoutAllChildren(oldRelation.getParentRelationId(), layoutMethod);
//        }

        TroopFormationRelation relation = troopFormationRelationProvider.getById(relationId);
        return BeanUtil.copyProperties(relation, TroopFormationTreeVo.class);
    }

    @Override
    public void editSingleLayout(TroopFormationEditSingleLayoutReq req) {
        TroopFormationLayout layout = troopFormationLayoutProvider.getById(req.getLayoutId());
        if (layout == null) {
            throw new ServiceException("布局不存在");
        }
        TroopFormationRelation relation = troopFormationRelationProvider.getById(layout.getRelationId());
        if (relation == null) {
            log.info("修改布局异常，layout关联relation丢失, layout:{}", layout);
            throw new ServiceException("数据异常");
        }
        TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(relation.getParentRelationId());
        TroopFormationLayout newLayout = new TroopFormationLayout();
        newLayout.setLayoutId(layout.getLayoutId());
        if (layoutMethod != TroopFormationLayoutEnum.FREE) {
            //仅允许修改Z轴的值
            if (req.getZ() == null) {
                //不需要进行修改
                return;
            }
            newLayout.setZ(req.getZ());
        } else {
            newLayout.setX(req.getX());
            newLayout.setY(req.getY());
            newLayout.setZ(req.getZ());
        }
        troopFormationLayoutProvider.updateById(newLayout);
    }

    @Override
    @Transactional
    public void addToScenario(TroopFormationAddToScenarioReq req) {

        Long relationId = req.getRelationId();
        TroopFormationRelation rootRelation = troopFormationRelationProvider.getById(relationId);
        if (rootRelation == null) {
            throw new ServiceException("添加的编成找不到");
        }
        validateSecondLevelGroup(rootRelation, "只能部署二级编组");

        // 调用方法查看当前数据是否存在
        // 获取想定id
        Long scenarioId = ScenarioCacheUtil.getScenarioId(req.getScenarioEditId());
        TroopFormationPlatformInfo one = troopFormationPlatformInfoProvider.getOne(new QueryWrapper<TroopFormationPlatformInfo>().lambda()
                .eq(TroopFormationPlatformInfo::getScenarioId, scenarioId)
                .eq(TroopFormationPlatformInfo::getRelationId, req.getRelationId())
                .eq(TroopFormationPlatformInfo::getNamePrefix, req.getNamePrefix()));


        Set<String> platformNames = platformService.platformList(req.getScenarioEditId(), null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());
        if(one != null) {
            delPlatformInfoByPlatformName(one.getPlatName(),req.getScenarioEditId(),platformNames);
            troopFormationPlatformInfoProvider.removeById(one.getId());
        }

        double altitudeMeters = req.getAltitude().doubleValue();
        List<TreeUtil.Node<TroopFormationTreeVo>> roots = getTree(rootRelation.getLibraryId());
        TreeUtil.Node<TroopFormationTreeVo> rootNode = TreeUtil.findSubTreeOne(roots, node -> node.getRelationId().equals(relationId));
        double parentXMeter = 0;
        double parentYMeter = 0;
        double parentGridSizeMeter = 0;
        if (rootNode.getNodeValue().getParentRelationId() != null) {
            TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(rootNode.getNodeValue().getParentRelationId());
            if (parentRelation != null) {
                parentGridSizeMeter = UnitUtil.convertToMeters(parentRelation.getGridSize());
            }
        }
        PlatformMultiAddForm form = new PlatformMultiAddForm();
        form.setScenarioEditId(req.getScenarioEditId());
        List<PlatformMultiAddForm.PlatformInfo> infoList = form.getPlatformList();
        // 调用方法查看存在多少平台
        int count = troopFormationLayoutProvider.count(new QueryWrapper<TroopFormationLayout>().lambda().eq(TroopFormationLayout::getParentRelationId, relationId));
        List<String> layoutName = new ArrayList<>(); // 兵力编程类型
        List<String> platName = new ArrayList<>(); // 平台名称
        for (int i = 0; i < count; i++) {
            layoutName.add(null);
            platName.add(null);
        }
        Integer nameNumber = req.getNameNumber();
        recursiveAddPlatform(infoList, true, rootNode, platformNames, req, parentXMeter, parentYMeter, altitudeMeters, parentGridSizeMeter,layoutName,platName,nameNumber);

        // 将信息存入表中方便下次修改
        addTroopFormationPlatformInfo(req,layoutName,platName,scenarioId);


        log.info("写入平台到txt:{}", form);
        try {
            platformService.addMultiPlatform(form);
        } catch (RuntimeException e) {
            log.error("兵力新增平台失败,平台信息：{}", form, e);
            throw new ServiceException("新建平台失败");
        }

        //TODO 新增指挥链信息
        addChainInfo(req.getChainIndex() == null ? 1: req.getChainIndex(),platName,req.getNamePrefix(),req.getScenarioEditId());

        // 更新脚本信息
        scenarioService.saveToFile(req.getScenarioEditId());
    }

    @Override
    @Transactional
    public String updateJsonInfo(UpdateJsonInfo form, String scenarioEdit) {

        // 判断参数
        if(form.getId() == null || form.getJsonInfo() == null)
            BaseUtils.checkNotNull(null,"必要参数丢失");

        Long relationId = form.getId();
        JsonNode addJsonInfo = form.getAddJsonInfo();
        JsonNode delJsonInfo = form.getDelJsonInfo();
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEdit);


        TroopFormationRelation byId = troopFormationRelationProvider.getById(relationId);

        // 判断是否需要添加或者删除平台  新增删除、新增平台相关业务逻辑
        List<TroopFormationPlatformInfo> platformInfos = troopFormationPlatformInfoProvider.list(new QueryWrapper<TroopFormationPlatformInfo>().lambda()
                .eq(TroopFormationPlatformInfo::getRelationId, relationId)
                .eq(TroopFormationPlatformInfo::getScenarioId,scenarioId));


        Set<String> platformNames = platformService.platformList(scenarioEdit, null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());

        JsonNode jsonInfo = form.getJsonInfo();
        JsonNode normalizedAddJsonInfo = addJsonInfo;
        JsonNode normalizedJsonInfo = jsonInfo;
        // 调用方法更新表数据
        troopFormationRelationProvider.lambdaUpdate().set(TroopFormationRelation::getJsonInfo, jsonInfo.toString()).eq(TroopFormationRelation::getRelationId,relationId).update();

        // 存入数据
        if(jsonInfo != null && jsonInfo.size() > 0) {
            long parentRelationId = jsonInfo.get(0).get("parentRelationId").asLong();

            // 删除数据
            troopFormationLayoutProvider.lambdaUpdate().eq(TroopFormationLayout::getParentRelationId,parentRelationId).remove();
            List<TroopFormationLayout> addLayout = new ArrayList<>();
            int index = 1;
            int minx = 999;
            int miny = 999;
            for (JsonNode jsonNode : jsonInfo) {
                // 复制信息
                TroopFormationLayout temp = new TroopFormationLayout();

                temp.setRelationId(jsonNode.get("relationId").asLong());
                temp.setParentRelationId(parentRelationId);
                temp.setLayoutName(jsonNode.get("id").asText());
                temp.setIsOrigin(index == 1 ? 1 :0);
                temp.setOrderNum(index++);
                int c = jsonNode.get("c").asInt();
                int r = jsonNode.get("r").asInt();
                temp.setX(c);
                temp.setY(r);
                temp.setZ(0);
                addLayout.add(temp);

                minx = Math.min(minx,c);
                miny = Math.min(miny,r);

            }
            // 调用方法存入数据
            // 循环处理行列信息
            int finalMinx = minx;
            int finalMiny = miny;
            addLayout.stream().forEach(ele -> {
                ele.setX(ele.getX() - finalMinx);
                ele.setY(ele.getY() - finalMiny);
            });
            troopFormationLayoutProvider.saveBatch(addLayout);

            ArrayNode normalizedLayout = new ObjectMapper().createArrayNode();
            for (JsonNode layoutInfo : jsonInfo) {
                ObjectNode normalizedLayoutInfo = layoutInfo.deepCopy();
                normalizedLayoutInfo.put("c", layoutInfo.get("c").asInt() - finalMinx);
                normalizedLayoutInfo.put("r", layoutInfo.get("r").asInt() - finalMiny);
                normalizedLayout.add(normalizedLayoutInfo);
            }
            normalizedJsonInfo = normalizedLayout;

            if(addJsonInfo != null && addJsonInfo.size() > 0){
                ArrayNode normalizedAddLayout = new ObjectMapper().createArrayNode();
                for (JsonNode addLayoutInfo : addJsonInfo) {
                    ObjectNode normalizedLayoutInfo = addLayoutInfo.deepCopy();
                    normalizedLayoutInfo.put("c", addLayoutInfo.get("c").asInt() - finalMinx);
                    normalizedLayoutInfo.put("r", addLayoutInfo.get("r").asInt() - finalMiny);
                    normalizedAddLayout.add(normalizedLayoutInfo);
                }
                normalizedAddJsonInfo = normalizedAddLayout;
            }
        } else {
            // 删除数据
            troopFormationLayoutProvider.lambdaUpdate().eq(TroopFormationLayout::getParentRelationId,relationId).remove();

            // TODO  删除想定平台信息
            for (TroopFormationPlatformInfo platformInfo : platformInfos) {
                String platName = platformInfo.getPlatName();
                delPlatformInfoByPlatformName(platName,scenarioEdit, platformNames);
            }

            troopFormationPlatformInfoProvider.lambdaUpdate().eq(TroopFormationPlatformInfo::getRelationId,relationId).remove();
        }


        double parentGridSizeMeter = UnitUtil.convertToMeters(byId.getGridSize());



        if(platformInfos != null &&  platformInfos.size() > 0 &&
                ((addJsonInfo != null && addJsonInfo.size() > 0) ||
                        (delJsonInfo!= null && delJsonInfo.size() > 0)) ){

            for (TroopFormationPlatformInfo platformInfo : platformInfos) {

                // 定义一个map集合用来存放新增的平台名称
                Map<String,String> addPlatformNameMap = new HashMap<>();
                // 判断是否需要新增平台信息
                if(addJsonInfo != null && addJsonInfo.size() > 0){
                    PlatformMultiAddForm addForm = new PlatformMultiAddForm();
                    addForm.setScenarioEditId(scenarioEdit);
                    List<PlatformMultiAddForm.PlatformInfo> infoList = addForm.getPlatformList();
                    // 新增平台
                    addPlatformInfo(normalizedAddJsonInfo,platformInfo,addPlatformNameMap,platformNames,parentGridSizeMeter,infoList,0);

                    try {
                        platformService.addMultiPlatform(addForm);
                    } catch (Exception e){
                        BaseUtils.checkNotNull(null,"新增平台出错了！！！！！");
                    }
                }

                // 判断是否需要调用方法删除平台信息
                if(delJsonInfo != null && delJsonInfo.size() > 0){
                    // 删除平台
                    delPlatformInfo(delJsonInfo,scenarioEdit,platformInfo,platformNames);
                }

                /** 更新platformInfo表信息 **/
                // 定义两个集合存放新顺序信息
                List<String> newLayoutNameList = new ArrayList<>();
                List<String> newPlatNameList = new ArrayList<>();
                List<String> addLayoutNameList = getLayoutNameByJsonNode(addJsonInfo);
                List<String> delLayoutNameList = getLayoutNameByJsonNode(delJsonInfo);

                // 拆封layout集合和平台集合
                List<String> oldLayoutNameList = Arrays.asList(platformInfo.getLayoutName().split(","));
                List<String> oldPlatNameList = Arrays.asList(platformInfo.getPlatName().split(","));

                for (int i = 0; i < oldLayoutNameList.size(); i++) {
                    String layoutName = oldLayoutNameList.get(i);
                    if(!delLayoutNameList.contains(layoutName)){
                        newLayoutNameList.add(layoutName);
                        newPlatNameList.add(oldPlatNameList.get(i));
                    }
                }
                // 添加新增的平台信息
                for (String addLayoutName : addLayoutNameList) {
                    newLayoutNameList.add(addLayoutName);
                    newPlatNameList.add(addPlatformNameMap.get(addLayoutName));
                }

                // 更新数据
                String newLayoutNames = newLayoutNameList.stream().collect(Collectors.joining(","));
                String newPlatNames = newPlatNameList.stream().collect(Collectors.joining(","));
                troopFormationPlatformInfoProvider.lambdaUpdate()
                        .set(TroopFormationPlatformInfo::getLayoutName,newLayoutNames)
                        .set(TroopFormationPlatformInfo::getPlatName,newPlatNames)
                        .eq(TroopFormationPlatformInfo::getId,platformInfo.getId()).update();

                // 使用本次更新后的布局和平台映射重新计算态势位置，避免读取到旧数据
                platformInfo.setLayoutName(newLayoutNames);
                platformInfo.setPlatName(newPlatNames);
                if(normalizedJsonInfo != null && normalizedJsonInfo.size() > 0 && !newLayoutNameList.isEmpty()){
                    updatePlatPositionByLayout(scenarioEdit, normalizedJsonInfo, platformInfo, parentGridSizeMeter);
                }
            }

            // 更新脚本信息
            scenarioService.saveToFile(scenarioEdit);
        }


        return "更新成功";
    }

    /*---------------兵力编程更新球平台信息  开始---------------------------------------------------- */

    /**
     * 新增指挥链信息
     * @param chainIndex 指挥官下标
     * @param platNameList 平台列表
     * @param namePrefix 指挥链名称
     * @param scenarioEdit 想定编辑id
     */
    private void addChainInfo(Integer chainIndex, List<String> platNameList,String namePrefix, String scenarioEdit){
        // 对参数进行判断
        if(chainIndex >= 1 && chainIndex <= platNameList.size()){
            ModifyCommanderChainPara chainPara = new ModifyCommanderChainPara();
            chainPara.setScenarioEditId(scenarioEdit);
            ModifyCommanderChainPara.CommanderChain commanderChain = new ModifyCommanderChainPara.CommanderChain();
            commanderChain.setChainName(namePrefix);
            String commander = platNameList.get(chainIndex - 1);
            commanderChain.setPlatform(commander);
            commanderChain.setCommander("");
            commanderChain.setOperator("add_chain");
            chainPara.getRelationList().add(commanderChain);
            // 创建指挥官
            commanderChainService.modifyCommanderChain(chainPara);



            ModifyCommanderChainPara chainList = new ModifyCommanderChainPara();
            chainList.setScenarioEditId(scenarioEdit);

            // 新增指挥官平台
            for (int i = 0; i < platNameList.size(); i++) {
                if(i == chainIndex - 1) continue;

                ModifyCommanderChainPara.CommanderChain tempChain = new ModifyCommanderChainPara.CommanderChain();
                tempChain.setChainName(namePrefix);
                tempChain.setPlatform(platNameList.get(i));
                tempChain.setCommander(commander);
                tempChain.setOperator("");
                chainList.getRelationList().add(tempChain);
            }
            // 创建指挥链
            commanderChainService.modifyCommanderChain(chainList);
        }
    }
    /**
     * 根据平台名称删除平台数据
     * @param platName  平台名称列表
     * @param scenarioEdit 想定编辑id
     * @param platformNames
     */
    private void delPlatformInfoByPlatformName(String platName, String scenarioEdit, Set<String> platformNames){
        // 删除平台信息
        Arrays.stream(platName.split(",")).forEach(platformName ->{
            if(platformNames.contains(platformName)) {
                PlatformDeletePara para = new PlatformDeletePara();
                para.setPlatformName(platformName);
                para.setScenarioEditId(scenarioEdit);
                platformService.deleteByPlatformName(para);
            }
        });
    }

    /**
     * 根据删除的编组信息删除球中已存在的平台信息
     * @param delJsonInfo  删除平台的信息
     * @param scenarioEdit 编辑id
     * @param platformInfo
     * @param platformNames
     */
    private void delPlatformInfo(JsonNode delJsonInfo, String scenarioEdit, TroopFormationPlatformInfo platformInfo, Set<String> platformNames){
        List<String> delLayoutNames = getLayoutNameByJsonNode(delJsonInfo);

        // 调用方法获取数据库中存入的信息
        List<String> layoutList = Arrays.asList(platformInfo.getLayoutName().split(","));
        List<String> platNameList = Arrays.asList(platformInfo.getPlatName().split(","));

//        List<String> delPlatName = new ArrayList<>();
        // 循环删除平台
        delLayoutNames.stream().forEach(layoutName ->{
            int index = layoutList.indexOf(layoutName);
            if(index != -1) {
                String platName = platNameList.get(index);
                if(platformNames.contains(platName)) {
                    PlatformDeletePara para = new PlatformDeletePara();
                    para.setPlatformName(platName);
                    para.setScenarioEditId(scenarioEdit);
                    platformService.deleteByPlatformName(para);

//                    delPlatName.add(platName);
                }
            } else{
                log.info(String.format("删除编程平台%s信息未找到的对应的平台信息",layoutName));
            }
        });

        // 调用方法删除指挥链信息
//        if(StringUtils.isNotEmpty(platformInfo.getChainName())){
//            updateChainInfo(scenarioEdit,delPlatName,"delete_node",platformInfo.getNamePrefix(),platformInfo.getChainName());
//        }
    }

    private void updateChainInfo(String scenarioEdit,List<String> platName,String type,String namePrefix,String chainName){
        ModifyCommanderChainPara chainList = new ModifyCommanderChainPara();
        chainList.setScenarioEditId(scenarioEdit);

        // 新增指挥官平台
        for (String plat : platName) {
            if(plat.equals(chainName) && "delete_node".equals(type)) return;
            ModifyCommanderChainPara.CommanderChain tempChain = new ModifyCommanderChainPara.CommanderChain();
            tempChain.setChainName(namePrefix);
            tempChain.setPlatform(plat);
            tempChain.setCommander(chainName);
            tempChain.setOperator(type);
            chainList.getRelationList().add(tempChain);
        }
        // 创建指挥链
        commanderChainService.modifyCommanderChain(chainList);
    }
    /**
     * 根据新增的编组信息向球中新增平台信息
     * @param addJsonInfo 新增的编程平台类型
     * @param platformInfo 创建平台的参数信息
     * @param addPlatformNameMap  新增的平台信息
     * @param platformNames
     * @param parentGridSizeMeter
     * @param infoList
     */
    private void addPlatformInfo(JsonNode addJsonInfo, TroopFormationPlatformInfo platformInfo, Map<String, String> addPlatformNameMap, Set<String> platformNames, double parentGridSizeMeter, List<PlatformMultiAddForm.PlatformInfo> infoList,Integer number){


        // 循环获取新增需要的参数
        for (JsonNode jsonNode : addJsonInfo) {
            AddPlatformInfoForm infoForm = new AddPlatformInfoForm();
            infoForm.setLongitude(platformInfo.getLon().doubleValue());
            infoForm.setLatitude(platformInfo.getLat().doubleValue());
            infoForm.setAltitude(platformInfo.getAltitude().doubleValue());
            infoForm.setX(jsonNode.get("c").asInt());
            infoForm.setY(jsonNode.get("r").asInt());
            infoForm.setZ(0);
            infoForm.setHeading(platformInfo.getHeading().doubleValue());
            infoForm.setParentGridSizeMeter(parentGridSizeMeter);
            infoForm.setNamePrefix(platformInfo.getNamePrefix());
            infoForm.setSide(platformInfo.getSide());
            infoForm.setInfoList(infoList);
            infoForm.setPlatformNames(platformNames);
            infoForm.setPlatType(jsonNode.get("name").asText());
            infoForm.setParentXMeter(0D);
            infoForm.setParentYMeter(0D);
            infoForm.setParentZMeter(0D);

            String platformName = getAddPlatformInfo(infoForm);

            addPlatformNameMap.put(jsonNode.get("id").asText(),platformName);
        }

//        List<String> addPlatNameList = (List<String>) addPlatformNameMap.values();
        // 调用方法删除指挥链信息
//        if(StringUtils.isNotEmpty(platformInfo.getChainName())){
//            updateChainInfo(scenarioEdit,addPlatNameList,"",platformInfo.getNamePrefix(),platformInfo.getChainName());
//        }


    }

    /**
     * 根据jsonNode获取所有类型
     * @return
     */
    private List<String> getLayoutNameByJsonNode(JsonNode delJsonInfo){
        List<String> resList = new ArrayList<>();

        for (JsonNode jsonNode : delJsonInfo) {
            resList.add(jsonNode.get("id").asText());
        }

        return resList;
    }

    private void addTroopFormationPlatformInfo(TroopFormationAddToScenarioReq req, List<String> layoutName, List<String> platName, Long scenarioId){



        TroopFormationPlatformInfo platformInfo = new TroopFormationPlatformInfo();
        platformInfo.setRelationId(req.getRelationId());
        platformInfo.setLon(req.getLongitude());
        platformInfo.setLat(req.getLatitude());
        platformInfo.setAltitude(req.getAltitude());
        platformInfo.setHeading(req.getHeading());
        platformInfo.setSide(req.getSide());
        platformInfo.setNamePrefix(req.getNamePrefix());
        platformInfo.setLayoutName(layoutName.stream().collect(Collectors.joining(",")));
        platformInfo.setPlatName(platName.stream().collect(Collectors.joining(",")));
        platformInfo.setPlatIndex(platName.size());
        platformInfo.setScenarioId(scenarioId);
        Integer chainIndex = req.getChainIndex() == null ? 1: req.getChainIndex();
        if(chainIndex >= 1 && chainIndex <= platName.size()){
            platformInfo.setChainName(platName.get(chainIndex - 1));
        }

        troopFormationPlatformInfoProvider.save(platformInfo);
    }

    /*---------------兵力编程更新球平台信息  结束---------------------------------------------------- */




    @Override
    public List<TroopFormationPlatformInfoVo> getTroopFormationPlatformInfo(Long scenarioId) {
        List<TroopFormationPlatformInfo> list = troopFormationPlatformInfoProvider.list(new QueryWrapper<TroopFormationPlatformInfo>().lambda().eq(TroopFormationPlatformInfo::getScenarioId, scenarioId));
        return BeanUtil.copyToList(list,TroopFormationPlatformInfoVo.class);
    }

    /**
     * 平移整个编组
     * @param scenarioEditId 想定编辑id
     * @param form 参数
     * @return
     */
    @Override
    public String updatePlatNameByPosition(String scenarioEditId, UpdatePlatPositionForm form) {
        // 判断参数
        if(!((form.getDistance()!=null && form.getHeading() != null) || (form.getNewLon() != null && form.getNewLat() != null)))
            BaseUtils.checkNotNull(null,"必要参数丢失，查看方位角距离或者经纬度是否为null");

        Long relationId = form.getRelationId();
        if(relationId == null)
            BaseUtils.checkNotNull(null,"平台信息id为空！！");

        // 调用方法获取数据
        TroopFormationPlatformInfo platformInfo = troopFormationPlatformInfoProvider.getById(form.getPlatInfoId());

        // 判断新经纬度是否存在
        if(!(form.getNewLat()!= null && form.getNewLon()!= null)){
            double[] nextPosition = calculationService.getNextPosition(platformInfo.getLat().doubleValue(), platformInfo.getLon().doubleValue(), form.getHeading(), form.getDistance() * 1000);
            // 赋值新的经纬度
            form.setNewLat(new BigDecimal(nextPosition[0]));
            form. setNewLon(new BigDecimal(nextPosition[1]));
        }

        platformInfo.setLat(form.getNewLat());
        platformInfo.setLon(form.getNewLon());
        // 获取距离
        TroopFormationRelation relationInfo = troopFormationRelationProvider.getById(relationId);
        // 计算间距
        double parentGridSizeMeter = UnitUtil.convertToMeters(relationInfo.getGridSize());

        updatePlatPositionByLayout(scenarioEditId, warpMovePlatPositionJson(relationId), platformInfo, parentGridSizeMeter);

        // 更新信息的经纬度
        troopFormationPlatformInfoProvider.updateById(platformInfo);


        // 更新脚本信息
        scenarioService.saveToFile(scenarioEditId);
        return "修改平台信息成功";
    }

    private void updatePlatPositionByLayout(String scenarioEditId, JsonNode layoutJsonInfo,
                                            TroopFormationPlatformInfo platformInfo,
                                            double parentGridSizeMeter) {
        Set<String> platformNames = platformService.platformList(scenarioEditId, null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());

        Map<String,String> addPlatformNameMap = new HashMap<>();

        List<PlatformMultiAddForm.PlatformInfo> infoList = new PlatformMultiAddForm().getPlatformList();
        // 新增平台
        addPlatformInfo(layoutJsonInfo,platformInfo,addPlatformNameMap,platformNames,parentGridSizeMeter,infoList,0);

        Map<String,PlatformMultiAddForm.PlatformInfo> platformInfoMap = new HashMap<>();
        Map<String, PlatformMultiAddForm.PlatformInfo> platNameInfoMap = infoList.stream().collect(Collectors.toMap(ele -> ele.getName(), ele -> ele));
        addPlatformNameMap.entrySet().stream().forEach(ele ->{
            PlatformMultiAddForm.PlatformInfo platformInfo1 = platNameInfoMap.get(ele.getValue());

            if(platformInfo1 == null)
                BaseUtils.checkNotNull(null,"当前获取平台信息出错了！！！");

            platformInfoMap.put(ele.getKey(),platformInfo1);
        });

        // 调用方法更新平台经纬度
        updatePlatPosition(platformInfoMap,platformInfo,scenarioEditId);
    }

    @Override
    public String delPlatNameByPlatId(String scenarioEditId, Long id) {
        TroopFormationPlatformInfo byId = troopFormationPlatformInfoProvider.getById(id);

        Set<String> platformNames = platformService.platformList(scenarioEditId, null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());
        String platName = byId.getPlatName();
        delPlatformInfoByPlatformName(platName,scenarioEditId,platformNames);


        troopFormationPlatformInfoProvider.removeById(id);
        return "删除成功";
    }

    @Override
    public int updateGroup(TroopFormationAddToScenarioReqName req) {
        final LambdaQueryWrapper<TroopFormationRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TroopFormationRelation::getName, req.getNamePrefix());
         TroopFormationRelation troopFormationRelation = troopFormationRelationMapper.selectOne(queryWrapper);
        if(troopFormationRelation != null){
            throw new ServiceException("编组名称已存在！");
        }
        LambdaUpdateWrapper<TroopFormationRelation> updateWrapper = Wrappers.lambdaUpdate(TroopFormationRelation.class);
        updateWrapper.eq(TroopFormationRelation::getRelationId, req.getRelationId());
        updateWrapper.set(TroopFormationRelation::getName, req.getNamePrefix());
        return troopFormationRelationMapper.update(null,updateWrapper);
    }
    // ----------------平移用到的方法  开始--------------------------------------------------------------


    private void updatePlatPosition(Map<String, PlatformMultiAddForm.PlatformInfo> platNameInfoMap,TroopFormationPlatformInfo platformInfo,String scenarioEditId){

        List<String> layoutName = Arrays.asList(platformInfo.getLayoutName().split(","));
        List<String> platName = Arrays.asList(platformInfo.getPlatName().split(","));

        for (int i = 0; i < layoutName.size(); i++) {
            String layout = layoutName.get(i);
            PlatformMultiAddForm.PlatformInfo platformInfo1 = platNameInfoMap.get(layout);

            if(platformInfo1 == null)
                BaseUtils.checkNotNull(null,"修改平台经纬度时未找到编程类型");

            EditPlatformParamPara editPara = new EditPlatformParamPara();

            editPara.setScenarioEditId(scenarioEditId);
            EditPlatformParamPara.Param latParam = new EditPlatformParamPara.Param();
            EditPlatformParamPara.Param lonParam = new EditPlatformParamPara.Param();

            lonParam.setParamName("longitude");
            lonParam.setValue(platformInfo1.getLongitude().toString());

            latParam.setParamName("latitude");
            latParam.setValue(platformInfo1.getLatitude().toString());

            editPara.getParams().add(lonParam);
            editPara.getParams().add(latParam);
            editPara.setPlatName(platName.get(i));
            platformService.editPlatformParams(editPara);
        }

    }

    /**
     * 封装获取平台经纬度的json对象
     * @param relationId 编程id
     * @return
     */
    private JsonNode warpMovePlatPositionJson(Long relationId){
        // 调用方法获取所有信息
        List<TroopFormationLayout> list = troopFormationLayoutProvider.list(new QueryWrapper<TroopFormationLayout>().lambda().eq(TroopFormationLayout::getParentRelationId, relationId));
        // 封装jsonNode
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode arrayNode = mapper.createArrayNode();
        List<TroopFormationRelation> relations = troopFormationRelationProvider.list(new QueryWrapper<TroopFormationRelation>().lambda().eq(TroopFormationRelation::getParentRelationId, relationId));
        // 根据id创建map集合
        Map<Long, TroopFormationRelation> relationMap = relations.stream().collect(Collectors.toMap(ele -> ele.getRelationId(), ele -> ele));

        // 循环新增信息
        list.stream().forEach(ele -> {
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id",ele.getLayoutName());
            objectNode.put("c",ele.getX());
            objectNode.put("r",ele.getY());
            // 获取平台类型
            TroopFormationRelation relationInfo = relationMap.get(ele.getRelationId());
            objectNode.put("name",relationInfo.getName());

            arrayNode.add(objectNode);
        });

        return arrayNode;
    }

    // ----------------平移用到的方法  结束--------------------------------------------------------------

    /**
     * 递归添加平台到想定
     */
    private void recursiveAddPlatform(List<PlatformMultiAddForm.PlatformInfo> infoList, boolean isRoot, TreeUtil.Node<TroopFormationTreeVo> node, Set<String> platformNames, TroopFormationAddToScenarioReq req,
                                      double parentXMeter, double parentYMeter, double parentZMeter, double parentGridSizeMeter, List<String> layoutNameList, List<String> platNameList, Integer nameNumber) {
        List<TroopFormationLayout> layoutList = getLayoutByRelationId(node.getNodeValue().getRelationId());


        if (node.getNodeValue().getType() == TroopFormationTypeEnum.TROOP) {
            for (TroopFormationLayout layout : layoutList) {
//                double x = parentXMeter + parentGridSizeMeter * layout.getX();
//                double y = parentYMeter - parentGridSizeMeter * layout.getY();
//                double z = parentZMeter + layout.getZ();//高度固定为m
//                //写入平台到想定中
//                double[] coordinates = calculateNewCoordinates(req.getLongitude().doubleValue(), req.getLatitude().doubleValue(), x, y, req.getHeading().doubleValue());
//                BigDecimal lon = BigDecimal.valueOf(coordinates[0]).round(MathContext.DECIMAL64).stripTrailingZeros();
//                BigDecimal lat = BigDecimal.valueOf(coordinates[1]).round(MathContext.DECIMAL64).stripTrailingZeros();
//                BigDecimal altitudeMeters = new BigDecimal(req.getAltitude().doubleValue() + z);
//                String platName = addPlatformToList(infoList, platformNames, node.getNodeValue().getPlatTypeName(),
//                        req.getNamePrefix(), req.getSide(), req.getHeading() + " deg",
//                        lon, lat, altitudeMeters);
//

                // 定义参数
                AddPlatformInfoForm infoForm = new AddPlatformInfoForm();
                infoForm.setLongitude(req.getLongitude().doubleValue());
                infoForm.setLatitude(req.getLatitude().doubleValue());
                infoForm.setAltitude(req.getAltitude().doubleValue());
                infoForm.setX(layout.getX());
                infoForm.setY(layout.getY());
                infoForm.setZ(layout.getZ());
                infoForm.setHeading(req.getHeading().doubleValue());
                infoForm.setParentGridSizeMeter(parentGridSizeMeter);
                infoForm.setNamePrefix(req.getNamePrefix());
                infoForm.setSide(req.getSide());
                infoForm.setInfoList(infoList);
                infoForm.setPlatformNames(platformNames);
                infoForm.setPlatType(node.getNodeValue().getPlatTypeName());
                infoForm.setParentXMeter(parentXMeter);
                infoForm.setParentYMeter(parentYMeter);
                infoForm.setParentZMeter(parentZMeter);
                infoForm.setNameNumber(nameNumber!= null  ? nameNumber :0);
                String platName = getAddPlatformInfo(infoForm);



                layoutNameList.set(layout.getOrderNum() - 1,layout.getLayoutName());
                platNameList.set(layout.getOrderNum() - 1,platName);
            }
        }

        //处理子级
        for (TreeUtil.Node<TroopFormationTreeVo> child : node.getChildren()) {
            if (isRoot) {
                String gridSizeStr = node.getNodeValue().getGridSize();
                double gridSize = UnitUtil.convertToMeters(gridSizeStr);
                recursiveAddPlatform(infoList, false, child, platformNames, req, 0, 0, 0, gridSize, layoutNameList, platNameList,nameNumber);
            } else {
                for (TroopFormationLayout layout : layoutList) {
                    double x = parentXMeter + parentGridSizeMeter * layout.getX();
                    double y = parentYMeter - parentGridSizeMeter * layout.getY();
                    double z = parentZMeter + layout.getZ();//高度固定为m

                    //当前节点为分组，需要递归向下传递
                    String gridSizeStr = node.getNodeValue().getGridSize();
                    double gridSize = UnitUtil.convertToMeters(gridSizeStr);
                    recursiveAddPlatform(infoList, false, child, platformNames, req, x, y, z, gridSize, layoutNameList, platNameList,nameNumber);
                }
            }

        }

    }


    private String getAddPlatformInfo(AddPlatformInfoForm platformInfo){
        double x = platformInfo.getParentXMeter() + platformInfo.getParentGridSizeMeter() * platformInfo.getX();
        double y = platformInfo.getParentYMeter() - platformInfo.getParentGridSizeMeter() * platformInfo.getY();
        double z = platformInfo.getParentZMeter() + platformInfo.getZ();//高度固定为m
        //写入平台到想定中
        double[] coordinates = calculateNewCoordinates(platformInfo.getLongitude(), platformInfo.getLatitude(), x, y, platformInfo.getHeading());
        BigDecimal lon = BigDecimal.valueOf(coordinates[0]).round(MathContext.DECIMAL64).stripTrailingZeros();
        BigDecimal lat = BigDecimal.valueOf(coordinates[1]).round(MathContext.DECIMAL64).stripTrailingZeros();
        BigDecimal altitudeMeters = new BigDecimal(platformInfo.getAltitude() + z);
        String platName = addPlatformToList(platformInfo.getInfoList(), platformInfo.getPlatformNames(), platformInfo.getPlatType(),
                platformInfo.getNamePrefix(), platformInfo.getSide(), platformInfo.getHeading() + " deg",
                lon, lat, altitudeMeters,platformInfo.getNameNumber());

        return platName;
    }

    private List<TroopFormationLayout> getLayoutByRelationId(Long relationId) {
        List<TroopFormationLayout> layoutList = troopFormationLayoutProvider.lambdaQuery()
                .eq(TroopFormationLayout::getRelationId, relationId)
                .list();
        layoutList.sort(Comparator.comparing(TroopFormationLayout::getOrderNum));
        return layoutList;
    }

    private double[] calculateNewCoordinates(double longitude, double latitude, double xOffsetMeters, double yOffsetMeters, double rotateDeg) {
        //计算偏移
//        double[] lonLatPoint = GisUtil.lonLatOffset(longitude, latitude, xOffsetMeters, yOffsetMeters);
        //计算旋转
//

        double theta = Math.toRadians(rotateDeg);
        double cos =Math.cos(theta);
        double sin = Math.sin(theta);

        double xRot = xOffsetMeters * cos + yOffsetMeters * sin;
        double yRot = -xOffsetMeters * sin + yOffsetMeters * cos;
        double[] lonLatPoint =  GisUtil.lonLatOffset(longitude,latitude,xRot,yRot);


        return GisUtil.rotatePoint(new double[]{longitude, latitude}, lonLatPoint, rotateDeg);
    }

    /**
     * 添加平台到列表
     */
    private String addPlatformToList(List<PlatformMultiAddForm.PlatformInfo> platformInfoList, Set<String> platformNames, String platType, String prefix,
                                     String side, String heading,
                                     BigDecimal longitude, BigDecimal latitude, BigDecimal altitude,Integer nameNumber) {
        PlatformMultiAddForm.PlatformInfo info = new PlatformMultiAddForm.PlatformInfo();
        info.setPlatType(platType);
        info.setSide(side);
        info.setAltitude(altitude);
        info.setLongitude(longitude);
        info.setLatitude(latitude);
        info.setHeading(heading);
        String platformName = platformService.getGenNameNumber(platformNames, prefix,nameNumber);
        info.setName(platformName);
        //添加平台信息
        platformNames.add(platformName);
        // 将平台名称存入list集合中
        platformInfoList.add(info);

        return platformName;
    }
    private TroopFormationRelation addFormation(TroopFormationAddDto addDto) {
        checkLibrary(addDto.getParentRelationId(), addDto.getLibraryId());

        TroopFormationRelation relation = BeanUtil.copyProperties(addDto, TroopFormationRelation.class);

        //插入关联记录
        associateToParentLastChild(relation, false, true);

        //创建并保存布局
        saveLayout(relation.getName(), addDto.getParentRelationId(), relation.getRelationId(), addDto.getQuantity());
        return relation;
    }

    /**
     * 检查模型库是否正确
     */
    private void checkLibrary(Long parentRelationId, Long libraryId) {
        ModelLibrary library = modelLibraryService.getById(libraryId);
        if (library == null) {
            throw new ServiceException("模型库不存在");
        }
        if (Objects.equals(library.getIsDelete(), CommonConstants.TRUE)) {
            throw new ServiceException("模型库已删除");
        }
        if (parentRelationId != null) {
            TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(parentRelationId);
            if (parentRelation == null) {
                throw new ServiceException("父节点不存在");
            }
            if (!Objects.equals(parentRelation.getLibraryId(), libraryId)) {
                throw new ServiceException("模型库与父节点的模型库不一致");
            }
        }
    }


    private void saveLayout(String relationName, Long parentRelationId, Long relationId, Integer quantity) {
        TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(parentRelationId);

        //查询其他兄弟节点
        List<TroopFormationLayout> otherLayout = troopFormationLayoutProvider.lambdaQuery()
                .eq(parentRelationId != null, TroopFormationLayout::getParentRelationId, parentRelationId)
                .isNull(parentRelationId == null, TroopFormationLayout::getParentRelationId)
                .list();
        TroopFormationRelation parentRelation = null;
        if (parentRelationId != null) {
            parentRelation = troopFormationRelationProvider.getById(parentRelationId);
        }
        //生成布局
        for (int i = 0; i < quantity; i++) {
            TroopFormationLayout layout = new TroopFormationLayout();
            layout.setRelationId(relationId);
            layout.setParentRelationId(parentRelationId);
            layout.setLayoutName(relationName + "_" + (i + 1));
            layoutSelf(layoutMethod, parentRelation, otherLayout, layout);
            troopFormationLayoutProvider.save(layout);
            otherLayout.add(layout);
        }
    }

    /**
     * 获取节点应该遵循的排布方式
     */
    private TroopFormationLayoutEnum getNodeLayoutMethod(Long parentRelationId) {
        TroopFormationLayoutEnum layoutMethod = null;
        if (parentRelationId != null) {
            TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(parentRelationId);
            if (parentRelation != null) {
                //根据父级的布局方式排布
                layoutMethod = parentRelation.getLayoutMethod();
            }
        }
        if (layoutMethod == null) {
            //当节点为根节点时，使用默认水平布局
            layoutMethod = TroopFormationLayoutEnum.HORIZONTAL;
        }
        return layoutMethod;
    }

    private void layoutSelf(TroopFormationLayoutEnum parentLayoutMethod, TroopFormationRelation parentRelation, List<TroopFormationLayout> otherLayout, TroopFormationLayout formationLayout) {
        TroopFormationLayout last = CollectionUtil.getLast(otherLayout);
        int maxOrder = last == null ? 0 : last.getOrderNum();
        formationLayout.setOrderNum(maxOrder + 1);
        if (otherLayout.isEmpty()) {
            //没有其他兄弟节点，设置当前节点为原点
            setAsOrigin(formationLayout);
        } else {
            switch (parentLayoutMethod) {
                case HORIZONTAL:
                    initOrigin(formationLayout);
                    formationLayout.setX(otherLayout.size());
                    break;
                case VERTICAL:
                    initOrigin(formationLayout);
                    formationLayout.setY(otherLayout.size());
                    break;
                case GRID:
                    initOrigin(formationLayout);
                    if (parentRelation == null || parentRelation.getGridXLimit() == null) {
                        formationLayout.setX(otherLayout.size());
                        break;
                    }
                    int x = otherLayout.size() % parentRelation.getGridXLimit();
                    formationLayout.setX(x);
                    int y = otherLayout.size() / parentRelation.getGridXLimit();
                    formationLayout.setY(y);
                    break;
                case GRID_VERTICAL:
                    initOrigin(formationLayout);
                    if (parentRelation == null || parentRelation.getGridYLimit() == null) {
                        formationLayout.setY(otherLayout.size());
                        break;
                    }
                    int xv = otherLayout.size() / parentRelation.getGridYLimit();
                    formationLayout.setX(xv);
                    int yv = otherLayout.size() % parentRelation.getGridYLimit();
                    formationLayout.setY(yv);
                    break;
                case FREE:
                    initOrigin(formationLayout);
                    formationLayout.setX(formationLayout.getX());
                    formationLayout.setY(formationLayout.getY());
                    formationLayout.setZ(formationLayout.getZ());
                    break;
            }
        }

    }

    private void setAsOrigin(TroopFormationLayout troopFormation) {
        troopFormation.setIsOrigin(1);
        troopFormation.setX(0);
        troopFormation.setY(0);
        troopFormation.setZ(0);
    }

    private void initOrigin(TroopFormationLayout troopFormation) {
        troopFormation.setIsOrigin(0);
        troopFormation.setX(0);
        troopFormation.setY(0);
        troopFormation.setZ(0);
    }


    private TroopFormationRelation associateToParentLastChild(TroopFormationRelation relation, boolean link, boolean save) {
        List<TroopFormationRelation> list = troopFormationRelationProvider.lambdaQuery()
                .eq(relation.getParentRelationId() != null, TroopFormationRelation::getParentRelationId, relation.getParentRelationId())
                .isNull(relation.getParentRelationId() == null, TroopFormationRelation::getParentRelationId)
                .list();
        int nextOrder = list.stream().mapToInt(TroopFormationRelation::getOrderNum).max().orElse(0) + 1;

        relation.setOrderNum(nextOrder);
        relation.setRelationType(link ? TroopFormationAssociateEnum.LINK : TroopFormationAssociateEnum.REAL);
        if (save) {
            troopFormationRelationProvider.save(relation);
        }
        return relation;
    }

    @Override
    public void associateGroup(TroopFormationAssociateGroupReq req) {
        associateCheck(req);
        if (req.isLink()) {
            linkGroup(req);
        } else {
            deepCopyGroup(req);
        }
    }

    private List<Long> getRelationPathIds(Long relationId) {
        TroopFormationRelation relation = troopFormationRelationProvider.getById(relationId);
        if (relation == null) {
            throw new ServiceException("根节点数据丢失");
        }
        ArrayList<Long> pathIds = new ArrayList<>();
        pathIds.add(relationId);
        while (relation.getParentRelationId() != null) {
            relationId = relation.getParentRelationId();
            relation = troopFormationRelationProvider.getById(relationId);
            if (relation == null) {
                throw new ServiceException("根节点数据丢失");
            }
            pathIds.add(relation.getRelationId());
        }
        return pathIds;
    }


    private void linkGroup(TroopFormationAssociateGroupReq req) {
        TroopFormationRelation targetRelation = troopFormationRelationProvider.getById(req.getTargetRelationId());
        TroopFormationRelation relation = BeanUtil.copyProperties(targetRelation, TroopFormationRelation.class);
        BeanUtil.copyProperties(req, relation);
        relation.setLinkRelationId(req.getTargetRelationId());

        associateToParentLastChild(relation, true, true);
        //创建并保存布局
        saveLayout(relation.getName(), relation.getParentRelationId(), relation.getRelationId(), relation.getQuantity());
    }

    private void associateCheck(TroopFormationAssociateGroupReq req) {
        TroopFormationRelation relation = troopFormationRelationProvider.getById(req.getTargetRelationId());
        if (relation == null) {
            throw new ServiceException("关联的目标不存在");
        }
        if (relation.getType() == TroopFormationTypeEnum.TROOP) {
            throw new ServiceException("不能关联到兵力");
        }
        TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(req.getParentRelationId());
        if (parentRelation == null) {
            throw new ServiceException("关联的兵力分组不存在");
        }
        if (!Objects.equals(relation.getLibraryId(), parentRelation.getLibraryId())) {
            throw new ServiceException("禁止跨域模型库关联");
        }
        List<Long> pathIds = getRelationPathIds(req.getParentRelationId());
        if (pathIds.contains(req.getTargetRelationId())) {
            throw new ServiceException("禁止关联父节点或自己");
        }
    }

    private void deepCopyGroup(TroopFormationAssociateGroupReq req) {
        TroopFormationRelation targetRelation = troopFormationRelationProvider.getById(req.getTargetRelationId());
        List<TreeUtil.Node<TroopFormationTreeVo>> tree = getTree(targetRelation.getLibraryId());
        //找到需要复制的子树
        TreeUtil.Node<TroopFormationTreeVo> subTreeOne = TreeUtil.findSubTreeOne(tree,
                vo -> Objects.equals(vo.getRelationId(), req.getTargetRelationId()));

        //重置节点数量
        subTreeOne.getNodeValue().setQuantity(req.getQuantity());
        //递归遍历进行复制
        recursiveCopy(req.getParentRelationId(), subTreeOne);
    }

    /**
     * 递归复制
     */
    private void recursiveCopy(Long newParentRelationId, TreeUtil.Node<TroopFormationTreeVo> root) {
        if (root == null) {
            return;
        }
        //添加信息到分组
        TroopFormationAddDto addDto = new TroopFormationAddDto();
        BeanUtil.copyProperties(root.getNodeValue(), addDto);
        addDto.setParentRelationId(newParentRelationId);
        TroopFormationRelation relation = addFormation(addDto);

        //递归子节点
        if (root.getChildren() != null) {
            for (TreeUtil.Node<TroopFormationTreeVo> child : root.getChildren()) {
                recursiveCopy(relation.getParentRelationId(), child);
            }
        }

    }


    @Override
    public List<TreeUtil.Node<TroopFormationTreeVo>> getTree(Long libraryId) {
        List<TroopFormationRelation> list = troopFormationRelationProvider.lambdaQuery()
                .eq(TroopFormationRelation::getLibraryId, libraryId)
                .list();
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        //关联数据为vo
        List<TroopFormationTreeVo> voList = BeanUtil.copyToList(list, TroopFormationTreeVo.class)
                .stream()
                //排序
                .sorted(Comparator.comparing(TroopFormationTreeVo::getOrderNum))
                .collect(Collectors.toList());
        //转换为树结构
        List<TreeUtil.Node<TroopFormationTreeVo>> roots = TreeUtil.listToTree(voList,
                TroopFormationTreeVo::getRelationId,
                TroopFormationTreeVo::getParentRelationId);
        //跟踪链接，替换link类型的数据
        followLink(roots, null);

        return roots;

    }

    @Override
    public List<TroopFormationLayoutVo> getLayoutByParentRelationId(Long relationId) {
        List<TroopFormationLayout> layoutList = troopFormationLayoutProvider.lambdaQuery()
                .eq(relationId != null, TroopFormationLayout::getParentRelationId, relationId)
                .isNull(relationId == null, TroopFormationLayout::getParentRelationId)
                .list();
        layoutList.sort(Comparator.comparing(TroopFormationLayout::getOrderNum));
        return BeanUtil.copyToList(layoutList, TroopFormationLayoutVo.class);
    }

    @Override
    public void deleteByRelationId(Long relationId, String scenarioEditId) {
        TroopFormationRelation relation = troopFormationRelationProvider.getById(relationId);
        if (relation == null) {
            throw new ServiceException("节点不存在");
        }
        if (relation.getRelationType() == TroopFormationAssociateEnum.REAL) {
            //查询是否存在连接引用，存在则不允许删除
            List<TroopFormationRelation> list = troopFormationRelationProvider.lambdaQuery()
                    .eq(TroopFormationRelation::getLinkRelationId, relationId)
                    .eq(TroopFormationRelation::getRelationType, TroopFormationAssociateEnum.LINK)
                    .select(TroopFormationRelation::getRelationId)
                    .list();
            if (!list.isEmpty()) {
                throw new ServiceException("编组被引用不能删除");
            }
        }

        //删除节点后重新计算布局
        deleteRelationAndReLayoutChildrenAfter(relationId, relation.getParentRelationId());

        // 删除平台和数据
        List<TroopFormationPlatformInfo> list = troopFormationPlatformInfoProvider.list(new QueryWrapper<TroopFormationPlatformInfo>().lambda().eq(TroopFormationPlatformInfo::getRelationId, relationId));

        Set<String> platformNames = platformService.platformList(scenarioEditId, null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());
        List delId = new ArrayList();
        if(list != null && list.size() > 0){
            list.stream().forEach(ele -> {
                String platName = ele.getPlatName();

                delPlatformInfoByPlatformName(platName,scenarioEditId, platformNames);

                delId.add(ele.getId());
            });

            troopFormationPlatformInfoProvider.removeByIds(delId);
        }
    }


    private void deleteRelationAndReLayoutChildrenAfter(Long relationId, Long parentRelationId) {
        //删除节点
        TroopFormationRelation relation = troopFormationRelationProvider.getById(relationId);
        List<TreeUtil.Node<TroopFormationTreeVo>> tree = getTree(relation.getLibraryId());
        TreeUtil.Node<TroopFormationTreeVo> subTree = TreeUtil.findSubTreeOne(tree, e -> e.getRelationId().equals(relationId));
        ArrayList<TreeUtil.Node<TroopFormationTreeVo>> list = new ArrayList<>();
        TreeUtil.treeToList(subTree, list, TreeUtil.Node::getChildren);
        Set<Long> ids = list.stream().map(e -> e.getNodeValue().getRelationId()).collect(Collectors.toSet());
        if (!ids.isEmpty()) {
            troopFormationRelationProvider.removeByIds(ids);
            troopFormationLayoutProvider.lambdaUpdate()
                    .in(TroopFormationLayout::getRelationId, ids)
                    .remove();
        }
        TroopFormationRelation parentRelation = troopFormationRelationProvider.getById(parentRelationId);
        if (parentRelation == null) {
            return;
        }
        //删除对应布局
        troopFormationLayoutProvider.lambdaUpdate()
                .eq(TroopFormationLayout::getRelationId, relationId)
                .remove();

        //更新顺序,将后面的值依此往后前一位
        troopFormationRelationProvider.update()
                .eq(relation.getParentRelationId() != null, "parent_relation_id", relation.getParentRelationId())
                .isNull(relation.getParentRelationId() == null, "parent_relation_id")
                .ge("order_num", relation.getOrderNum())
                .setSql("order_num = order_num - 1")
                .update();

        //重新布局当前层级
        layoutAllChildren(parentRelationId, parentRelation.getLayoutMethod());

    }

    /**
     * 重新布局
     */
    private void layoutAllChildren(Long parentRelationId, TroopFormationLayoutEnum layoutMethod) {
        //自由布局不需要重新计算
        if (layoutMethod == TroopFormationLayoutEnum.FREE) {
            return;
        }
        //当前的所有节点
        List<TroopFormationRelation> children = troopFormationRelationProvider.lambdaQuery()
                .eq(parentRelationId != null, TroopFormationRelation::getParentRelationId, parentRelationId)
                .isNull(parentRelationId == null, TroopFormationRelation::getParentRelationId)
                .list();
        //删除父级下的所有布局，然后重新生成
        troopFormationLayoutProvider.lambdaUpdate()
                .eq(parentRelationId != null, TroopFormationLayout::getParentRelationId, parentRelationId)
                .isNull(parentRelationId == null, TroopFormationLayout::getParentRelationId)
                .remove();
        for (TroopFormationRelation relation : children) {
            saveLayout(relation.getName(), parentRelationId, relation.getRelationId(), relation.getQuantity());
        }

    }

    private void followLink(List<TreeUtil.Node<TroopFormationTreeVo>> roots, Map<Long, TreeUtil.Node<TroopFormationTreeVo>> nodeMap) {
        if (nodeMap == null) {
            List<TreeUtil.Node<TroopFormationTreeVo>> list = TreeUtil.treeToList(roots);
            nodeMap = CommonUtil.toMap(list, e -> (Long) e.getId());
        }
        for (TreeUtil.Node<TroopFormationTreeVo> root : roots) {
            if (root.getNodeValue().getRelationType() == TroopFormationAssociateEnum.LINK) {
                //将关联节点的子节点放入
                Long linkRelationId = root.getNodeValue().getLinkRelationId();
                TreeUtil.Node<TroopFormationTreeVo> node = nodeMap.get(linkRelationId);
                if (node != null) {
                    root.getChildren().addAll(node.getChildren());
                } else {
                    log.info("数据异常，关联的数据不存在");
                }
            }
            followLink(root.getChildren(), nodeMap);
        }
    }

}
