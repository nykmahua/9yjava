package com.vire.code.behavior.utils;


import com.sun.jna.Native;
import com.sun.jna.Platform;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.file.Paths;


@Slf4j
@Component
public class NativeDllLoadUtil {

    @Value("${model.import-tools-path}")
    private String modelToolPath;

    /**
     * 调取C++的接口
     */
    public NativeDllLoadLibrary NATIVE_DLL;

    @PostConstruct
    public void init() {
        try {
            Native.setProtected(true);
            if (Platform.isWindows()) {
                NATIVE_DLL = Native.load(Paths.get(modelToolPath, "Parser").toAbsolutePath().toString(), NativeDllLoadLibrary.class);
            } else {
                NATIVE_DLL = Native.load("Parser", NativeDllLoadLibrary.class);
            }
        } catch (Throwable e) {
            log.error("路径为{}，初始化Parser.dll文件失败{}", modelToolPath, e);
        }
    }

    /**
     * 根据文件txt本地路径解析为json字符串
     *
     * @param localPath
     * @return
     */
    public String parserActionOrConditionNode(String localPath) {
        try {
            return NATIVE_DLL.parserActionOrConditionNode(localPath);
        } catch (Throwable e) {
            log.error("路径为{}，解析文件失败", localPath, e);
            throw e;
        }
    }

    /**
     * 根据
     *
     * @param localPath
     * @return
     */
    public String parserStateMachineNode(String localPath) {
        try {
            return NATIVE_DLL.parserStateMachineStateNode(localPath);
        } catch (Throwable e) {
            log.error("路径为{}，解析文件失败", localPath, e);
            throw e;
        }
    }

    public String parserStateMachineConditionNode(String localPath) {
        try {
            return NATIVE_DLL.parserStateMachineConditionNode(localPath);
        } catch (Throwable e) {
            log.error("路径为{}，解析文件失败", localPath, e);
            throw e;
        }
    }

    public String parserActivityNode(String localPath) {
        try {
            return NATIVE_DLL.parserActivityNode(localPath);
        } catch (Throwable e) {
            log.error("路径为{}，解析文件失败", localPath, e);
            throw e;
        }
    }

    /**
     * 根据文件txt本地路径解析为json字符串(批量)
     *
     * @param localPath
     * @return
     */
    public String parserBehaviorMulti(String localPath) {
        try {
            return NATIVE_DLL.parserBehaviorMulti(localPath);
        } catch (Throwable e) {
            log.error("路径为{}，解析文件失败", localPath, e);
            throw e;
        }
    }

    /**
     * 根据模型树json生成txt文件
     *
     * @param sourcePath
     * @param destPath
     * @return
     */
    public String generateProcessor(String sourcePath, String destPath) {
        return NATIVE_DLL.generateProcessor(sourcePath, destPath);
    }

    /**
     * 状态机json生成txt文件
     *
     * @param sourcePath
     * @param destPath
     * @return
     */
    public String stateMachineProcessor(String sourcePath, String destPath) {
        return NATIVE_DLL.StateMachineProcessor(sourcePath, destPath);
    }


    /**
     * 获取行为树文件中的变量及公共块
     *
     * @param behaviorTreeFilePath
     * @return
     */
    public String getProcessorVar(String behaviorTreeFilePath) {
        return NATIVE_DLL.getProcessorVar(behaviorTreeFilePath);
    }

    /**
     * 获取行为树的属性
     *
     * @param localPath
     * @param processName
     * @param attributeName
     * @return
     */
    public String getBehaviorTreeAttributeValue(String localPath, String processName, String attributeName) {
        return processName;
    }

    public static void main(String[] args) {
        NativeDllLoadUtil nativeDllLoadUtil = new NativeDllLoadUtil();
        nativeDllLoadUtil.modelToolPath = "D:\\workspace_lhr\\soft\\dasim_cloud_2025R1-lc-run\\services\\server\\engine\\EWX\\bin";
        nativeDllLoadUtil.init();

//        String filePath = "D:\\workspace_lhr\\tmp\\air_recon_mobile_target_processor.txt";
//        String processorVar = nativeDllLoadUtil.getProcessorVar(filePath);
//        System.out.println(processorVar);

        String filePath = "D:\\workspace_lhr\\tmp\\cue_to_target.txt";
        String processorVar = nativeDllLoadUtil.parserActionOrConditionNode(filePath);
        System.out.println();
    }
}
