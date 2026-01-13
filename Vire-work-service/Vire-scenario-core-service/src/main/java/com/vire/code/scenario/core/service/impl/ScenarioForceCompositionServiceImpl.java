package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.entity.form.scenario.force.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioForceComposition;
import com.vire.code.scenario.core.entity.vo.scenario.force.ScenarioForceCompositionExportVO;
import com.vire.code.scenario.core.entity.vo.scenario.force.ScenarioForceCompositionVO;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.enums.ForceCompositionTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioForceCompositionMapper;
import com.vire.code.scenario.core.service.IGeneralBusinessNameRecordService;
import com.vire.code.scenario.core.service.IScenarioForceCompositionService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * <p>
 * 想定兵力编成表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-05 09:57:32
 */
@Service
public class ScenarioForceCompositionServiceImpl extends ServiceImpl<ScenarioForceCompositionMapper, ScenarioForceComposition> implements IScenarioForceCompositionService {

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Resource
    private IGeneralBusinessNameRecordService generalBusinessNameRecordService;


    @Override
    public List<ScenarioForceCompositionVO> selectList(ScenarioForceCompositionSearchForm scenarioForceCompositionSearchForm) {
        LambdaQueryWrapper<ScenarioForceComposition> queryWrapper = buildLambdaQueryWrapper(scenarioForceCompositionSearchForm.getScenarioId());
        queryWrapper.like(StrUtils.isNotBlank(scenarioForceCompositionSearchForm.getSearchKey()),ScenarioForceComposition::getName,scenarioForceCompositionSearchForm.getSearchKey());
        List<ScenarioForceComposition> scenarioForceCompositionList = list(queryWrapper);
        return buildScenarioForceCompositionVOList(scenarioForceCompositionList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioForceCompositionAddForm scenarioForceCompositionAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioForceCompositionAddForm.getScenarioId());
        // 1.校验名称是否存在
        validateNameExist(scenarioForceCompositionAddForm.getScenarioId(),scenarioForceCompositionAddForm.getName(),scenarioForceCompositionAddForm.getParentId(),null);
        // 2.校验类型
        validateType(scenarioForceCompositionAddForm.getType(),scenarioForceCompositionAddForm.getPlatformTypeId(),scenarioForceCompositionAddForm.getPlatformTypeNumber());

        if (ObjectUtil.isNull(scenarioForceCompositionAddForm.getParentId())) {
            scenarioForceCompositionAddForm.setParentId(0L);
        }

        ScenarioForceComposition scenarioForceComposition;
        if (ForceCompositionTypeEnum.COMPOSITION.getCode().equals(scenarioForceCompositionAddForm.getType())) {
            scenarioForceComposition = BeanUtil.toBean(scenarioForceCompositionAddForm, ScenarioForceComposition.class);
            scenarioForceComposition.setVersionId(versionId);
            save(scenarioForceComposition);
        } else {
            GeneralBusinessNameForm generalBusinessNameForm = new GeneralBusinessNameForm();
            generalBusinessNameForm.setBusinessId(scenarioForceCompositionAddForm.getScenarioId());
            generalBusinessNameForm.setVersionId(versionId);
            generalBusinessNameForm.setBusinessName(scenarioForceCompositionAddForm.getName());

            List<ScenarioForceComposition> saveList = new ArrayList<>();
            for (int i = 0; i < scenarioForceCompositionAddForm.getPlatformTypeNumber(); i++) {
                scenarioForceComposition = BeanUtil.toBean(scenarioForceCompositionAddForm, ScenarioForceComposition.class);
                scenarioForceComposition.setPlatformTypeName(scenarioForceCompositionAddForm.getName());
                scenarioForceComposition.setVersionId(versionId);

                String finalPlatformName = generalBusinessNameRecordService.generalName(BusinessTypeEnum.SCENARIO, generalBusinessNameForm);
                scenarioForceComposition.setName(finalPlatformName);
                saveList.add(scenarioForceComposition);
            }
            saveBatch(saveList);
            scenarioPlatformService.saveScenarioPlatform(scenarioForceCompositionAddForm.getScenarioId(),versionId,scenarioForceCompositionAddForm.getSide(),scenarioForceCompositionAddForm.getPlatformTypeId(),saveList);
        }
    }

    @Override
    public void update(ScenarioForceCompositionEditForm scenarioForceCompositionEditForm) {
        // 校验名称是否存在
        validateNameExist(scenarioForceCompositionEditForm.getScenarioId(),scenarioForceCompositionEditForm.getName(),scenarioForceCompositionEditForm.getParentId(),scenarioForceCompositionEditForm.getId());
        if (ForceCompositionTypeEnum.PLATFORM_TYPE.getCode().equals(scenarioForceCompositionEditForm.getType())) {
            throw new ServiceException("暂不支持编辑装备");
        }
        ScenarioForceComposition scenarioForceComposition = BeanUtil.toBean(scenarioForceCompositionEditForm, ScenarioForceComposition.class);
        updateById(scenarioForceComposition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ScenarioForceCompositionDeleteForm scenarioForceCompositionDeleteForm) {
        removeById(scenarioForceCompositionDeleteForm.getId());
        scenarioPlatformService.deletePlatformByForceCompositionId(scenarioForceCompositionDeleteForm.getScenarioId(),scenarioForceCompositionDeleteForm.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm) {
        ScenarioForceComposition scenarioForceComposition = validateExist(scenarioForceCompositionCopyForm.getId());
        scenarioForceComposition.setName(scenarioForceComposition.getPlatformTypeName());
        ScenarioForceCompositionAddForm compositionAddForm = BeanUtil.toBean(scenarioForceComposition, ScenarioForceCompositionAddForm.class);
        compositionAddForm.setPlatformTypeNumber(1);
        create(compositionAddForm);
    }

    @Override
    public void exportExcel(ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<ScenarioForceComposition> queryWrapper = buildLambdaQueryWrapper(scenarioForceCompositionCopyForm.getScenarioId());
        queryWrapper.eq(ObjectUtil.isNotNull(scenarioForceCompositionCopyForm.getId()),ScenarioForceComposition::getId,scenarioForceCompositionCopyForm.getId());
        List<ScenarioForceComposition> scenarioForceCompositionList = list(queryWrapper);
        if (CollUtils.isEmpty(scenarioForceCompositionList)) {
            throw new ServiceException("导出数据为空");
        }

        Map<Long,ScenarioForceComposition> scenarioForceCompositionMap = new HashMap<>();
        if (ObjectUtil.isNotNull(scenarioForceCompositionCopyForm.getId())) {
            ScenarioForceComposition scenarioForceComposition = validateExist(scenarioForceCompositionList.get(0).getParentId());
            scenarioForceCompositionMap.put(scenarioForceComposition.getId(),scenarioForceComposition);
        } else {
            scenarioForceCompositionMap = CollUtils.listToMap(scenarioForceCompositionList,ScenarioForceComposition::getId);
        }

        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + "force_scenario_" + UUID.randomUUID() + ".xlsx");
        response.setHeader("Content-Type", "application/octet-stream");
        List<ScenarioForceCompositionExportVO> scenarioForceCompositionExportList = buildScenarioForceCompositionExportVO(scenarioForceCompositionList,scenarioForceCompositionMap);
        EasyExcel.write(response.getOutputStream(),ScenarioForceCompositionExportVO.class)
                .sheet("兵力编成")
                .doWrite(scenarioForceCompositionExportList);
    }

    private List<ScenarioForceCompositionExportVO> buildScenarioForceCompositionExportVO(List<ScenarioForceComposition> scenarioForceCompositionList,Map<Long,ScenarioForceComposition> scenarioForceCompositionMap) {
        List<ScenarioForceCompositionExportVO> result = new ArrayList<>();
        ScenarioForceCompositionExportVO scenarioForceCompositionExport;
        for (ScenarioForceComposition scenarioForceComposition : scenarioForceCompositionList) {
            scenarioForceCompositionExport = new ScenarioForceCompositionExportVO();
            result.add(scenarioForceCompositionExport);

            scenarioForceCompositionExport.setNodeName(scenarioForceComposition.getPlatformTypeName());
            if (scenarioForceCompositionMap.containsKey(scenarioForceComposition.getParentId())) {
                ScenarioForceComposition parent = scenarioForceCompositionMap.get(scenarioForceComposition.getParentId());
                scenarioForceCompositionExport.setParentName(parent.getName());
            }
            scenarioForceCompositionExport.setSide(scenarioForceComposition.getSide());
            scenarioForceCompositionExport.setNodeType(ForceCompositionTypeEnum.getDescription(scenarioForceComposition.getType()));
            scenarioForceCompositionExport.setPlatformTypeName(scenarioForceComposition.getPlatformTypeName());
            scenarioForceCompositionExport.setLatitude("0");
            scenarioForceCompositionExport.setLongitude("0");
            scenarioForceCompositionExport.setAltitude("0 meters");
            scenarioForceCompositionExport.setTotal("1");
            // TODO 总数、3D模型名称、2D模型资源名称
            scenarioForceCompositionExport.setName(scenarioForceComposition.getName());
        }
        return result;
    }

    private LambdaQueryWrapper<ScenarioForceComposition> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioForceComposition.class)
                .eq(ScenarioForceComposition::getScenarioId,scenarioId)
                .eq(ScenarioForceComposition::getVersionId,versionId);
    }

    private List<ScenarioForceCompositionVO> buildScenarioForceCompositionVOList(List<ScenarioForceComposition> scenarioForceCompositionList) {
        if (CollUtils.isEmpty(scenarioForceCompositionList)) {
            return Collections.emptyList();
        }
        // 获取根节点编组
        List<ScenarioForceComposition> rootForceCompositionList = CollUtils.filterToList(scenarioForceCompositionList, item -> item.getParentId().equals(Long.valueOf("0")));
        Map<Long, List<ScenarioForceComposition>> forceCompositionMap = CollUtils.groupBy(scenarioForceCompositionList, ScenarioForceComposition::getParentId);
        AtomicInteger num = new AtomicInteger();
        return buildScenarioForceCompositionTree(rootForceCompositionList,forceCompositionMap,num);
    }

    private List<ScenarioForceCompositionVO> buildScenarioForceCompositionTree(List<ScenarioForceComposition> rootForceCompositionList, Map<Long, List<ScenarioForceComposition>> forceCompositionMap,AtomicInteger num) {
        List<ScenarioForceCompositionVO> result = new ArrayList<>();
        ScenarioForceCompositionVO scenarioForceCompositionVO;
        for (ScenarioForceComposition scenarioForceComposition : rootForceCompositionList) {
            scenarioForceCompositionVO = BeanUtil.toBean(scenarioForceComposition,ScenarioForceCompositionVO.class);
            result.add(scenarioForceCompositionVO);
            scenarioForceCompositionVO.setPlatformNum(0);
            if (forceCompositionMap.containsKey(scenarioForceCompositionVO.getId())) {

                List<ScenarioForceComposition> scenarioForceCompositions = forceCompositionMap.get(scenarioForceCompositionVO.getId());

                List<ScenarioForceCompositionVO> forceCompositionList = buildScenarioForceCompositionTree(scenarioForceCompositions, forceCompositionMap, num);
                scenarioForceCompositionVO.setChildren(forceCompositionList);

                List<ScenarioForceCompositionVO> compositions = CollUtils.filterToList(forceCompositionList, item -> ForceCompositionTypeEnum.PLATFORM_TYPE.getCode().equals(item.getType()));
                num.set(num.get() + compositions.size());
                scenarioForceCompositionVO.setPlatformNum(num.get());
            }
        }
        return result;
    }

    private void validateType(String type, Long platformTypeId,Integer number) {
        if (ForceCompositionTypeEnum.PLATFORM_TYPE.getCode().equals(type) && (ObjectUtil.isNull(platformTypeId) || number <= 0)) {
            throw new ServiceException("添加装备参数异常");
        }
    }

    private void validateNameExist(Long scenarioId,String name, Long parentId, Long id) {
        LambdaQueryWrapper<ScenarioForceComposition> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        queryWrapper.eq(ScenarioForceComposition::getName,name)
                .eq(ScenarioForceComposition::getParentId,parentId)
                .ne(ObjectUtil.isNotNull(id),ScenarioForceComposition::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称已存在");
        }
    }


    private ScenarioForceComposition validateExist(Long id) {
        ScenarioForceComposition scenarioForceComposition = getById(id);
        if (ObjectUtil.isNull(scenarioForceComposition)) {
            throw new ServiceException("兵力编成不存在");
        }
        return scenarioForceComposition;
    }
}
