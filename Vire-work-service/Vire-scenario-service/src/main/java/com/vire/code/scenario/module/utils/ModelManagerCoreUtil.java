package com.vire.code.scenario.module.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.vire.code.base.exception.ServiceWarnException;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/10 17:08
 */
@Component
@Slf4j
public class ModelManagerCoreUtil {

    private static ModelManagerCore instance;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    @PostConstruct
    public void init() {
        String dllPath = "model_manager_core";
        if (StringUtils.isNotBlank(ewxBinPath) && Platform.isWindows()) {
            // 加载前缀
            dllPath = Paths.get(ewxBinPath, dllPath).toAbsolutePath().toString();
        }
        loadDll(dllPath);
    }

    public void loadDll(String libName) {
        try {
            Native.setProtected(true);
            ModelManagerCore origin = Native.load(libName, ModelManagerCore.class);
            ModelJniInvokeManager.ModelInvocationHandler tmp = ModelJniInvokeManager.ModelInvocationHandler.getInstance(origin);
            instance = (ModelManagerCore) Proxy.newProxyInstance(origin.getClass().getClassLoader(), origin.getClass().getInterfaces(), tmp);
        } catch (Throwable e) {
            log.error("加载动态库[平台组件编辑]失败：{}\n", libName, e);
        }
    }

    public static void reloadIntegrationPlugin(String modelLibraryIntegrationDir) {
        try {
            log.debug("更新集成模型插件, modelLibraryIntegrationDir:{}", modelLibraryIntegrationDir);
            instance.UpdateIntegrateModel(modelLibraryIntegrationDir, true);
        } catch (Exception e) {
            log.error("更新集成模型插件失败：{}", modelLibraryIntegrationDir, e);
            throw new ServiceException("更新集成模型插件失败");
        }
    }

    /**
     * 释放Pointer指针
     *
     * @param pointer
     * @return
     */
    public static JSONObject release(String operation, Pointer pointer) {
        ResultJson resultJson = null;
        try {
            String data = pointer.getString(0);
            resultJson = JSON.parseObject(data, ResultJson.class);
            if (!resultJson.isSuccess()) {
                ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (Objects.nonNull(requestAttributes) && Objects.nonNull(requestAttributes.getResponse())) {
                    requestAttributes.getResponse().setHeader("DEBUG_INFO", data);
                }
                throw new ServiceException("动态库调用异常, code:" + resultJson.getErrCode() + ", msg:" + resultJson.getMsg());
            } else {
                if (StringUtils.isNotBlank(resultJson.getMsg())) {
                    throw new ServiceWarnException(resultJson.getMsg());
                }
            }
            return resultJson.getData();
        } catch (ServiceWarnException serviceWarnException) {
            throw serviceWarnException;
        } catch (Exception e) {
            log.error("{}, {}", operation, e.getMessage());
            String message = operation + "发生错误";
            if (Objects.nonNull(resultJson)) {
//                message = message + ", 错误码:" + resultJson.getErrCode() + ", 错误消息:" + resultJson.getMsg();
                message = message + ", " + resultJson.getMsg();
            }
            throw new ServiceException(message);
        } finally {
            instance.FreeStr(pointer);
        }
    }

    public static void freeStr(Pointer pointer) {
        instance.FreeStr(pointer);
    }

    public interface ModelManagerCore extends Library {
        /**
         * 释放指定指针的资源
         *
         * @param tgtStr 待释放的资源指针
         * @brief 由于需要保证JAVA访问指针时资源可用，需要延长string的生命周期。此函数为JAVA提供显式释放资源方法，避免泄漏
         * @warning 资源释放后，对地址的访问是\em 未定义行为。
         */
        void FreeStr(Pointer tgtStr);

        /**
         * 加载集成模型插件以更新环境，当新旧目录相同时默认不执行更新。
         *
         * @param aIntegrateModelPath 新的集成模型的目录
         *                            该目录应遵循以下的目录组织。
         *                            \li modelA
         *                            \li dll: 内含modelA插件dll
         *                            \li grammar: 内含modelA的语法文件
         *                            \li modelA.json: 参数json信息。
         *                            \li modelB
         *                            \li modelC
         * @param forceUpdate         是否强制更新。为true时，即使新老目录的地址相等依然重新加载插件。
         * @brief 部分操作(解析 、 校验等)在涉及到集成模型时，依赖于dll/语法文件/paramJson。
         * 如果每次交互都将这些作为参数传入，则势必导致接口改动大、使用繁琐。
         * 因此，CPP提供了相关文件状态管理的接口，由JAVA进行状态的管理、切换。
         * 理论上可能重新加载的情况包括
         * \li 同一插件目录，但文件更新
         * \li 插件目录发生了变化
         * 根本上，未来仍需考虑多APP的支持。
         */
        void UpdateIntegrateModel(String aIntegrateModelPath, boolean forceUpdate);
    }

}
