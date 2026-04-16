package com.vire.code.task.service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.para.SetPluginAutoLoadReq;
import com.vire.code.base.feign.entity.vo.MyDefaultServiceInstance;
import com.vire.code.base.feign.entity.vo.PluginResourceListVo;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.config.ServiceManageConfig;
import com.vire.code.task.controller.ServiceListVo;
import com.vire.code.task.entity.form.RestartDefaultWithPluginReq;
import com.vire.code.task.entity.form.ServiceInstanceControlReq;
import com.vire.code.task.entity.form.StartNewServiceWithPluginReq;
import com.vire.code.task.service.IServiceManage;
import com.vire.code.task.utils.K8sUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 9:34
 */
@Slf4j
@Service
public class ServiceManageImpl implements IServiceManage {

    @Autowired
    private InetUtils inetUtils;


    @Autowired
    private DiscoveryClient discoveryClient;
    @Autowired
    private ScenarioFeignClient scenarioFeignClient;
    @Autowired
    private ServiceManageConfig serviceManageConfig;


    @Override
    public List<ServiceListVo> list() {
        List<String> services = discoveryClient.getServices();
        List<ServiceInstance> allInstances = new ArrayList<>();
        for (String service : services) {
            if (!service.endsWith("-service")) {
                //跳过其他基础服务，如dm8,minio等
                continue;
            }
            List<ServiceInstance> instances = discoveryClient.getInstances(service);
            allInstances.addAll(instances);
            //获取想定编辑的所有编辑器进程
            if (service.equals(serviceManageConfig.getScenarioService().getServiceName())) {
                for (ServiceInstance instance : instances) {
                    HttpRequest post = HttpUtil.createPost("http://" + instance.getHost() + ":" + instance.getPort() + "/editorServer/listSelfEditorsWithInstance");
                    HashMap<String, String> headers = new HashMap<>();
                    headers.put("x-client-token-user", LoginUtil.currentUserId() + "");
                    post.addHeaders(headers);
                    HttpResponse response = post.execute();
                    String body = response.body();
                    response.close();
                    Result<List<MyDefaultServiceInstance>> listResult = JacksonUtil.readValue(body, new TypeReference<Result<List<MyDefaultServiceInstance>>>() {
                    });
                    if (listResult.isFail()) {
                        log.info("获取想定编辑编辑器进程失败:{}", listResult.getMsg());
                    }
                    allInstances.addAll(listResult.getData());
                }
            }
        }
        if (serviceManageConfig.getRunEnv() == ServiceManageConfig.RunEnv.WINDOWS) {
            //windows单机环境手动添加mission，reviewer
            addServiceInstance(allInstances);
        }

        return convertServiceListVo(allInstances);
    }

    @Override
    public ServiceListVo getEngineStatus() {
        InetUtils.HostInfo hostInfo = inetUtils.findFirstNonLoopbackHostInfo();
        String ipAddress = hostInfo.getIpAddress();

        int processPort = 0;
        HashMap<String, String> missionMetaData = new HashMap<>();
        boolean healthy = false;

        //增加mission的状态
        try {
            ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
            File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Process process = RuntimeUtil.exec(null, file, "cmd", "/c", missionService.getStatusCmd());
            String missionResult = RuntimeUtil.getResult(process);
            String missionPid = getProcessPid(missionResult);
            processPort = getProcessPort(missionPid);
            int exitValue = process.exitValue();
            healthy = exitValue == 0;
        } catch (Exception e) {
            log.info("仿真运行找不到");
            missionMetaData.put("healthy", "false");
        }

        if (healthy) {
            missionMetaData.put("healthy", "true");
        } else {
            missionMetaData.put("healthy", "false");
        }

        MyDefaultServiceInstance mission = new MyDefaultServiceInstance("",
                serviceManageConfig.getRunnerService().getServiceName(), ipAddress, processPort, false, missionMetaData);

        List<ServiceListVo> servicesStatus = convertServiceListVo(Collections.singletonList(mission));

        ServiceListVo status = servicesStatus.get(0);
        if (!healthy) {
            status.setUri("");
            status.setPort(0);
        }

        return status;
    }


    private void addServiceInstance(List<ServiceInstance> allInstances) {
        InetUtils.HostInfo hostInfo = inetUtils.findFirstNonLoopbackHostInfo();
        String ipAddress = hostInfo.getIpAddress();

        //增加mission的状态
        try {
            ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
            File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Process process = RuntimeUtil.exec(null, file, "cmd", "/c", missionService.getStatusCmd());
            String missionResult = RuntimeUtil.getResult(process);
            String missionPid = getProcessPid(missionResult);
            int processPort = getProcessPort(missionPid);
            int exitValue = process.exitValue();
            HashMap<String, String> missionMetaData = new HashMap<>();
            if (exitValue != 0) {
                missionMetaData.put("healthy", "false");
            } else {
                missionMetaData.put("healthy", "true");
            }

            MyDefaultServiceInstance mission = new MyDefaultServiceInstance("",
                    serviceManageConfig.getRunnerService().getServiceName(), ipAddress, processPort, false, missionMetaData);
            allInstances.add(mission);
        } catch (Exception e) {
            log.info("仿真运行找不到");
        }

        //增加review的状态
        try {
            ServiceManageConfig.Info reviewService = serviceManageConfig.getReviewService();
            File reviewPath = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Process process2 = RuntimeUtil.exec(null, reviewPath, "cmd", "/c", reviewService.getStatusCmd());
            String reviewResult = RuntimeUtil.getResult(process2);
            String reviewPid = getProcessPid(reviewResult);
            int reviewProcessPort = getProcessPort(reviewPid);
            int reviewExitValue = process2.exitValue();
            HashMap<String, String> reviewMetaData = new HashMap<>();
            if (reviewExitValue != 0) {
                reviewMetaData.put("healthy", "false");
            } else {
                reviewMetaData.put("healthy", "true");
            }
            MyDefaultServiceInstance review = new MyDefaultServiceInstance("",
                    serviceManageConfig.getReviewService().getServiceName(), ipAddress, reviewProcessPort, false, reviewMetaData);
            allInstances.add(review);
        } catch (Exception e) {
            log.info("仿真回放不存在");
        }

        try {
            ServiceManageConfig.Info reviewService = serviceManageConfig.getModelDevService();
            File reviewPath = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Process process = RuntimeUtil.exec(null, reviewPath, "cmd", "/c", reviewService.getStatusCmd());
            String result = RuntimeUtil.getResult(process);
            String pid = getProcessPid(result);
            int processPort = getProcessPort(pid);
            int exitValue = process.exitValue();
            HashMap<String, String> metaData = new HashMap<>();
            if (exitValue != 0) {
                metaData.put("healthy", "false");
            } else {
                metaData.put("healthy", "true");
            }
            MyDefaultServiceInstance review = new MyDefaultServiceInstance("",
                    serviceManageConfig.getModelDevService().getServiceName(), ipAddress, processPort, false, metaData);
            allInstances.add(review);
        } catch (Exception e) {
            log.info("模型集成校验不存在");
        }
    }

    /**
     * 查询进程端口号
     */
    private int getProcessPort(String pid) {
        List<String> lines = RuntimeUtil.execForLines("cmd", "/c", "\"netstat -ano" + " | findstr " + pid + "\"");
        for (String line : lines) {
            if (line.endsWith(pid) && StringUtils.containsIgnoreCase(line, "LISTENING")) {
                String[] split = line.split("\\s");
                for (String s : split) {
                    if (s.contains(":")) {
                        String[] tmp = s.split(":");
                        if (tmp.length == 2) {
                            return Integer.parseInt(tmp[1]);
                        }
                    }
                }
            }
        }
        throw new ServiceException("找不到指定进程端口");
    }

    private String getProcessPid(String result) {
        for (String s : result.split("\\s")) {
            if (StringUtils.isNumeric(s)) {
                return s;
            }
        }
        throw new ServiceException("找不到指定进程");
    }

    @Override
    public void restartDefaultWithPlugin(RestartDefaultWithPluginReq req) {
        switch (serviceManageConfig.getRunEnv()) {
            case WINDOWS:
                restartDefaultWithPluginOnWindows(req);
                break;
            case K8S:
                SetPluginAutoLoadReq para = new SetPluginAutoLoadReq();
                para.setEnablePluginIds(req.getEnablePluginIds());
                para.setDisablePluginIds(req.getDisablePluginIds());
                para.setOnlyUpdateDb(true);
                Result<String> result = scenarioFeignClient.setPluginAutoLoad(para);
                if (result.isFail()) {
                    throw new ServiceException(result.getMsg());
                }
                Result<List<PluginResourceListVo>> enabledPluginList = scenarioFeignClient.enabledPluginList();
                if (enabledPluginList.isFail()) {
                    throw new ServiceException(enabledPluginList.getMsg());
                }
                List<String> ids = enabledPluginList.getData()
                        .stream()
                        .map(e -> e.getId().toString())
                        .collect(Collectors.toList());
                restartServiceWithPluginOnK8s(ids, serviceManageConfig.getRunnerService().getServiceName());
                restartServiceWithPluginOnK8s(ids, serviceManageConfig.getScenarioService().getServiceName());
                break;
            default:
                throw new ServiceException("暂未实现");
        }
    }

    @SneakyThrows
    private void restartDefaultWithPluginOnWindows(RestartDefaultWithPluginReq req) {
        try {
            //停止运行所有依赖的服务
            ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
            File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Runtime.getRuntime().exec(missionService.getStopCmd(), null, file);

            ServiceManageConfig.Info reviewService = serviceManageConfig.getReviewService();
            File reviewFile = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
            Runtime.getRuntime().exec(reviewService.getStopCmd(), null, reviewFile);

            Result<String> stopRes = scenarioFeignClient.stopDefaultEditorProcess();
            if (stopRes.isFail()) {
                throw new ServiceException(stopRes.getMsg());
            }

            //下载插件，开启自适应
            SetPluginAutoLoadReq autoLoadReq = new SetPluginAutoLoadReq();
            autoLoadReq.setEnablePluginIds(req.getEnablePluginIds());
            autoLoadReq.setDisablePluginIds(req.getDisablePluginIds());
            Result<String> listResult = scenarioFeignClient.setPluginAutoLoad(autoLoadReq);
            if (listResult.isFail()) {
                throw new ServiceException(listResult.getMsg());
            }
        } finally {
            //重新启动所有的依赖服务
            try {
                ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
                File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
                Runtime.getRuntime().exec(missionService.getStartCmd(), null, file);

                ServiceManageConfig.Info reviewService = serviceManageConfig.getReviewService();
                File reviewFile = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
                Runtime.getRuntime().exec(reviewService.getStartCmd(), null, reviewFile);

                Result<String> stopRes = scenarioFeignClient.restartDefaultEditorProcess();
                if (stopRes.isFail()) {
                    throw new ServiceException(stopRes.getMsg());
                }
            } catch (Exception e) {
                log.error("重启依赖服务出错", e);
            }
        }
    }

    @Override
    public void stopServiceInstance(ServiceInstanceControlReq req) {
        switch (serviceManageConfig.getRunEnv()) {
            case WINDOWS:
                String s = RuntimeUtil.execForStr("cmd", "/c", "\"netstat -ano | findstr " + req.getPort() + "\"");
                String pid = getProcessPid(s);
                RuntimeUtil.exec("taskkill /T /F /PID " + pid);
                break;
            case K8S:
                K8sUtils.deletePodByHost(req.getHost());
                break;
            default:
                throw new ServiceException("暂不支持");
        }

    }

    @Override
    public void startServiceInstance(ServiceInstanceControlReq req) {
        switch (serviceManageConfig.getRunEnv()) {
            case WINDOWS:
                startServiceInstanceOnWindows(req);
                break;
            case K8S:
                //等待，由k8s自动重启
                K8sUtils.waitDeploymentFullReady(req.getServiceName());
                break;
            default:
                throw new ServiceException("暂未实现");
        }
    }

    @Override
    public void startNewServiceWithPlugin(StartNewServiceWithPluginReq req) {
        //带插件启动新服务
        switch (serviceManageConfig.getRunEnv()) {
            case WINDOWS:
                //TODO 暂时直接重启服务
                RestartDefaultWithPluginReq plugin = new RestartDefaultWithPluginReq();
                plugin.setEnablePluginIds(req.getPluginIds());
                restartDefaultWithPluginOnWindows(plugin);
                break;
            case K8S:
                startNewServiceWithPluginOnK8s(req);
        }
    }

    @Override
    public void restartServiceInstance(ServiceInstanceControlReq req) {
        switch (req.getControl()) {
            case STOP:
                stopServiceInstance(req);
                break;
            case START:
                startServiceInstance(req);
                break;
            case RESTART:
                try {
                    stopServiceInstance(req);
                } catch (Exception e) {
                    log.info("服务({})停止失败：{}", req.getServiceName(), e.getMessage());
                }
                startServiceInstance(req);
                break;
        }
    }

    @Override
    public void startAll() {
        ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
        File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
        try {
            Runtime.getRuntime().exec(missionService.getStartCmd(), null, file);
        } catch (IOException e) {
            log.error("启动仿真运行服务失败", e);
        }

        ServiceManageConfig.Info reviewService = serviceManageConfig.getReviewService();
        File reviewFile = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
        try {
            Runtime.getRuntime().exec(reviewService.getStartCmd(), null, reviewFile);
        } catch (IOException e) {
            log.error("启动仿真回放服务失败", e);
        }

        Result<String> stopRes = scenarioFeignClient.restartDefaultEditorProcess();
        if (stopRes.isFail()) {
            log.error("启动想定编辑服务失败:{}", stopRes.getMsg());
        }
    }

    @Override
    public void stopAll() {
        ServiceManageConfig.Info missionService = serviceManageConfig.getRunnerService();
        File file = Paths.get(missionService.getWorkDir()).toAbsolutePath().normalize().toFile();
        try {
            Runtime.getRuntime().exec(missionService.getStopCmd(), null, file);
        } catch (IOException e) {
            log.error("停止仿真运行服务失败", e);
        }

        ServiceManageConfig.Info reviewService = serviceManageConfig.getReviewService();
        File reviewFile = Paths.get(reviewService.getWorkDir()).toAbsolutePath().normalize().toFile();
        try {
            Runtime.getRuntime().exec(reviewService.getStopCmd(), null, reviewFile);
        } catch (IOException e) {
            log.error("停止仿真回放服务失败", e);
        }

        Result<String> stopRes = scenarioFeignClient.stopDefaultEditorProcess();
        if (stopRes.isFail()) {
            log.error("停止想定编辑服务失败:{}", stopRes.getMsg());
        }
    }

    private void restartServiceWithPluginOnK8s(List<String> pluginIds, String serviceName) {
        boolean exist = serviceManageConfig.getServiceNameMap().containsKey(serviceName);
        if (!exist) {
            throw new ServiceException("未知服务名");
        }
        String fileIds = "";
        if (pluginIds.size() > 0) {
            Result<List<PluginResourceListVo>> pluginInfoResult = scenarioFeignClient.listByIds(String.join(",", pluginIds));
            if (pluginInfoResult.isFail()) {
                throw new ServiceException(pluginInfoResult.getMsg());
            }
            fileIds = pluginInfoResult.getData().stream()
                    .map(e -> e.getFileId().toString())
                    .collect(Collectors.joining(","));
        }
        HashMap<String, String> env = new HashMap<>();
        env.put("PLUGIN_FILE_IDS", String.join(",", fileIds));
        K8sUtils.restartDeploymentPods(serviceName, env);
    }

    private void startNewServiceWithPluginOnK8s(StartNewServiceWithPluginReq req) {
        boolean exist = serviceManageConfig.getServiceNameMap().containsKey(req.getName());
        if (!exist) {
            throw new ServiceException("未知服务名");
        }

        HashMap<String, String> env = new HashMap<>();
        env.put("PLUGIN_FILE_IDS", String.join(",", req.getPluginIds().toString()));
        String oldName = req.getName();
        String newName = oldName + "-" + UUID.fastUUID().toString(true);
        K8sUtils.copyNewService(oldName, newName, oldName, newName, env);
    }


    private void startServiceInstanceOnWindows(ServiceInstanceControlReq req) {
        ServiceManageConfig.Info cmd;
        switch (req.getServiceName()) {
            case "reviewer-service":
                cmd = serviceManageConfig.getReviewService();
                break;
            case "runner-service":
                cmd = serviceManageConfig.getRunnerService();
                break;
            case "model-dev-service":
                cmd = serviceManageConfig.getModelDevService();
                break;
            case "scenario-service":
                cmd = serviceManageConfig.getScenarioService();
                break;
            case "evaluate-service":
                cmd = serviceManageConfig.getEvaluateService();
                break;
            default:
                throw new ServiceException("未知服务");
        }
        startProc(cmd);
    }

    @SneakyThrows
    private void startProc(ServiceManageConfig.Info cmd) {
        File file = Paths.get(cmd.getWorkDir()).toAbsolutePath().normalize().toFile();
        if (isWindows()) {
            Runtime.getRuntime().exec(cmd.getStartCmd(), null, file);
        } else {
            Runtime.getRuntime().exec(cmd.getStartCmd(), null, file);
        }
    }


    private static boolean isWindows() {
        String osName = System.getProperty("os.name").toLowerCase();
        return osName.contains("win");
    }

    private List<ServiceListVo> convertServiceListVo(List<ServiceInstance> serviceList) {
        return serviceList.stream()
                .map(e -> {
                    ServiceListVo vo = new ServiceListVo();
                    vo.setUri(e.getUri().toString());
                    vo.setServiceName(e.getServiceId());
                    vo.setHost(e.getHost());
                    vo.setPort(e.getPort());
                    Map<String, String> metadata = e.getMetadata();
                    String healthy = "true";
                    if (metadata.containsKey("nacos.healthy")) {
                        healthy = metadata.get("nacos.healthy");
                    } else if (metadata.containsKey("healthy")) {
                        healthy = metadata.get("healthy");
                    }
                    vo.setHealthy(Boolean.parseBoolean(healthy));
                    String showName = serviceManageConfig.getServiceNameMap().getOrDefault(e.getServiceId(), "未知");
                    vo.setServiceNameZh(showName);
                    return vo;
                })
                .collect(Collectors.toList());
    }


}
