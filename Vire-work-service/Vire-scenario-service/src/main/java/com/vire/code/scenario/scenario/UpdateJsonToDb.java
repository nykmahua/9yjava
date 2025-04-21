package com.vire.code.scenario.scenario;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.form.ModuleParam;
import com.vire.code.scenario.scenario.service.provider.ModuleParamProvider;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * 本地使用，用于将native.json转数据库表
 *
 * @author limeijin@vire.cn
 * @since 2024/11/7 11:40
 */
//@Component
public class UpdateJsonToDb {

    @Autowired
    private ModuleParamProvider moduleParamProvider;

    @PostConstruct
    public void init() {
        String s = FileUtil.readString("C:\\Users\\vire\\Desktop\\native\\native.json", StandardCharsets.UTF_8);
        JsonNode node = JacksonUtil.readValue(s, JsonNode.class);
        JsonNode nativeTypes = node.get("nativeTypes");
        ArrayList<ModuleParam> list = new ArrayList<>();
        for (JsonNode type : nativeTypes) {
            ModuleParam param = new ModuleParam();
            JsonNode paraModule = type.get("paraModule");
            String classification = paraModule.get("classification").asText();
            String module = paraModule.get("module").asText();
            String moduleType = paraModule.get("moduleType").asText();
            String packageModule = paraModule.get("packageModule").asText();
            String paraModuleType = paraModule.get("type").asText();
            param.setClassification(classification);
            param.setModule(module);
            param.setModuleType(moduleType);
            param.setPackageModule(packageModule);
            param.setParaModuleType(paraModuleType);

            JsonNode parameters = type.get("moduleParameters");
            for (JsonNode parameter : parameters) {
                ModuleParam moduleParam = BeanUtil.copyProperties(param, ModuleParam.class);
                String description = parameter.get("description").asText();
                String label = parameter.get("label").asText();
                String name = parameter.get("name").asText();
                String defaultUnit = parameter.get("unit").asText();
                String nativeValueType = parameter.get("valueType").asText();
                switch (nativeValueType) {
                    case "self_Bool":
                        moduleParam.setValueType("bool");
                        break;
                    case "common":
                        moduleParam.setValueType("double");
                        break;
                    case "Group":
                        moduleParam.setValueType("");
                        break;
                    default:
                        moduleParam.setValueType(nativeValueType);
                }


                moduleParam.setDescription(description);
                moduleParam.setLabel(label);
                moduleParam.setName(name);
                moduleParam.setDefaultUnit(defaultUnit);
                moduleParam.setNativeValueType(nativeValueType);
                list.add(moduleParam);
            }
        }
        moduleParamProvider.saveBatch(list);

    }

}
