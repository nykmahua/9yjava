package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.config.ScenarioModeConfig;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.convert.IDSConfigConvert;
import com.vire.code.scenario.scenario.entity.convert.IDSNodeConvert;
import com.vire.code.scenario.scenario.entity.form.DSConfigCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSConfigModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationNode;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.mapper.DistributedSimulationConfigMapper;
import com.vire.code.scenario.scenario.mapper.DistributedSimulationNodeMapper;
import com.vire.code.scenario.scenario.mapper.GroupMapper;
import com.vire.code.scenario.scenario.service.IDistributedSimulationConfigService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DistributedSimulationConfigServiceImpl extends ServiceImpl<DistributedSimulationConfigMapper, DistributedSimulationConfig>
        implements IDistributedSimulationConfigService {


    @Autowired
    private IDSConfigConvert dsConfigConvert;

    @Autowired
    private IDSNodeConvert dsNodeConvert;

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private DistributedSimulationNodeMapper dsNodeMapper;

    @Autowired
    private GroupMapper groupMapper;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DSConfigVo getConfig(long scenarioId, String startupFile) {
        LambdaQueryWrapper<DistributedSimulationConfig> query = Wrappers.<DistributedSimulationConfig>lambdaQuery()
                .eq(DistributedSimulationConfig::getScenarioId, scenarioId)
                .eq(DistributedSimulationConfig::getStartupFile, startupFile);
        DistributedSimulationConfig config = baseMapper.selectOne(query);

        // 不存在时创建配置
        if (config == null) {
            DSConfigCreateRequest createRequest = new DSConfigCreateRequest();
            createRequest.setScenarioId(scenarioId);
            createRequest.setStartupFile(startupFile);
            config = create(createRequest);
        }
        DSConfigVo dsConfigVo = dsConfigConvert.toVo(config);

        List<DSNodeVo> nodes = getNodes(config.getId());
        dsConfigVo.setNodes(nodes);
        return dsConfigVo;
    }

    private List<DSNodeVo> getNodes(Long id) {
        LambdaQueryWrapper<DistributedSimulationNode> query = Wrappers.<DistributedSimulationNode>lambdaQuery().
                eq(DistributedSimulationNode::getConfigId, id);
        List<DistributedSimulationNode> nodes = dsNodeMapper.selectList(query);
        List<DSNodeVo> nodeVos = dsNodeConvert.toVo(nodes);
        if (nodeVos == null) {
            return null;
        }

        List<Long> userIds = nodeVos.stream()
                .map(DSNodeVo::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Long, String> userMap = ResultHandleUtil.handle(
                () -> userFeign.userNameMap(userIds), "获取用户信息失败");
        for (DSNodeVo nodeVo : nodeVos) {
            nodeVo.setUserName(userMap.get(nodeVo.getUserId()));
        }

        return nodeVos;
    }

    private DistributedSimulationConfig create(DSConfigCreateRequest request) {
        DistributedSimulationConfig config = dsConfigConvert.toEntity(request);
        baseMapper.insert(config);
        return config;
    }

    @Override
    public void modify(long id, DSConfigModifyRequest request) {
        DistributedSimulationConfig config = baseMapper.selectById(id);
        if (config == null) {
            throw new ServiceException("分布式仿真配置不存在");
        }

        DistributedSimulationConfig entity = dsConfigConvert.toEntity(request);
        entity.setId(id);
        baseMapper.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);

        LambdaQueryWrapper<DistributedSimulationNode> query = Wrappers.<DistributedSimulationNode>lambdaQuery()
                .eq(DistributedSimulationNode::getConfigId, id);
        dsNodeMapper.delete(query);
    }

    @Override
    public String getEngineUrl(Long scenarioId) {
        DSNodeVo node = getNode(scenarioId);
        return node != null ? node.getEngineUrl() : null;
    }

    @Override
    public DSNodeVo getNode(Long scenarioId) {
        Long userId = LoginUtil.currentUserId();
        LambdaQueryWrapper<DistributedSimulationNode> query = Wrappers.<DistributedSimulationNode>lambdaQuery()
                .eq(DistributedSimulationNode::getScenarioId, scenarioId)
                .eq(DistributedSimulationNode::getUserId, userId);
        DistributedSimulationNode node = dsNodeMapper.selectOne(query);
        if (node == null) {
            return null;
        }
        return dsNodeConvert.toVo(node);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void dispatchScenario(long id) throws IOException {
        DistributedSimulationConfig config = baseMapper.selectById(id);
        if (config == null) {
            throw new ServiceException("分布式配置不存在");
        }

        LambdaQueryWrapper<DistributedSimulationNode> query = Wrappers.<DistributedSimulationNode>lambdaQuery().
                eq(DistributedSimulationNode::getConfigId, id);
        List<DistributedSimulationNode> nodes = dsNodeMapper.selectList(query);
        if (nodes == null || nodes.isEmpty()) {
            log.info("分布式配置{}中不存在节点", id);
            return;
        }

        Scenario scenario = scenarioService.getById(config.getScenarioId());
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        // 获取想定文件
        String scenarioPath = createTempScenario(scenario.getFileId());
        String scenarioName = scenario.getScenarioName();

        int applicationId = 1;
        for (DistributedSimulationNode node : nodes) {
            // 删除绑定的旧想定
            Long oldScenarioId = node.getScenarioId();
            if (oldScenarioId != null && oldScenarioId != 0L) {
                Long currentUserId = LoginUtil.currentUserId();
                scenarioService.deleteByIds(Collections.singletonList(oldScenarioId), currentUserId, true);
            }

            // 生成启动文件
            String startupFile = createStartupScript(applicationId, scenarioPath, config, node);

            // 压缩想定
            Path tmpScenarioZipPath = CommonUtil.getTmpPath("scenario", UUID.fastUUID().toString(true),
                    "dis_scenario.zip");
            Files.createDirectories(tmpScenarioZipPath.getParent());
            ParallelUtil.zip(scenarioPath, tmpScenarioZipPath.toString());
            String scenarioZipPath = tmpScenarioZipPath.normalize().toAbsolutePath().toString();

            // 创建想定
            Group group = getOrCreateGroup(node.getUserId());
            String newScenarioName = scenarioName + "_" + node.getName();
            Long scenarioId = createScenario(newScenarioName, scenarioZipPath, startupFile, group.getId());

            // 修改节点绑定的想定
            modifyNodeScenarioId(node.getId(), scenarioId);

            applicationId++;
        }
    }

    private String createTempScenario(Long fileId) {
        boolean parallel = ApplicationContext.getBean(ScenarioModeConfig.class).isParallel();
        File file = MinioUtil.downloadAndUnzipFile(fileId, ScenarioCacheUtil.getScenarioCacheUuidPath(), parallel);
        String[] list = file.list();
        assert list != null;
        if (list.length != 1) {
            throw new ServiceException("想定文件结构错误");
        }
        return Paths.get(file.getPath(), list[0]).normalize().toAbsolutePath().toString();
    }

    private String createStartupScript(
            int applicationId,
            String scenarioPath,
            DistributedSimulationConfig config,
            DistributedSimulationNode node) throws IOException {

        DistributedSimulationConfig.XioInterface xioInterface = config.getXioInterface();
        DistributedSimulationConfig.DisInterface disInterface = config.getDisInterface();

        StringBuilder sb = new StringBuilder();

        sb.append("include_once ").append(config.getStartupFile()).append("\n\n");
        if (xioInterface != null) {
            sb.append("xio_interface\n");
            sb.append("   broadcast ").append(xioInterface.getBroadcast()).append("\n");
            sb.append("   port ").append(xioInterface.getPort()).append("\n");
            sb.append("   debug yes\n");
            sb.append("   connect_to_simulations\n");
            sb.append("   auto_dis_mapping yes\n");
            sb.append("end_xio_interface\n\n");
        }

        PlatAndTypeListVo platAndTypeList = getPlatformAndTypeList(scenarioPath, config.getStartupFile());
        List<PlatAndTypeListVo.Platform> platformTypes = platAndTypeList.getPlatformTypes();
        List<PlatAndTypeListVo.Platform> platforms = platAndTypeList.getPlatforms();

        if (disInterface != null) {
            sb.append("dis_interface\n");
            sb.append("   broadcast ").append(disInterface.getBroadcast()).append("\n");
            sb.append("   port ").append(disInterface.getPort()).append("\n");
            sb.append("   application ").append(applicationId).append("\n");
            sb.append("   site 22\n");
            sb.append("   autostart\n");
            sb.append("   log_created_entities\n");
            sb.append("   exercise 1\n");
            sb.append("   join_exercise\n\n");

            if (platformTypes != null) {
                for (int i = 0; i < platformTypes.size(); i++) {
                    PlatAndTypeListVo.Platform platformType = platformTypes.get(i);
                    sb.append("   entity_type ")
                            .append(platformType.getName()).append(" ")
                            .append("1:2:225:1:10:1:").append(i)
                            .append("\n");
                }
            }

            sb.append("end_dis_interface\n\n");
        }

        List<String> entities = node.getEntities();
        List<String> types = node.getTypes();

        sb.append("platform_availability\n");
        sb.append("   default availability 1.0\n\n");
        if (entities != null && platforms != null) {
            for (PlatAndTypeListVo.Platform platform : platforms) {
                String name = platform.getName();
                if (!entities.contains(name)) {
                    sb.append("   name ").append(name).append(" availability 0").append("\n");
                }
            }
        }
        if (types != null && platformTypes != null) {
            for (PlatAndTypeListVo.Platform platformType : platformTypes) {
                String name = platformType.getName();
                if (!types.contains(name)) {
                    sb.append("   type ").append(name).append(" availability 0").append("\n");

                }
            }
        }

        if (entities == null && types == null && platforms != null) {
            for (PlatAndTypeListVo.Platform platform : platforms) {
                String name = platform.getName();
                sb.append("   name ").append(name).append(" availability 0").append("\n");
            }
        }

        sb.append("end_platform_availability\n\n");

        String name = "v_distributed_simulation.txt";

        File file = Paths.get(scenarioPath).resolve(name).toFile();
        FileUtils.writeStringToFile(file, sb.toString(), "UTF-8");

        return name;
    }

    private PlatAndTypeListVo getPlatformAndTypeList(String scenarioPath, String startupFile) {
        PlatAndTypeListVo platAndTypeList = new PlatAndTypeListVo();
        int id = -98;
        try {
            String path = Paths.get(scenarioPath, startupFile).normalize().toAbsolutePath().toString();
            ScenarioNativeUtil.instance.SetWorkPath(id, "tmp_scenario", path);
            String res = ScenarioNativeUtil.instance.GetPlatformTypes(id);


            String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(id);
            List<PlatformVo> platforms = LibResultUtil.handleList(platformsJson, PlatformVo.class);
            List<PlatAndTypeListVo.Platform> platformVos = new ArrayList<>();
            if (platforms != null) {
                for (PlatformVo platform : platforms) {
                    PlatAndTypeListVo.Platform platformVo = new PlatAndTypeListVo.Platform();
                    platformVo.setName(platform.getName());
                    platformVo.setSide(platform.getSide());
                    platformVos.add(platformVo);
                }
            }

            List<PlatformTypeVo> platformTypes = LibResultUtil.handleList(res, PlatformTypeVo.class);
            List<PlatAndTypeListVo.Platform> platformTypeVos = new ArrayList<>();
            if (platformTypes != null) {
                TreeUtil.walk(platformTypes, PlatformTypeVo::getChildren, (platformType) -> {
                    String name = platformType.getName();
                    if (!StringUtils.equals(name, "WSF_PLATFORM")) {
                        PlatAndTypeListVo.Platform platformVo = new PlatAndTypeListVo.Platform();
                        platformVo.setName(platformType.getName());
                        platformVo.setSide(platformType.getSide());
                        platformTypeVos.add(platformVo);
                    }
                });
            }

            platAndTypeList.setPlatforms(platformVos);
            platAndTypeList.setPlatformTypes(platformTypeVos);
        } finally {
            ScenarioNativeUtil.instance.RemoveScenario(id);
        }

        return platAndTypeList;
    }


    private Long createScenario(String scenarioName, String scenarioZipPath, String startupFile, Long groupId) throws IOException {
        File scenarioZipFile = Paths.get(scenarioZipPath).toFile();
        if (!scenarioZipFile.exists()) {
            log.error("想定文件{}不存在", scenarioZipFile);
            throw new ServiceException("想定文件不存在");
        }

        MultipartFile file = new MockMultipartFile(
                "file", "dis_scenario.zip", "application/zip",
                Files.newInputStream(Paths.get(scenarioZipPath)));
        ScenarioVo scenarioVo = scenarioService.addByFile(groupId, scenarioName, file, Constants.IS_CASE_NO);

        Scenario scenario = new Scenario();
        scenario.setId(scenarioVo.getId());
        scenario.setUsedStartTxt(startupFile);
        scenarioService.updateById(scenario);

        return scenarioVo.getId();
    }

    private void modifyNodeScenarioId(Long nodeId, Long scenarioId) {
        DistributedSimulationNode node = new DistributedSimulationNode();
        node.setId(nodeId);
        node.setScenarioId(scenarioId);
        dsNodeMapper.updateById(node);
    }

    private Group getOrCreateGroup(Long userId) {
        String name = "分布式仿真";
        LambdaQueryWrapper<Group> query = Wrappers.<Group>lambdaQuery()
                .eq(Group::getIsCase, Constants.IS_CASE_NO)
                .eq(Group::getIsDelete, CommonConstants.FALSE)
                .eq(Group::getCreateBy, userId)
                .eq(Group::getName, name);
        Group group = groupMapper.selectOne(query);
        if (group == null) {
            group = new Group();
            group.setName(name);
            group.setIsCase(Constants.IS_CASE_NO);
            group.setIsDelete(CommonConstants.FALSE);
            group.setCreateBy(userId);
            group.setCreateTime(new Date());
            group.setUpdateBy(userId);
            group.setUpdateTime(new Date());
            groupMapper.insert(group);
        }
        return group;
    }

}




