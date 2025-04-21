package com.vire.code.scenario.module.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sun.jna.Library;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.mapper.ModelCategoryFormMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 创建一个缓存，记录当前引擎加载的模型库ID插件，以及当前操作用于的模型库ID
 *
 * @author luohuanran@vire.cn
 * @date 2025/3/6 9:04
 */
@Slf4j
public class ModelJniInvokeManager {

    // 当前使用的模型库ID
    private static final ThreadLocal<Long> currentUsedModelLibraryId = new ThreadLocal<>();
    private static final ThreadLocal<LibraryPluginLoad> currentNeedLoadPlugin = new ThreadLocal<>();

    private static LibraryPluginLoad currentLoadedPlugin = null;

    @Data
    public static class LibraryPluginLoad {
        private Long libraryId;
        private List<String> plugins;

        public LibraryPluginLoad(Long libraryId, List<String> plugins) {
            this.libraryId = libraryId;
            this.plugins = plugins;
        }

        public boolean isEmpty() {
            return CollectionUtil.isEmpty(plugins);
        }

        /**
         * 检查当前加载的插件和需要加载的插件是否一样
         *
         * @param load
         * @return
         */
        public boolean same(LibraryPluginLoad load) {
            if (!this.libraryId.equals(load.libraryId)) {
                return false;
            }

            if (CollectionUtil.isEmpty(plugins) || CollectionUtil.isEmpty(load.plugins)) {
                if (!CollectionUtil.isEmpty(plugins) || !CollectionUtil.isEmpty(load.plugins)) {
                    return false;
                }
            }

            if (plugins.size() != load.plugins.size()) {
                return false;
            }

            for (String plugin : plugins) {
                boolean find = false;
                for (String plugin1 : load.getPlugins()) {
                    if (plugin.equals(plugin1)) {
                        find = true;
                        break;
                    }
                }
                if (!find) {
                    return false;
                }
            }

            return true;
        }
    }

    public static void setCurrentUsedModelLibraryId(Long libraryId) {
        currentUsedModelLibraryId.set(libraryId);
    }

    public static void clearCurrentUsedModelLibraryId() {
        currentUsedModelLibraryId.remove();
    }

    public static void setCurrentNeedLoadPlugin(LibraryPluginLoad load) {
        currentNeedLoadPlugin.set(load);
    }

    public static void clearCurrentNeedLoadPlugin() {
        currentNeedLoadPlugin.remove();
    }

    /**
     * 检查是否需要进行插件重加载
     *
     * @return
     */
    private static boolean isNeedReloadPlugin(LibraryPluginLoad currentNeedPlugin) {
        if (Objects.isNull(currentLoadedPlugin)) {
            // 未加载过集成插件
            return !currentNeedPlugin.isEmpty();
        }
        return !currentLoadedPlugin.same(currentNeedPlugin);
    }

    private static LibraryPluginLoad getLibraryPlugin(Long libraryId) {
        if (currentNeedLoadPlugin.get() != null) {
            return currentNeedLoadPlugin.get();
        }

        ModelCategoryFormMapper mapper = SpringContextUtils.getBean(ModelCategoryFormMapper.class);
        List<String> plugins = mapper.selectList(new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE)
                .isNotNull(ModelCategoryForm::getJson)).stream().map(ModelCategoryForm::getEnginePath).collect(Collectors.toList());
        return new LibraryPluginLoad(libraryId, plugins);
    }

    /**
     * 重新加载插件
     *
     * @param libraryPluginLoad 需要重新加载的插件信息
     */
    private static void reloadPlugins(LibraryPluginLoad libraryPluginLoad) {
        IModelLibraryService modelLibraryService = SpringContextUtils.getBean(IModelLibraryService.class);
        String localPath = modelLibraryService.getModuleLibraryLocalPath(libraryPluginLoad.getLibraryId());
        // 获取模型库中的插件信息
        String pluginDir = Paths.get(localPath, GlobalConst.INTEGRATION_DLL_PATH).toAbsolutePath().toString();
        log.info("调用引擎加载模型库插件:libraryId:{}, integrationPlugin:{}", libraryPluginLoad.getLibraryId(), pluginDir);
        ModelManagerCoreUtil.reloadIntegrationPlugin(pluginDir);
    }

    public static void clearLibraryIntegrationDir(Long libraryId) {
        if (Objects.isNull(currentLoadedPlugin)) {
            return;
        }
        if (!currentLoadedPlugin.getLibraryId().equals(libraryId)) {
            return;
        }
        log.info("清除引擎加载模型库插件:libraryId:{}", libraryId);
        // 空目录进行卸载
        ModelManagerCoreUtil.reloadIntegrationPlugin("");
    }

    /**
     * 动态代理类，用于调用模型方法前进行拦截
     */
    @Slf4j
    public static class ModelInvocationHandler implements InvocationHandler {

        private final Library instance;

        // 忽略的方法集合，这些方法不会被拦截
        private static final List<String> ignoreMethodNames = Arrays.asList("UpdateIntegrateModel");

        private ModelInvocationHandler(Library instance) {
            this.instance = instance;
        }

        public static ModelInvocationHandler getInstance(Library library) {
            return new ModelInvocationHandler(library);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            synchronized (ModelInvocationHandler.class) {
                String name = method.getName();
//                log.info("调用引擎方法, {}", name);
                boolean ignore = ignoreMethodNames.contains(name);
                if (!ignore) {
                    // 前置执行
                    Long libraryId = currentUsedModelLibraryId.get();
                    if (Objects.nonNull(libraryId)) {
                        LibraryPluginLoad currentNeedPlugin = getLibraryPlugin(libraryId);
                        if (isNeedReloadPlugin(currentNeedPlugin)) {
                            reloadPlugins(currentNeedPlugin);
                            currentLoadedPlugin = currentNeedPlugin;
                        }
                    }
                }
                return method.invoke(instance, args);
            }
        }
    }
}
