package com.vire.code.scenario.calculate.config;//package com.vire.code.scenario.calculate.config;
//
//import cn.hutool.log.Log;
//import cn.hutool.log.LogFactory;
//import com.vire.code.exception.CalculateErrorType;
//import com.vire.code.exception.ServiceException;
//import com.vire.code.utils.ResourcePath;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import javax.annotation.PreDestroy;
//import java.io.File;
//import java.io.IOException;
//
///**
// * 启动程序的时候启动天线进程。关闭容器时。关闭天线进程
// *
// * @author vire
// * @date 2022/7/6-17:38
// */
////@Component
//public class ExecuteExeConfig {
//
//    Log logger = LogFactory.get(ExecuteExeConfig.class);
//
//    private final String SERVICE_JAR_NAME = "Vire-calculate-service-1.0-SNAPSHOT.jarBOOT-INF";
//
//    private final String TARGET = "target";
//
//    private final String ALGORITHM_SERVICE_EXE = "/AlgorithmService.exe";
//
//    /**
//     * 启动容器时。启动天线相关的 main.exe和AlgorithmService.exe
//     *
//     * @param
//     * @return void
//     * @author vire
//     * @date 2022/7/7 18:14
//     */
//    @PostConstruct
//    public void executeExe() {
//        // TODO 需要适配linux 启动命令
//        //1、获取当前类的绝对路径。如：currentPath===>C:/Users/zhangqi/Desktop/新建文件夹/Vire-calculate-service-1.0-SNAPSHOT.jarBOOT-INF/classes
//        String currentPath = ResourcePath.getCurrentPath(this.getClass());
//
//        //2、根据路径。然后拼接真正exe的位置路径。带执行命令后缀。
//        //2-1、构建main.exe和AlgorithmService.exe的路径
//        String mainExePath = "antenna/window/main.exe";
//        String algorithmExePath = "antenna/window/service/dll/AlgorithmService.exe";
//        //打包部署
//        if (currentPath.contains(SERVICE_JAR_NAME)) {
//            mainExePath = currentPath.split(SERVICE_JAR_NAME)[0] + mainExePath;
//            algorithmExePath = currentPath.split(SERVICE_JAR_NAME)[0] + algorithmExePath;
//        } else { //本地运行
//            mainExePath = currentPath.split(TARGET)[0] + mainExePath;
//            algorithmExePath = currentPath.split(TARGET)[0] + algorithmExePath;
//        }
//        //2-2、构建AlgorithmService.exe执行的工作目录
//        String filePath = algorithmExePath.split(ALGORITHM_SERVICE_EXE)[0];
//        logger.info("【main.exe的执行路径】 ==> {}", mainExePath);
//        logger.info("【AlgorithmService.exe的执行路径】 ==> {}", algorithmExePath);
//        logger.info("【AlgorithmService.exe的工作空间】 ==> {}", filePath);
//        //3、获取Runtime类。调用main.exe和AlgorithmService.exe
//        //获得Runtime对象
//        Runtime rt = Runtime.getRuntime();
//        try {
//            logger.info("启动【AlgorithmService.exe】");
//            rt.exec(algorithmExePath, null, new File(filePath));
//            //rt.exec(algorithmExePath);
//            logger.info("启动【main.exe】");
//            rt.exec(mainExePath);
//        } catch (Exception e) {
//            throw new ServiceException(CalculateErrorType.EXECUTE_EXE_FILE_COMMAND_FAIL_ERROR);
//        }
//
//    }
//
//    /**
//     * 关闭容器时关闭启动时打开的天线进程。main.exe和AlgorithmService.exe
//     *
//     * @param
//     * @return void
//     * @author vire
//     * @date 2022/7/7 18:13
//     */
//    @PreDestroy
//    public void closeExe() {
//        // TODO 需要适配linux 销毁命令
//        String closeMainExeCommand = "taskkill /f /im main.exe";
//        String closeAlgorithmExeCommand = "taskkill /f /im AlgorithmService.exe";
//        //获得Runtime对象
//        Runtime rt = Runtime.getRuntime();
//        try {
//            logger.info("关闭main.exe进程中......");
//            rt.exec(closeMainExeCommand);
//            logger.info("关闭main.exe进程成功");
//            logger.info("关闭AlgorithmService.exe进程中......");
//            rt.exec(closeAlgorithmExeCommand);
//            logger.info("关闭AlgorithmService.exe进程成功");
//        } catch (IOException e) {
//            throw new ServiceException(CalculateErrorType.EXCUTE_EXE_FILE_COMMAND_CLOSE_FAIL_ERROR);
//        }
//    }
//}
