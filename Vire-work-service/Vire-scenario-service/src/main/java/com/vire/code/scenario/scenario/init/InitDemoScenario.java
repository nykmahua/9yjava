package com.vire.code.scenario.scenario.init;

import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.config.ScenarioModeConfig;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.form.GroupSearchForm;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/27 14:00
 */
@Component
@Slf4j
public class InitDemoScenario implements ApplicationRunner {
    @Autowired
    private SchemaHistoryManager historyManager;
    @Value("${init_case_dir:}")
    private String initCaseDir;
    @Autowired
    private IScenarioService scenarioService;
    @Autowired
    private IGroupService groupService;

    @Autowired
    private ScenarioModeConfig scenarioModeConfig;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        //使用默认的管理员账户
        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");
        history.setDescription("初始化导入想定案例");
        history.setInstalledBy("system");
        List<File> scenarioFileList = getAllFiles();
        String fileMd5 = fileListToMd5(scenarioFileList);
        history.setScript("想定案例库" + fileMd5);
        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            //等待Minio服务启动
            waitMinioServiceUp();

            File file = new File(initCaseDir);
            log.info("上传案例，扫描路径：{}", file.getAbsolutePath());
            GroupSearchForm form = new GroupSearchForm();
            form.setSize(999);
            form.setIsCase(Constants.IS_CASE_YES);
            Page<GroupListInfoVo> list = groupService.selectList(1L, form);
            // 使用 Remark 去匹配文件夹名称
            Map<String, GroupListInfoVo> map = CommonUtil.toMap(list.getRecords(), GroupListInfoVo::getRemark);

            List<File> failFiles = new ArrayList<>();
            List<File> repeatFiles = new ArrayList<>();
            dealUploadCase(failFiles, repeatFiles, map, scenarioFileList);

            if (failFiles.size() > 0) {
                log.error("案例上传失败，请尝试重新启动: 失败个数:{}, 详情:{}", failFiles.size(), failFiles.stream().map(File::getName).collect(Collectors.toList()));
                // 案例上传失败不再停止服务, 输出日志即可
//                throw new ServiceException("案例初始化失败，失败个数：" + failFiles.size());
            } else {
                log.info("案例上传成功{}个，因重复忽略{}个", scenarioFileList.size(), repeatFiles.size());
            }
        });
    }

    public void dealUploadCase(List<File> failFiles, List<File> repeatFiles, Map<String, GroupListInfoVo> map, List<File> scenarioFileList) {
        boolean parallel = scenarioModeConfig.isParallel();
        log.info("上传案例, 当前模式:{}", parallel ? "并行" : "串行");
        if (parallel) {
            ExecutorService service = Executors.newFixedThreadPool(10);
            ConcurrentHashMap<Runnable, Integer> taskRetryMap = new ConcurrentHashMap<>();
            List<Future<?>> taskResultList = Collections.synchronizedList(new ArrayList<>());
            for (File f : scenarioFileList) {
                String dirName = f.getParentFile().getName();
                GroupListInfoVo groupVo = map.get(dirName);
                if (groupVo == null) {
                    log.info("找不到相关想定分组,忽略文件：{}", f);
                    continue;
                }
                Runnable[] task = new Runnable[1];
                task[0] = () -> {
                    try {
                        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
                        scenarioService.addByFile(groupVo.getId(), null, new InputStreamMultipartFile("file", f), Constants.IS_CASE_YES);
                    } catch (ServiceException e) {
                        String message = e.getMessage();
                        log.info("未上传想定：{}", message);
                        if (!message.contains("重复")) {
                            int countRetry = taskRetryMap.compute(task[0], (k, v) -> v == null ? 1 : v + 1);
                            int maxRetry = 3;
                            if (countRetry <= maxRetry) {
                                log.info("案例({})初始化上传失败，1s后进行重试，计数：{}/{}, 错误：{}", f.getName(), countRetry, maxRetry, e.getMessage());
                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException ex) {
                                    throw new RuntimeException(ex);
                                }
                                taskResultList.add(service.submit(task[0]));
                            } else {
                                failFiles.add(f);
                            }
                        } else {
                            repeatFiles.add(f);
                        }
                    } catch (Throwable e) {
                        log.error("案例上传失败，文件：{}", f.getName(), e);
                        failFiles.add(f);
                    }
                };
                taskResultList.add(service.submit(task[0]));
            }
            //等待所有任务结束
            for (Future<?> future : taskResultList) {
                try {
                    future.get(3, TimeUnit.MINUTES);
                } catch (Exception e) {
                    log.error("等待案例上传失败", e);
                }
            }
            service.shutdownNow();
        } else {
            for (File f : scenarioFileList) {
                String dirName = f.getParentFile().getName();
                GroupListInfoVo groupVo = map.get(dirName);
                if (groupVo == null) {
                    log.info("找不到相关想定分组,忽略文件：{}", f);
                    return;
                }
                try {
                    LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
                    scenarioService.addByFile(groupVo.getId(), null, new InputStreamMultipartFile("file", f), Constants.IS_CASE_YES);
                } catch (ServiceException e) {
                    String message = e.getMessage();
                    log.info("未上传想定: {}", message);
                    if (!message.contains("重复")) {
                        failFiles.add(f);
                    } else {
                        repeatFiles.add(f);
                    }
                } catch (Throwable e) {
                    log.error("案例上传失败，文件：{}", f.getName(), e);
                    failFiles.add(f);
                }
            }
        }
    }


    private List<File> getAllFiles() {
        File file = new File(initCaseDir);
        ArrayList<File> files = new ArrayList<>();
        log.info("上传案例，扫描路径：{}", file.getAbsolutePath());
        FileUtil.walkFiles(file, (f) -> {
            if (!f.isFile() || !Objects.equals(FileUtil.getSuffix(f).toLowerCase(), "zip")) {
                log.info("忽略文件：{}", f);
                return;
            }
            files.add(f);
        });
        return files;
    }

    /**
     * 获取所有文件名，并排序计算md5值
     */
    private String fileListToMd5(List<File> files) {
        String fileStr = files.stream().map(File::getName).sorted().collect(Collectors.joining(","));
        return SecureUtil.md5(fileStr);
    }

    private void waitMinioServiceUp() {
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
    }
}
