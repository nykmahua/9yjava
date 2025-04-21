package com.vire.code.scenario.module.utils;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.dto.PlatformInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/6 12:02
 */
@Slf4j
public class ModelLibraryAnalyseUtil {
    public static void main(String[] args) throws IOException {
        getModels("D:\\workspace_lhr\\tmp\\test.json", componentInfo -> {
            System.out.println();
        }, behaviorNode -> {
            System.out.println();
        });
        System.out.println();
    }

    public static void getModels(String jsonFilePath, Consumer<ComponentInfo> moduleConsumer, Consumer<JsonNode> behaviorNodeConsumer) throws IOException {
        Set<String> modelKeys = new HashSet<>();

        JsonFactory jsonFactory = new JsonFactory();
        try (JsonParser jsonParser = jsonFactory.createParser(new File(jsonFilePath))) {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            jsonParser.setCodec(objectMapper);
            int level = 0;
            boolean platformTypesFind = false;
            boolean componentTypesFind = false;
            boolean behaviorNodesFind = false;

            while (!jsonParser.isClosed()) {
                JsonToken jsonToken = jsonParser.nextToken();
                if (jsonToken == null) {
                    break;
                }
                switch (jsonToken) {
                    case FIELD_NAME:
                        // 判断是否为空
                        String currentName = jsonParser.getCurrentName();
                        if ("platformTypes".equals(currentName) && level == 1) {
                            platformTypesFind = true;
                        } else if ("componentTypes".equals(currentName) && level == 1) {
                            componentTypesFind = true;
                        } else if ("behaviorNodes".equals(currentName) && level == 1) {
                            behaviorNodesFind = true;
                        }
                        break;
                    case START_ARRAY:
                        level++;
                        if (platformTypesFind && level == 2) {
                            Iterator<PlatformInfo> platformInfoIterator = jsonParser.readValuesAs(PlatformInfo.class);
                            jsonParser.clearCurrentToken();
                            while (platformInfoIterator.hasNext()) {
                                PlatformInfo platformInfo = platformInfoIterator.next();
                                dealModels(platformInfo, modelKeys, moduleConsumer);
                            }
                            platformTypesFind = false;
                        } else if (componentTypesFind && level == 2) {
                            Iterator<ComponentInfo> componentInfoIterator = jsonParser.readValuesAs(ComponentInfo.class);
                            jsonParser.clearCurrentToken();
                            while (componentInfoIterator.hasNext()) {
                                ComponentInfo componentInfo = componentInfoIterator.next();
                                dealModels(componentInfo, modelKeys, moduleConsumer);
                            }
                            componentTypesFind = false;
                        } else if (behaviorNodesFind && level == 2) {
                            Iterator<JsonNode> behaviorNodeIterator = jsonParser.readValuesAs(JsonNode.class);
                            jsonParser.clearCurrentToken();
                            while (behaviorNodeIterator.hasNext()) {
                                JsonNode behaviorNode = behaviorNodeIterator.next();
                                behaviorNodeConsumer.accept(behaviorNode);
                            }
                            behaviorNodesFind = false;
                        }
                        level--;
                        break;
                    case START_OBJECT:
                        level++;
                        break;
                    case END_ARRAY:
                    case END_OBJECT:
                        level--;
                        break;
                    default:
                        break;
                }
                if (level == 0) {
                    break;
                }
            }
        }
    }

    private static void dealModels(ComponentInfo componentInfo, Set<String> modelKeys, Consumer<ComponentInfo> componentInfoConsumer) {
        if (filter(componentInfo)) {
            log.warn("忽略无Type组件模型, module:{}", componentInfo.getParaModule().getModule());
            return;
        }
        String key = getKey(componentInfo);
        if (modelKeys.contains(key)) {
            log.warn("忽略重复模型, module:{}, type:{}", componentInfo.getParaModule().getModule(), componentInfo.getParaModule().getType());
            return;
        }
        modelKeys.add(key);
        componentInfoConsumer.accept(componentInfo);
    }

    /**
     * module或type为空则过滤掉
     *
     * @param componentInfo
     * @return
     */
    private static boolean filter(ComponentInfo componentInfo) {
        return Objects.isNull(componentInfo.getParaModule()) || StringUtils.isBlank(componentInfo.getParaModule().getModule()) || StringUtils.isBlank(componentInfo.getParaModule().getType());
    }

    private static String getKey(ComponentInfo componentInfo) {
        return componentInfo.getParaModule().getModule() + componentInfo.getParaModule().getType();
    }
}
