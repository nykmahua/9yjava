package com.vire.code.scenario.scenario.init;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryStatusEnum;
import com.vire.code.scenario.module.service.VcsService;
import com.vire.code.scenario.scenario.entity.form.ScenarioAddForm;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.ScenarioVo;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/27 14:00
 */
@Component
@Slf4j
public class InitRemoteScenario implements ApplicationRunner {
    @Autowired
    private IScenarioService scenarioService;
    @Autowired
    private IGroupService groupService;
    @Autowired
    private RemoteScenarioInitProperties properties;
    @Autowired
    private VcsService vcsService;

    @Override
    public void run(ApplicationArguments args) {
        List<RemoteScenarioInitProperties.RemoteScenarioConfig> config = properties.getConfig();
        if (CollectionUtil.isEmpty(config)) {
            return;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
        DiscoveryClient discoveryClient = ApplicationContext.getBean(DiscoveryClient.class);
        ServiceInstance instance = null;
        int max = 600;
        int count = 0;
        while (instance == null && count < max) {
            count++;
            discoveryClient.getInstances("minio-service");
            instance = client.choose("minio-service");
            if (instance == null) {
                log.info("minio服务未启动，等待1s");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            } else {
                try {
                    String s = HttpUtil.get(instance.getUri().toString() + "/actuator/health", 1000);
                    JsonNode node = JacksonUtil.readValue(s, JsonNode.class);
                    boolean up = node.get("status").asText().equals("UP");
                    if (up) {
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (instance == null) {
            throw new ServiceException("启动失败：minio服务尚未启动，初始化导入想定案例失败");
        }

        for (RemoteScenarioInitProperties.RemoteScenarioConfig remoteScenarioConfig : config) {
            executorService.submit(() -> {
                try {
                    LoginUtil.cacheUser(1L);
                    addScenario(remoteScenarioConfig);
                } catch (Exception e) {
                    log.error("创建远程想定库失败, name:{}", remoteScenarioConfig.getName(), e);
                } finally {
                    LoginUtil.remove();
                }
            });
        }
        executorService.shutdown();
    }

    public void addScenario(RemoteScenarioInitProperties.RemoteScenarioConfig config) {
        List<Group> groupList = groupService.list(new LambdaQueryWrapper<Group>()
                .eq(Group::getIsDelete, CommonConstants.FALSE)
                .eq(Group::getName, config.getGroupName()));
        if (CollectionUtil.isEmpty(groupList)) {
            log.warn("案例组不存在, 放弃创建, name:{}, groupName:{}", config.getName(), config.getGroupName());
            return;
        }
        Long groupId = groupList.get(0).getId();

        VcsService.RepositoryInfo info = vcsService.cloneShallowRemoteRepositoryToLocal(config.getRemoteUri(), config.getAccessToken(), config.getBranch(), config.getSubDir());
        String commitHash = info.getCommitHash();
        String scenarioTotalDir = StringUtils.isNotBlank(config.getSubDir()) ? Paths.get(info.getDir(), config.getSubDir()).toAbsolutePath().toString() : info.getDir();
        try {
            walkDir(new File(scenarioTotalDir), file -> {
                // file是文件夹
                String docPath = file.toPath().resolve("doc").toAbsolutePath().toString();
                if (FileUtil.exist(docPath)) {
                    // 存在docPath则，则将其
                    Optional<String> startUpTxtExist = FileUtil.listFileNames(file.toPath().toAbsolutePath().toString()).stream().filter(a -> a.endsWith(".txt")).findAny();
                    if (startUpTxtExist.isPresent()) {
                        saveScenario(groupId, file.getName(), scenarioTotalDir, Paths.get(scenarioTotalDir).relativize(file.toPath()).toString(), commitHash, config);
                    }
                }
            });
        } finally {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(scenarioTotalDir));
            } catch (Exception ignore) {
            }
        }
    }

    private static void walkDir(File file, Consumer<File> consumer) {
        if (file.isDirectory()) {
            consumer.accept(file);
            final File[] subFiles = file.listFiles();
            if (ArrayUtil.isNotEmpty(subFiles)) {
                for (File tmp : subFiles) {
                    walkDir(tmp, consumer);
                }
            }
        }
    }

    private void saveScenario(Long groupId, String scenarioName, String cacheDir, String scenarioPath, String commitHash,
                              RemoteScenarioInitProperties.RemoteScenarioConfig config) {
        String scenarioCacheDir = Paths.get(cacheDir, scenarioPath).toAbsolutePath().toString();
        List<Scenario> scenarioList = scenarioService.list(new LambdaQueryWrapper<Scenario>()
                .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                .eq(Scenario::getIsCase, CommonConstants.TRUE)
                .eq(Scenario::getGroupId, groupId)
                .eq(Scenario::getScenarioName, scenarioName));
        if (CollectionUtil.isNotEmpty(scenarioList)) {
            log.warn("案例已存在, 放弃创建, name:{}, groupName:{}", scenarioName, config.getGroupName());
            return;
        }

        ScenarioAddForm scenarioAddForm = new ScenarioAddForm();
        scenarioAddForm.setScenarioName(scenarioName);
        scenarioAddForm.setIsCase(CommonConstants.TRUE);
        scenarioAddForm.setGroupId(groupId);
        ScenarioVo scenarioVo = scenarioService.saveScenario(scenarioAddForm, LoginUtil.currentUserId());
        Long scenarioId = scenarioVo.getId();
        log.debug("执行远程想定创建完成, 开始同步远程想定, name:{}", scenarioPath);

        Scenario scenarioUpdate = new Scenario();
        scenarioUpdate.setId(scenarioId);
        scenarioUpdate.setIsRemote(CommonConstants.TRUE);
        scenarioUpdate.setRemoteUri(config.getRemoteUri());
        scenarioUpdate.setAccessToken(config.getAccessToken());
        scenarioUpdate.setBranch(config.getBranch());
        scenarioUpdate.setSubDir(config.getSubDir());
        scenarioUpdate.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        scenarioUpdate.setSyncTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        scenarioService.updateById(scenarioUpdate);
        try {
            scenarioService.syncRemoteScenario(scenarioId, scenarioCacheDir, commitHash);
        } finally {
            scenarioService.endSyncing(scenarioId);
        }
    }
}
