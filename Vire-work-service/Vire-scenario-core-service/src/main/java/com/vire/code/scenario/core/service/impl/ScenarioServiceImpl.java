package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.scenario.core.entity.form.scenario.scenario.*;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioComponentVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioPlatformTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.UserFeign;
import com.vire.code.scenario.core.feign.vo.PlatformTypeVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioMapper;
import com.vire.code.scenario.core.service.IScenarioService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * <p>
 * 仿真想定表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
@Service
public class ScenarioServiceImpl extends ServiceImpl<ScenarioMapper, Scenario> implements IScenarioService {

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private UserFeign userFeign;

    @Resource
    private PlatformTypeFeign platformTypeFeign;

    @Resource
    private XMinioClient xMinioClient;

    @Override
    public List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm) {
        List<Scenario> scenarioList = selectListByGroupIdAndIsCase(scenarioSearchForm.getGroupId(), scenarioSearchForm.getIsCase());
        if (CollUtils.isEmpty(scenarioList)) {
            return Collections.emptyList();
        }
        List<ScenarioVO> scenarioVOS = BeanUtil.copyToList(scenarioList, ScenarioVO.class);
        List<Long> userIds = CollUtils.mapToList(scenarioVOS, ScenarioVO::getCreatedBy);

        Map<Long, String> userNameMap = FeignUtils.invokeAndGetData(() -> userFeign.userNameMap(userIds), ErrorConstants.USER_FEIGN_ERROR_MESSAGE);
        scenarioVOS.forEach(item -> {
            if (userNameMap.containsKey(item.getCreatedBy())) {
                item.setAuthorName(userNameMap.get(item.getCreatedBy()));
            }
        });
        return scenarioVOS;

    }

    @Override
    public Long saveScenario(ScenarioAddForm scenarioAddForm) {
        validateNameExist(scenarioAddForm.getScenarioName(),scenarioAddForm.getIsCase(),null);
        Scenario scenario = BeanUtil.toBean(scenarioAddForm, Scenario.class);
        save(scenario);
        return scenario.getId();
    }

    @Override
    public void editScenario(ScenarioEditForm scenarioEditForm) {
        validateNameExist(scenarioEditForm.getScenarioName(),scenarioEditForm.getIsCase(),scenarioEditForm.getId());
        Scenario scenario = BeanUtil.toBean(scenarioEditForm, Scenario.class);
        updateById(scenario);
    }

    @Override
    public void deleteScenario(Long scenarioId) {
        removeById(scenarioId);
    }

    @Override
    public void editUseVersion(Long scenarioId, Long versionId) {
        LambdaUpdateWrapper<Scenario> updateWrapper = Wrappers.lambdaUpdate(Scenario.class)
                .eq(Scenario::getId, scenarioId)
                .set(Scenario::getVersionId, versionId);
        update(updateWrapper);
    }

    @Override
    public Long getUseVersion(Long scenarioId) {
        Scenario scenario = validateExist(scenarioId);
        if (ObjectUtil.isNull(scenario.getVersionId())) {
            throw new ServiceException("想定版本不存在");
        }
        return scenario.getVersionId();
    }

    @Override
    public Long copy(Long scenarioId,String scenarioName) {
        Scenario scenario = getById(scenarioId);
        scenario.reset();
        scenario.setScenarioName(scenarioName);
        save(scenario);
        return scenario.getId();
    }

    @Override
    public List<ScenarioPlatformTypeVO> getPlatformTypes(ScenarioGeneralSearchForm scenarioGeneralSearchForm) {
        List<ScenarioPlatformTypeVO> result = new ArrayList<>();
        ScenarioPlatformTypeVO scenarioPlatformTypeVO = initDefaultPlatformTypeVO(result);
        List<PlatformTypeVO> platformTypeVOS = FeignUtils.invokeAndGetData(() -> platformTypeFeign.getPlatformTypeList(scenarioGeneralSearchForm.getSearchKey()), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        buildScenarioPlatformTypeVO(scenarioPlatformTypeVO,platformTypeVOS);
        return result;
    }

    private void buildScenarioPlatformTypeVO(ScenarioPlatformTypeVO scenarioPlatformTypeVO, List<PlatformTypeVO> platformTypeList) {
        if (CollUtils.isEmpty(platformTypeList)) {
            return;
        }

        List<ScenarioPlatformTypeVO> result = new ArrayList<>();
        ScenarioPlatformTypeVO scenarioPlatformType;
        for (PlatformTypeVO platformType : platformTypeList) {
            scenarioPlatformType = new ScenarioPlatformTypeVO();
            // TODO icon
            scenarioPlatformType.setId(platformType.getId());
            scenarioPlatformType.setName(platformType.getName());
            scenarioPlatformType.setSide(platformType.getSide());
            scenarioPlatformType.setSpatialDomain(platformType.getSpatialDomain());
            scenarioPlatformType.setState(platformType.getState());
            scenarioPlatformType.setCategoryName(platformType.getCategoryName());
            result.add(scenarioPlatformType);
        }
        scenarioPlatformTypeVO.setChildren(result);
    }

    @Override
    public Map<String, List<ScenarioComponentVO>> getComponentList(ScenarioGeneralSearchForm scenarioGeneralSearchForm) {
        Map<String, List<ScenarioComponentVO>> resultMap = new HashMap<>();
        resultMap.put("传感器",new ArrayList<>());
        resultMap.put("处理器",new ArrayList<>());
        resultMap.put("推进器",new ArrayList<>());
        resultMap.put("武器",new ArrayList<>());
        resultMap.put("通信",new ArrayList<>());
        return resultMap;
    }

    @Override
    public void updateScenario(Long scenarioId,Long fileId,String startUpFile) {
        Scenario scenario = new Scenario();
        scenario.setId(scenarioId);
        scenario.setFileId(fileId);
        scenario.setStartUpTxt(startUpFile);
        updateById(scenario);
    }

    @Override
    public void download(Long scenarioId, HttpServletResponse response) throws IOException {
        Scenario scenario = validateExist(scenarioId);
        // 是否处于编辑状态
        ServletOutputStream outputStream = response.getOutputStream();


        CommonUtil.setHeaderFileName(response, scenario.getScenarioName() + ".zip");
        Long fileId = scenario.getFileId();
        if (fileId == null) {
            throw new ServiceException("想定文件id不存在");
        }
        try (InputStream input = new BufferedInputStream(xMinioClient.get(fileId), 1 << 20)) {
            byte[] buffer = new byte[1 << 20];
            int len;
            while ((len = input.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
        }

//
//        String srcDir = null;
//        //无模型库,转发到minio服务
//        File file = MinioUtil.downloadAndUnzipFile(scenario.getFileId(), ScenarioCache.getScenarioCacheUuidPath());
//        String[] list = file.list();
//        assert list != null;
//        if (list.length != 1) {
//            throw new ServiceException("想定文件结构错误");
//        }
//        srcDir = file.getAbsolutePath() + "/" + list[0];
//        try {
//            CommonUtil.setHeaderFileName(response, scenario.getScenarioName() + ".zip");
//            ParallelUtil.zip(outputStream, StandardCharsets.UTF_8, true, pathName -> true, new File(srcDir));
//        } finally {
//            ScenarioCache.safeCleanCache(srcDir);
//        }
        outputStream.flush();
        outputStream.close();
    }

    @Override
    public void open(ScenarioOpenForm scenarioOpenForm) {
        Scenario scenario = new Scenario();
        scenario.setId(scenarioOpenForm.getScenarioId());
        scenario.setVersionId(scenarioOpenForm.getVersionId());
        updateById(scenario);

        scenarioCache.setCurrentVersionId(scenarioOpenForm.getScenarioId(),scenario.getVersionId());
    }

    @Override
    public void validateNameExist(String scenarioName) {
        LambdaQueryWrapper<Scenario> queryWrapper = Wrappers.lambdaQuery(Scenario.class)
                .eq(Scenario::getScenarioName, scenarioName);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("想定名称重复");
        }
    }


    private ScenarioPlatformTypeVO initDefaultPlatformTypeVO(List<ScenarioPlatformTypeVO> result) {
        ScenarioPlatformTypeVO platformType = new ScenarioPlatformTypeVO();
        platformType.setName("WSF_PLATFORM");
        platformType.setSpatialDomain("其他平台");
        result.add(platformType);
        return platformType;
    }

    private List<Scenario> selectListByGroupIdAndIsCase(Long groupId,Integer isCase) {
        LambdaQueryWrapper<Scenario> queryWrapper = buildLambdaQueryWrapper(groupId, isCase);
        return list(queryWrapper);
    }

    private Scenario validateExist(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario)) {
            throw new ServiceException("想定不存在");
        }
        return scenario;
    }


    private void validateNameExist(String scenarioName,Integer isCase,Long scenarioId) {

    }

    private LambdaQueryWrapper<Scenario> buildLambdaQueryWrapper(Long groupId,Integer isCase) {
        return  Wrappers.lambdaQuery(Scenario.class)
                .eq(Scenario::getGroupId, groupId)
                .eq(ObjectUtil.isNotNull(isCase),Scenario::getIsCase, isCase);
    }
}
