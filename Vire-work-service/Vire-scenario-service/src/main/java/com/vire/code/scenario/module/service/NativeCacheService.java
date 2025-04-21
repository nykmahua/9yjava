package com.vire.code.scenario.module.service;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 组件基本信息缓存服务
 * 该runner应该在ModelLibraryInit执行之前
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/27 11:30
 */
@Component
@Slf4j
@Order(value = -1)
public class NativeCacheService implements ApplicationRunner {

    private Map<String, ComponentInfo> baseComponentInfoMap = new HashMap<>();

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            loadBaseInfo();
        } catch (Exception e) {
            log.error("加载基类信息失败", e);
        }
    }

    private void loadBaseInfo() throws IOException {

        // 通过接口进行获取
        String outputDir = LocalCacheUtil.genModelCommonCacheRandomPath("GetNativeJson");
        FileUtil.mkdir(outputDir);
        String outputFile = Paths.get(outputDir, "native.json").toAbsolutePath().toString();
        try {
            ModelImportUtil.getNativeJson(outputFile);
            String read = FileUtil.readUtf8String(outputFile);

            JSONArray nativeTypes = JSON.parseObject(read).getJSONArray("nativeTypes");
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            List<ComponentInfo> baseClassInfoList = objectMapper.readValue(nativeTypes.toJSONString(), new TypeReference<List<ComponentInfo>>() {
            });
            // 增加额外的组件模型
//            ClassPathResource resource = new ClassPathResource("module/additional/native.json");
//            try(InputStream inputStream = resource.getInputStream()) {
//                String nativeJsonStr = IoUtil.read(inputStream, false).toString(StandardCharsets.UTF_8);
//                JSONArray nativeTypesTmp = JSON.parseObject(nativeJsonStr).getJSONArray("nativeTypes");
//                List<ComponentInfo> tmpList = objectMapper.readValue(nativeTypesTmp.toJSONString(), new TypeReference<List<ComponentInfo>>() {
//                });
//                baseClassInfoList.addAll(tmpList);
//            }
            baseComponentInfoMap = baseClassInfoList.stream().collect(Collectors.toMap(info -> info.getParaModule().getModule(), info -> info, (i1, i2) -> i2));
            log.info("原生类信息加载完毕");
        } finally {
            try {
                FileUtil.del(outputDir);
            } catch (Exception ignore) {
            }
        }
    }

    public ComponentInfo getBaseComponentInfo(String componentName) {
        ComponentInfo info = baseComponentInfoMap.get(componentName);
        if (Objects.isNull(info)) {
            log.debug("不能找到基类的类型, componentName:{}", componentName);
            return null;
        }
        // 填充type
        if (StringUtils.isBlank(info.getParaModule().getType())) {
            log.debug("不能识别基类的类型, type值为空, componentName:{}, ", componentName);
            return null;
        }
        // 进行克隆防止数据被篡改
        return JsonObjectUtil.readValue(JsonObjectUtil.toJsonString(info), ComponentInfo.class);
    }
}
