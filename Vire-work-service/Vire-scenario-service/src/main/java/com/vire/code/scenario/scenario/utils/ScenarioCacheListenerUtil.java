package com.vire.code.scenario.scenario.utils;

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Paths;

/**
 * 平台组件操作工具类
 * 添加组件
 * 删除组件
 * 组件属性编辑
 *
 * @author limeijin@vire.cn
 * @since 2024/9/5 14:14
 */
@Component
@Slf4j
public class ScenarioCacheListenerUtil {

    private static ScenarioEditListener instance;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

//    @PostConstruct
    public void init() {
        // ParamEdit.dll
        String dllPath = "javaDll.dll";
        if (StringUtils.isNotBlank(ewxBinPath) && Platform.isWindows()) {
            // 加载前缀
            dllPath = Paths.get(ewxBinPath, dllPath).toAbsolutePath().toString();
        }
        loadDll(dllPath);
    }

    public void loadDll(String libName) {
        try {
            Native.setProtected(true);
            instance = Native.load(libName, ScenarioEditListener.class);
        } catch (Throwable e) {
            log.error("加载动态库[javaDll]失败：{}\n", libName, e);
        }
    }

    public static void registerListener(ScenarioEditListener.ScenarioEditListenerCallback callback) {
        instance.example22_triggerCallback(callback, 1);
    }

    public interface ScenarioEditListener extends Library {

        public interface ScenarioEditListenerCallback extends Callback {
            void invoke(int message);
        }

        void example22_triggerCallback(ScenarioEditListenerCallback fpn, int input);
    }

    public static void main(String[] args) throws IOException {
        new ScenarioCacheListenerUtil().init();
        ScenarioEditListener.ScenarioEditListenerCallback scenarioEditListenerCallback = new ScenarioEditListener.ScenarioEditListenerCallback() {
            @Override
            public void invoke(int message) {
                System.out.println("收到消息:" + message);
            }
        };
        ScenarioCacheListenerUtil.registerListener(scenarioEditListenerCallback);

        while (true) {

        }
    }
}
