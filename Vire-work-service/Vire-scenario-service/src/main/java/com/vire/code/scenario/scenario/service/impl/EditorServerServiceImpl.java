package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.form.StartWithPluginReq;
import com.vire.code.scenario.scenario.entity.model.EditorServerInstance;
import com.vire.code.scenario.scenario.entity.vo.EditorServerInstanceVo;
import com.vire.code.scenario.scenario.entity.vo.PluginResourceListVo;
import com.vire.code.scenario.scenario.mapper.EditorServerInstanceMapper;
import com.vire.code.scenario.scenario.rmi.RmiUtil;
import com.vire.code.scenario.scenario.service.IEditorServerService;
import com.vire.code.scenario.scenario.service.PluginResourceService;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 13:51
 */
@Slf4j
@Service
public class EditorServerServiceImpl implements IEditorServerService {
    @Value("${server.port:30003}")
    private Integer serverPort = 30003;
    @Value("${rmiRegistryPort:31099}")
    private Integer rmiRegistryPort = 31099;
    @Value("${ewx.bin-path:.}")
    private String binPath;
    @Autowired
    private PluginResourceService pluginResourceService;
    @Autowired
    private InetUtils inetUtils;
    @Autowired
    private InnerUserFeign innerUserFeign;
    @Autowired
    private ScenarioNativeUtil scenarioNativeUtil;
    @Autowired
    private EditorServerInstanceMapper editorServerInstanceMapper;


    @Override
    public EditorServerInstanceVo startWithPlugin(StartWithPluginReq req) {
        Path path = Paths.get(binPath, "wsf_plugins");
        //TODO disable暂时使用空的
        List<PluginResourceListVo> pluginResourceListVos = pluginResourceService.syncLocalPlugin(path, req.getPluginIds(), new ArrayList<>());

        //启动一个新进程
        String pluginNames = pluginResourceListVos.stream().map(PluginResourceListVo::getResourceName).collect(Collectors.joining(", "));
        log.info("启动新服务进程，加载插件：{}", pluginNames);
        String editorServerInstanceId = UUID.randomUUID().toString(true);
        RmiUtil.ServerInfo serverInfo = scenarioNativeUtil.startServer(null);

        //记录信息
        ScenarioNativeUtil.cacheInstanceServerInfo(editorServerInstanceId, serverInfo);
        EditorServerInstance instance = new EditorServerInstance();
        instance.setOwner(getOwner());
        instance.setInstanceId(editorServerInstanceId);
        instance.setAlive(CommonConstants.TRUE);
        instance.setStartTime(LocalDateTime.now());
        String jsonStr = JacksonUtil.toJsonStr(pluginResourceListVos);
        String pluginIdsJson = JacksonUtil.toJsonStr(jsonStr);
        instance.setLoadedPlugins(pluginIdsJson);
        instance.setServerUrl(serverInfo.getUrl());
        editorServerInstanceMapper.insert(instance);

        return convertToEditorServerInstanceVo(Collections.singletonList(instance)).get(0);
    }

    @Override
    public List<EditorServerInstanceVo> listEditors() {
        EditorServerInstance instance = new EditorServerInstance();
        instance.setAlive(CommonConstants.TRUE);
        List<EditorServerInstance> instances = editorServerInstanceMapper.selectList(Wrappers.lambdaQuery(instance));
        return convertToEditorServerInstanceVo(instances);
    }

    @Override
    public List<EditorServerInstanceVo> listSelfEditors() {
        EditorServerInstance instance = new EditorServerInstance();
        instance.setAlive(CommonConstants.TRUE);
        instance.setOwner(getOwner());
        List<EditorServerInstance> instances = editorServerInstanceMapper.selectList(Wrappers.lambdaQuery(instance));
        return convertToEditorServerInstanceVo(instances);
    }

    private String getOwner() {
        InetUtils.HostInfo hostInfo = inetUtils.findFirstNonLoopbackHostInfo();
        org.springframework.context.ApplicationContext context = ApplicationContext.getContext();
        if (context instanceof ServletWebServerApplicationContext) {
            serverPort = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
        }
        return hostInfo.getIpAddress() + ":" + serverPort;
    }

    @SneakyThrows
    @Override
    public List<ServiceInstance> listSelfEditorsWithInstance() {
        Registry registry = LocateRegistry.getRegistry(rmiRegistryPort);
        String[] rmiServerList = registry.list();

        InetUtils.HostInfo hostInfo = inetUtils.findFirstNonLoopbackHostInfo();
        return Arrays.stream(rmiServerList)
                .map(name -> {
                    HashMap<String, String> metaData = new HashMap<>();
                    metaData.put("healthy", "true");
                    return (ServiceInstance) new DefaultServiceInstance(name, Constants.SCENARIO_EDITOR_SERVICE_NAME, hostInfo.getIpAddress(), rmiRegistryPort, false, metaData) {
                        @Override
                        public URI getUri() {
                            String uri = String.format("rmi://%s:%s/%s", this.getHost(), this.getPort(), this.getInstanceId());
                            return URI.create(uri);
                        }

                        @Override
                        public String getScheme() {
                            return "rmi";
                        }
                    };
                })
                .collect(Collectors.toList());
    }

    @Override
    public void stopDefaultEditorProcess() {
        ScenarioNativeUtil.stopDefaultEditorProcess();
    }

    @Override
    public void restartDefaultEditorProcess() {
        ScenarioNativeUtil.restartDefaultEditorProcess();
    }

    private List<EditorServerInstanceVo> convertToEditorServerInstanceVo(List<EditorServerInstance> instances) {
        List<Long> userIds = instances.stream().map(EditorServerInstance::getUserId).collect(Collectors.toList());
        Result<Map<Long, String>> userNameMap = innerUserFeign.userNameMap(userIds);
        if (userNameMap.isFail()) {
            throw new ServiceException("获取用户信息失败");
        }
        return instances.stream()
                .map(e -> {
                    EditorServerInstanceVo vo = BeanUtil.copyProperties(e, EditorServerInstanceVo.class);
                    vo.setUserName(userNameMap.getData().get(e.getUserId()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

}
