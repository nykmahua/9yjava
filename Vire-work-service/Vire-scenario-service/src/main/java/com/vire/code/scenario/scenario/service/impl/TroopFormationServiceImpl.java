package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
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
import com.vire.code.scenario.scenario.entity.model.TroopFormationRelation;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationLayoutVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationTreeVo;
import com.vire.code.scenario.scenario.enums.TroopFormationAssociateEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationLayoutEnum;
import com.vire.code.scenario.scenario.enums.TroopFormationTypeEnum;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.service.ITroopFormationService;
import com.vire.code.scenario.scenario.service.provider.TroopFormationLayoutProvider;
import com.vire.code.scenario.scenario.service.provider.TroopFormationRelationProvider;
import com.vire.code.scenario.scenario.utils.GisUtil;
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
    private IPlatformService platformService;


    @Override
    public TroopFormationTreeVo addGroup(TroopFormationAddGroupReq req) {
        TroopFormationAddDto addDto = BeanUtil.copyProperties(req, TroopFormationAddDto.class);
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
        }

        boolean update = CommonUtil.hasNonNullField(req, "relationId");
        if (update) {
            troopFormationRelationProvider.updateById(newRelation);
        }

        newRelation = troopFormationRelationProvider.getById(relationId);

        //更新布局
        if (newRelation.getLayoutMethod() != null && oldRelation.getLayoutMethod() != newRelation.getLayoutMethod() || update) {
            //重新计算子级的布局
            TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(oldRelation.getRelationId());
            layoutAllChildren(oldRelation.getRelationId(), layoutMethod);
        }
        if (req.getQuantity() != null && !Objects.equals(oldRelation.getQuantity(), newRelation.getQuantity())) {
            //重新计算父级的布局
            TroopFormationLayoutEnum layoutMethod = getNodeLayoutMethod(oldRelation.getParentRelationId());
            layoutAllChildren(oldRelation.getParentRelationId(), layoutMethod);
        }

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
    public void addToScenario(TroopFormationAddToScenarioReq req) {
        Long relationId = req.getRelationId();

        double altitudeMeters = req.getAltitude().doubleValue();
        TroopFormationRelation rootRelation = troopFormationRelationProvider.getById(relationId);
        if (rootRelation == null) {
            throw new ServiceException("添加的编成找不到");
        }
        List<TreeUtil.Node<TroopFormationTreeVo>> roots = getTree(rootRelation.getLibraryId());
        TreeUtil.Node<TroopFormationTreeVo> rootNode = TreeUtil.findSubTreeOne(roots, node -> node.getRelationId().equals(relationId));
        Set<String> platformNames = platformService.platformList(req.getScenarioEditId(), null)
                .stream()
                .map(PlatformVo::getName)
                .collect(Collectors.toSet());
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
        recursiveAddPlatform(infoList, true, rootNode, platformNames, req, parentXMeter, parentYMeter, altitudeMeters, parentGridSizeMeter);

        log.info("写入平台到txt:{}", form);
        try {
            platformService.addMultiPlatform(form);
        } catch (RuntimeException e) {
            log.error("兵力新增平台失败,平台信息：{}", form, e);
            throw new ServiceException("新建平台失败");
        }
    }

    /**
     * 递归添加平台到想定
     */
    private void recursiveAddPlatform(List<PlatformMultiAddForm.PlatformInfo> infoList, boolean isRoot, TreeUtil.Node<TroopFormationTreeVo> node, Set<String> platformNames, TroopFormationAddToScenarioReq req,
                                      double parentXMeter, double parentYMeter, double parentZMeter, double parentGridSizeMeter) {
        List<TroopFormationLayout> layoutList = getLayoutByRelationId(node.getNodeValue().getRelationId());

        if (node.getNodeValue().getType() == TroopFormationTypeEnum.TROOP) {
            for (TroopFormationLayout layout : layoutList) {
                double x = parentXMeter + parentGridSizeMeter * layout.getX();
                double y = parentYMeter - parentGridSizeMeter * layout.getY();
                double z = parentZMeter + parentGridSizeMeter * layout.getZ();
                //写入平台到想定中
                double[] coordinates = calculateNewCoordinates(req.getLongitude().doubleValue(), req.getLatitude().doubleValue(), x, y, req.getHeading().doubleValue());
                BigDecimal lon = BigDecimal.valueOf(coordinates[0]).round(MathContext.DECIMAL64).stripTrailingZeros();
                BigDecimal lat = BigDecimal.valueOf(coordinates[1]).round(MathContext.DECIMAL64).stripTrailingZeros();
                BigDecimal altitudeMeters = new BigDecimal(req.getAltitude().doubleValue() + z);
                addPlatformToList(infoList, platformNames, node.getNodeValue().getPlatTypeName(),
                        req.getNamePrefix(), req.getSide(), req.getHeading() + " deg",
                        lon, lat, altitudeMeters);
            }
        }

        //处理子级
        for (TreeUtil.Node<TroopFormationTreeVo> child : node.getChildren()) {
            if (isRoot) {
                String gridSizeStr = node.getNodeValue().getGridSize();
                double gridSize = UnitUtil.convertToMeters(gridSizeStr);
                recursiveAddPlatform(infoList, false, child, platformNames, req, 0, 0, 0, gridSize);
            } else {
                for (TroopFormationLayout layout : layoutList) {
                    double x = parentXMeter + parentGridSizeMeter * layout.getX();
                    double y = parentYMeter - parentGridSizeMeter * layout.getY();
                    double z = parentZMeter + parentGridSizeMeter * layout.getZ();

                    //当前节点为分组，需要递归向下传递
                    String gridSizeStr = node.getNodeValue().getGridSize();
                    double gridSize = UnitUtil.convertToMeters(gridSizeStr);
                    recursiveAddPlatform(infoList, false, child, platformNames, req, x, y, z, gridSize);
                }
            }

        }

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
        double[] lonLatPoint = GisUtil.lonLatOffset(longitude, latitude, xOffsetMeters, yOffsetMeters);
        //计算旋转
        return GisUtil.rotatePoint(new double[]{longitude, latitude}, lonLatPoint, rotateDeg);
    }

    /**
     * 添加平台到列表
     */
    private void addPlatformToList(List<PlatformMultiAddForm.PlatformInfo> platformInfoList, Set<String> platformNames, String platType, String prefix,
                                   String side, String heading,
                                   BigDecimal longitude, BigDecimal latitude, BigDecimal altitude) {
        PlatformMultiAddForm.PlatformInfo info = new PlatformMultiAddForm.PlatformInfo();
        info.setPlatType(platType);
        info.setSide(side);
        info.setAltitude(altitude);
        info.setLongitude(longitude);
        info.setLatitude(latitude);
        info.setHeading(heading);
        String platformName = platformService.getGenName(platformNames, prefix);
        info.setName(platformName);
        //添加平台信息
        platformNames.add(platformName);
        platformInfoList.add(info);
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
    public void deleteByRelationId(Long relationId) {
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
