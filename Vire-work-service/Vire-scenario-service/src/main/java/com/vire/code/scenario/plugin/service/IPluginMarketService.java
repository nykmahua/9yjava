package com.vire.code.scenario.plugin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketAddForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketEditForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketEditVisibleForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketSearchForm;
import com.vire.code.scenario.plugin.entity.model.PluginMarket;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketTreeVO;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 插件市场表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-14 10:23:39
 */
public interface IPluginMarketService extends IService<PluginMarket> {

    /**
     * 查询已启用插件列表
     * @param pluginMarketSearchForm 查询条件
     * @return 已启用插件列表
     */
    List<PluginMarketVO> list(PluginMarketSearchForm pluginMarketSearchForm);

    /**
     * 查询插件列表
     * @param pluginMarketSearchForm 查询条件
     * @return 插件列表
     */
    List<PluginMarketTreeVO> selectTreeList(PluginMarketSearchForm pluginMarketSearchForm);

    /**
     * 编辑插件数据
     * @param pluginMarketEditForm 插件编辑数据
     */
    void update(PluginMarketEditForm pluginMarketEditForm);

    /**
     * 修改是否显示
     * @param pluginMarketEditForm 编辑数据
     */
    void updateVisible(PluginMarketEditVisibleForm pluginMarketEditForm);

    /**
     * 创建插件
     * @param pluginMarketAddForm 创建数据
     */
    void create(PluginMarketAddForm pluginMarketAddForm);

    /**
     * 上传图片
     * @param file 图片
     * @return
     */
    String upload(MultipartFile file);

    /**
     * 获取文件流
     * @param path 文件名
     */
    void getImage(String path, HttpServletResponse response);
}