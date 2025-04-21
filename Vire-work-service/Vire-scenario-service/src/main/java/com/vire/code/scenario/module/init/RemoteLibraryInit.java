package com.vire.code.scenario.module.init;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryStatusEnum;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 11:35
 */
@Component
@Slf4j
@Order(value = 3)
public class RemoteLibraryInit implements ApplicationRunner {

    @Autowired
    private IModelLibraryService modelLibraryService;
    @Autowired
    private RemoteModelInitProperties properties;

    public static final Map<String, String> nameEnMap = new HashMap<String, String>() {{
        put("示例模型库", "ExampleLibrary");
    }};

    @Override
    public void run(ApplicationArguments args) {
        List<RemoteModelInitProperties.RemoteModelLibraryConfig> config = properties.getConfig();
        if (CollectionUtil.isEmpty(config)) {
            return;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        RemoteLibraryInit libraryInit = ApplicationContext.getBean(RemoteLibraryInit.class);
        for (RemoteModelInitProperties.RemoteModelLibraryConfig remoteModelLibraryConfig : config) {
            executorService.submit(() -> {
                try {
                    LoginUtil.cacheUser(1L);
                    libraryInit.addLibrary(remoteModelLibraryConfig);
                } catch (Exception e) {
                    log.error("执行远程模型库初始化失败", e);
                } finally {
                    LoginUtil.remove();
                }
            });
        }
        executorService.shutdown();
    }

    @SneakyThrows
    public void addLibrary(RemoteModelInitProperties.RemoteModelLibraryConfig config) {
        String name = config.getName();
        ModelLibrary library = modelLibraryService.lambdaQuery()
                .eq(ModelLibrary::getName, name)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .one();
        if (library != null) {
            // 模型库存在，删除并重新上传
            // 不用再次执行
            return;
        }
        //上传模型库
        ParaSaveModelLibrary para = new ParaSaveModelLibrary();
        para.setName(name);
        para.setDescription(name);
        para.setNameEn(config.getNameEn());
        para.setCommon(CommonConstants.TRUE);
        ModelLibrary saveLibrary = modelLibraryService.save(para);
        Long libraryId = saveLibrary.getId();
        log.debug("执行远程模型库创建完成, 开始同步远程模型库, name:{}", config.getName());

        ModelLibrary libraryUpdate = new ModelLibrary();
        libraryUpdate.setId(libraryId);
        libraryUpdate.setIsRemote(CommonConstants.TRUE);
        libraryUpdate.setRemoteUri(config.getRemoteUri());
        libraryUpdate.setAccessToken(config.getAccessToken());
        libraryUpdate.setBranch(config.getBranch());
        libraryUpdate.setSubDir(config.getSubDir());
        libraryUpdate.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        libraryUpdate.setSyncTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        modelLibraryService.updateById(libraryUpdate);

        try {
            modelLibraryService.syncRemoteLibrary(libraryId);
        } finally {
            modelLibraryService.endSyncing(libraryId);
        }
    }
}
