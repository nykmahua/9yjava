package com.vire.code.scenario.module.utils;

import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Represent;
import org.yaml.snakeyaml.representer.Representer;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/19 11:54
 */
@Slf4j
public class YamUtil {

    public static Map<String, Object> readYaml(String yamlFilePath) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = new FileInputStream(yamlFilePath)) {
            return yaml.load(inputStream);
        } catch (Exception e) {
            log.error("读取yaml文件异常", e);
            throw new ServiceException("读取yaml文件异常");
        }
    }

    public static void writeYaml(Map<String, Object> data, String yamlFilePath) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        Yaml yaml = new Yaml(new NullSafeRepresenter(), options);
        try (FileWriter fileWriter = new FileWriter(yamlFilePath)) {
            yaml.dump(data, fileWriter);
        } catch (Exception e) {
            log.error("生成yaml文件异常", e);
            throw new ServiceException("生成yaml文件异常");
        }
    }

    private static class NullSafeRepresenter extends Representer {
        public NullSafeRepresenter() {
            super();
            this.nullRepresenter = o -> representScalar(Tag.NULL, "");
        }
    }

    public static void main(String[] args) {
        Map<String, Object> stringObjectMap = readYaml("111.yaml");
        System.out.println();

        HashMap<String, Object> stringObjectHashMap = new HashMap<>();
        HashMap<String, Object> map1 = new HashMap<>();
        map1.put("飞机1", null);
        map1.put("飞机2", null);
        stringObjectHashMap.put("空中平台", map1);
        HashMap<String, Object> map2 = new HashMap<>();
        map2.put("飞机144", null);
        map2.put("飞机223", null);
        stringObjectHashMap.put("水面平台", map2);
        YamUtil.writeYaml(stringObjectHashMap, "111.yaml");
    }
}
