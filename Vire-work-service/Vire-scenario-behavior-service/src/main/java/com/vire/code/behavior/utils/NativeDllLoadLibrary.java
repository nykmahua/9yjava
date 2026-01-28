package com.vire.code.behavior.utils;


import com.sun.jna.Library;

public interface NativeDllLoadLibrary extends Library {

    /**
     * 根据文件txt本地路径解析为json字符串
     *
     * @param path
     * @return
     */
    String parserActionOrConditionNode(String path);

    String parserStateMachineStateNode(String path);

    String parserStateMachineConditionNode(String path);

    String parserActivityNode(String path);

    /**
     * 根据文件txt本地路径解析为json字符串(批量)
     *
     * @param path
     * @return
     */
    String parserBehaviorMulti(String path);

    /**
     * 行为树文件
     *
     * @param path
     * @return
     */
    String getProcessorVar(String path);

    /**
     * 根据模型树json生成txt文件
     *
     * @param sourcePath
     * @param destPath
     * @return
     */
    String generateProcessor(String sourcePath, String destPath);

    /**
     * 根据模型树json生成txt文件
     *
     * @param aSrcPath
     * @param aDstPath
     * @return
     */
    String StateMachineProcessor(String aSrcPath, String aDstPath);

}
