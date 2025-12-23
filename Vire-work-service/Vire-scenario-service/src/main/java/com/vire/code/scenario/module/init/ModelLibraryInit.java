package com.vire.code.scenario.module.init;

import cn.hutool.core.io.FileUtil;
import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 11:35
 */
@Component
@Slf4j
@Order(value = 2)
public class ModelLibraryInit implements ApplicationRunner {

    @Autowired
    private IModelLibraryService modelLibraryService;
    @Autowired
    private SchemaHistoryManager historyManager;


    public static final Map<String, String> nameEnMap = new HashMap<String, String>() {{
        put("示例模型库", "ExampleLibrary");
    }};

    @Override
    public void run(ApplicationArguments args) {
        log.info("执行导入模型库...");
        //使用默认的vire账户
        LoginUtil.cacheUser(1L);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");
        history.setDescription("示例模型库.zip");
        history.setInstalledBy("system");
        history.setScript("示例模型库25.02.25");
        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
            DiscoveryClient discoveryClient = ApplicationContext.getBean(DiscoveryClient.class);
            ServiceInstance instance = null;
            int max = 60;
            int count = 0;
            while (instance == null && count < max) {
                discoveryClient.getInstances("minio-service");
                instance = client.choose("minio-service");
                log.info("minio服务未启动，等待1s");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                count++;
            }
            if (instance == null) {
                throw new ServiceException("启动失败：minio服务尚未启动，初始化默认模型库失败");
            }
            ClassPathResource resource = new ClassPathResource("module/library/示例模型库.zip");
            ModelLibraryInit libraryInit = ApplicationContext.getBean(ModelLibraryInit.class);
            libraryInit.addLibrary(resource);
        });
    }

    @SneakyThrows
    @Transactional
    public void addLibrary(Resource resource) {
        String fileName = resource.getFilename();
        String name = FileUtil.getPrefix(fileName);
        ModelLibrary library = modelLibraryService.lambdaQuery()
                .eq(ModelLibrary::getName, name)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .one();
        if (library != null) {
            //模型库存在，删除并重新上传
            modelLibraryService.del(library.getId(), 1L);
        }
        //上传模型库
        ParaSaveModelLibrary para = new ParaSaveModelLibrary();
        para.setName(name);
        para.setDescription(name);
        para.setNameEn(nameEnMap.get(name));
        para.setCommon(CommonConstants.TRUE);
        ModelLibrary saveLibrary = modelLibraryService.save(para);
        InputStream inputStream = resource.getInputStream();
        InputStreamMultipartFile file = new InputStreamMultipartFile("file", inputStream, fileName, resource.contentLength());
        modelLibraryService.importByFile(saveLibrary.getId(), file, null);
    }

}
