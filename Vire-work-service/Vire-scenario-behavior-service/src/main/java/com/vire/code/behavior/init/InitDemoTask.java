///*
// * *************************************************************************
// * *************************************************************************
// * *******************   Copyright (c) 2003 - 2026         *****************
// * *******************      by VIRE Technologies.          *****************
// * *******************       All Rights Reserved           *****************
// * *************************************************************************
// * *************************************************************************
// *
// *  If any question, please write to VIRE Technologies for
// *  more information:
// * 			Techart Plaza, A16, No.30 XueYuan Road,
// * 			Haidian District Beijing 100083,
// * 			P.R. China
// *
// *  For more, please visit company website: www.vire.cn
// * *************************************************************************
// */
//
//package com.vire.code.behavior.init;
//
//import cn.hutool.http.HttpUtil;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.vire.code.base.automigration.SchemaHistoryManager;
//import com.vire.code.base.automigration.entity.SchemaHistory;
//import com.vire.code.base.components.ApplicationContext;
//import com.vire.code.base.constants.CommonConstants;
//import com.vire.code.base.utils.JacksonUtil;
//import com.vire.code.base.utils.LoginUtil;
//import com.vire.code.base.utils.XZipUtil;
//import com.vire.code.behavior.controller.AtomicBehaviorNodeController;
//import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
//import com.vire.code.behavior.entity.model.BehaviorCategory;
//import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
//import com.vire.code.behavior.service.BehaviorCategoryService;
//import com.vire.code.exception.ServiceException;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.io.IOUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.cloud.client.ServiceInstance;
//import org.springframework.cloud.client.discovery.DiscoveryClient;
//import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.mock.web.MockMultipartFile;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.util.Collections;
//
//@Component
//@Slf4j
//public class InitDemoTask implements ApplicationRunner {
//
//    @Autowired
//    private SchemaHistoryManager historyManager;
//
//    @Autowired
//    private BehaviorCategoryService behaviorCategoryService;
//
//    @Autowired
//    private AtomicBehaviorNodeController atomicBehaviorNodeController;
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void run(ApplicationArguments args) {
//        log.info("导入行为编辑案例数据...");
//
//        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
//        SchemaHistory history = new SchemaHistory();
//        history.setVersion("");
//
//        history.setDescription("导入行为编辑案例数据");
//        history.setInstalledBy("system");
//        history.setScript("行为编辑案例数据");
//
//        waitMinioServiceUp();
//
//        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
//            Exception exception = null;
//            try {
//                importData();
//            } catch (Exception e) {
//                log.error("行为编辑案例数据导入失败", e);
//                exception = e;
//            }
//            if (exception != null) {
//                throw new RuntimeException(exception);
//            }
//            log.info("行为编辑案例数据导入成功!");
//        });
//
//    }
//
//    private void waitMinioServiceUp() {
//        LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
//        DiscoveryClient discoveryClient = ApplicationContext.getBean(DiscoveryClient.class);
//        ServiceInstance instance = null;
//        int max = 600;
//        int count = 0;
//        while (instance == null && count < max) {
//            count++;
//            discoveryClient.getInstances("minio-service");
//            instance = client.choose("minio-service");
//            if (instance == null) {
//                log.info("minio服务未启动，等待1s");
//                try {
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            } else {
//                try {
//                    String s = HttpUtil.get(instance.getUri().toString() + "/actuator/health", 1000);
//                    JsonNode node = JacksonUtil.readValue(s, JsonNode.class);
//                    boolean up = node.get("status").asText().equals("UP");
//                    if (up) {
//                        break;
//                    }
//                } catch (Exception ignored) {
//                }
//            }
//        }
//        if (instance == null) {
//            throw new ServiceException("启动失败：minio服务尚未启动，初始化导入想定案例失败");
//        }
//    }
//
//    private void importData() throws Exception {
//        ClassPathResource resource = new ClassPathResource("init/demo.zip");
//
//        Long behaviorTreeGroupId = createBehaviorTreeGroup();
//        Long behaviorGroupId = createBehaviorGroup();
//
//        XZipUtil.read(resource, (stream, entry) -> {
//            if (entry.isDirectory()) {
//                return;
//            }
//            String name = entry.getName();
//            try {
//                byte[] data = IOUtils.toByteArray(stream);
//                if (name.startsWith("behavior_trees") && name.endsWith(".zip")) {
//                    importBehaviorTrees(behaviorTreeGroupId, name, data);
//                } else if (name.startsWith("behaviors") && name.endsWith(".txt")) {
//                    importBehaviors(behaviorGroupId, name, data);
//                }
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        });
//    }
//
//    private void importBehaviorTrees(Long groupId, String name, byte[] data) {
//        MultipartFile multipartFile = new MockMultipartFile("files", name, "application/zip", data);
//        behaviorCategoryService.uploadBatchBehaviorTree(groupId, null, new MultipartFile[]{multipartFile});
//    }
//
//    private Long createBehaviorTreeGroup() {
//        BehaviorCategoryAddForm form = new BehaviorCategoryAddForm();
//        form.setName("行为树案例");
//        form.setNodeType("CATEGORY");
//        form.setType(BehaviorCategoryDataTypeEnum.BEHAVIOR.name());
//        BehaviorCategory addedCategory = behaviorCategoryService.addCategory(form);
//        return addedCategory.getId();
//    }
//
//    private void importBehaviors(Long groupId, String name, byte[] data) {
//        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
//        addForm.setNodeType("DATA");
//        MultipartFile multipartFile = new MockMultipartFile("files", name, "text/plain", data);
//        addForm.setFiles(Collections.singletonList(multipartFile));
//        addForm.setParentId(groupId);
//        atomicBehaviorNodeController.addCategory(addForm);
//    }
//
//    private Long createBehaviorGroup() {
//        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
//        addForm.setName("行为节点案例");
//        addForm.setNodeType("CATEGORY");
//        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());
//        BehaviorCategory addedCategory = behaviorCategoryService.addCategory(addForm);
//        return addedCategory.getId();
//    }
//
//
//}
