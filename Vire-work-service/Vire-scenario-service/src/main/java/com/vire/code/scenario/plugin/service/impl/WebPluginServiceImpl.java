package com.vire.code.scenario.plugin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.plugin.entity.form.WebPluginUploadRequest;
import com.vire.code.scenario.plugin.entity.model.WebPlugin;
import com.vire.code.scenario.plugin.entity.vo.WebPluginVO;
import com.vire.code.scenario.plugin.mapper.WebPluginMapper;
import com.vire.code.scenario.plugin.service.IWebPluginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 网页插件服务实现。
 */
@Service
@Slf4j
public class WebPluginServiceImpl extends ServiceImpl<WebPluginMapper, WebPlugin> implements IWebPluginService {

    private static final String BUCKET_NAME = "web-plugin";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList("js", "ts");

    @Resource
    private MinioFeignClient minioFeignClient;

    @Override
    public List<WebPluginVO> listAll() {
        return convertList(list(Wrappers.<WebPlugin>lambdaQuery().orderByDesc(WebPlugin::getCreatedTime)));
    }

    @Override
    public List<WebPluginVO> listEnabled() {
        return convertList(list(Wrappers.<WebPlugin>lambdaQuery()
                .eq(WebPlugin::getEnabled, 1)
                .eq(WebPlugin::getVisible, 1)
                .orderByAsc(WebPlugin::getCreatedTime)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WebPluginVO upload(WebPluginUploadRequest request) {
        String pluginName = StrUtil.trim(request.getName());
        String originalFileName = request.getFile().getOriginalFilename();
        if (StrUtil.isBlank(originalFileName)) {
            throw new ServiceException("插件文件名称不能为空");
        }
        String fileName = FileUtil.getName(originalFileName);
        String fileType = FileUtil.getSuffix(fileName).toLowerCase(Locale.ROOT);

        if (StrUtil.isBlank(fileName) || !ALLOWED_FILE_TYPES.contains(fileType)) {
            throw new ServiceException("仅支持上传.js或.ts文件");
        }
        if (request.getFile().isEmpty()) {
            throw new ServiceException("插件文件不能为空");
        }
        if (request.getFile().getSize() > MAX_FILE_SIZE) {
            throw new ServiceException("插件文件不能超过5MB");
        }
        if (count(Wrappers.<WebPlugin>lambdaQuery().eq(WebPlugin::getName, pluginName)) > 0) {
            throw new ServiceException("插件名称已存在");
        }
        if (count(Wrappers.<WebPlugin>lambdaQuery().eq(WebPlugin::getFileName, fileName)) > 0) {
            throw new ServiceException("插件文件已存在");
        }

        MinioFileCommonVo uploadedFile = FeignUtils.invokeAndGetData(
                () -> minioFeignClient.addFile(BUCKET_NAME, request.getFile()),
                ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        try {
            WebPlugin plugin = new WebPlugin();
            plugin.setName(pluginName);
            plugin.setDescription(StrUtil.trim(request.getDescription()));
            plugin.setFileName(fileName);
            plugin.setFileType(fileType);
            plugin.setFileId(uploadedFile.getId());
            plugin.setEnabled(0);
            plugin.setVisible(1);
            save(plugin);
            return BeanUtil.toBean(plugin, WebPluginVO.class);
        } catch (RuntimeException exception) {
            try {
                FeignUtils.invokeAndGetData(
                        () -> minioFeignClient.delete(uploadedFile.getId()),
                        ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
            } catch (Exception cleanupException) {
                log.error("网页插件上传失败后清理MinIO文件失败，fileId:{}", uploadedFile.getId(), cleanupException);
            }
            throw exception;
        }
    }

    @Override
    public void enable(Long id) {
        WebPlugin plugin = validateExist(id);
        plugin.setEnabled(1);
        plugin.setVisible(1);
        updateById(plugin);
    }

    @Override
    public void updateVisible(Long id, Integer visible) {
        if (visible == null || (visible != 0 && visible != 1)) {
            throw new ServiceException("显示状态参数错误");
        }
        WebPlugin plugin = validateExist(id);
        if (!Integer.valueOf(1).equals(plugin.getEnabled())) {
            throw new ServiceException("请先加载插件");
        }
        plugin.setVisible(visible);
        updateById(plugin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WebPlugin plugin = validateExist(id);
        FeignUtils.invokeAndGetData(
                () -> minioFeignClient.delete(plugin.getFileId()),
                ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        removeById(id);
    }

    @Override
    public String getContent(Long id) {
        WebPlugin plugin = validateExist(id);
        try (InputStream inputStream = minioFeignClient.downloadFile(plugin.getFileId())) {
            return IoUtil.readUtf8(inputStream);
        } catch (Exception exception) {
            throw new ServiceException("读取插件文件失败");
        }
    }

    private WebPlugin validateExist(Long id) {
        WebPlugin plugin = getById(id);
        if (plugin == null) {
            throw new ServiceException("插件不存在");
        }
        return plugin;
    }

    private List<WebPluginVO> convertList(List<WebPlugin> plugins) {
        return plugins.stream()
                .map(plugin -> BeanUtil.toBean(plugin, WebPluginVO.class))
                .collect(Collectors.toList());
    }
}
