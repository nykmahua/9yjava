package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ZipUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.MinioUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.SetPluginAutoLoadReq;
import com.vire.code.scenario.scenario.entity.form.UploadPluginResourceReq;
import com.vire.code.scenario.scenario.entity.model.PluginResource;
import com.vire.code.scenario.scenario.entity.vo.PluginResourceListVo;
import com.vire.code.scenario.scenario.service.PluginResourceService;
import com.vire.code.scenario.scenario.service.provider.PluginResourceProvider;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 17:40
 */
@Service
@Slf4j
public class PluginResourceServiceImpl implements PluginResourceService {

    @Value("${ewx.bin-path}")
    private String binPath;
    @Autowired
    private PluginResourceProvider pluginResourceProvider;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Override
    public PageResult<PluginResourceListVo> listAll(String searchKey, Integer current, Integer size) {
//        Long userId = LoginUtil.currentUserId();
        Page<PluginResource> page = pluginResourceProvider.lambdaQuery()
                .eq(PluginResource::getIsDelete, CommonConstants.FALSE)
//                .eq(PluginResource::getUserId, userId)
                .like(StringUtils.isNotBlank(searchKey), PluginResource::getResourceName, searchKey)
                .orderByAsc(PluginResource::getResourceName)
                .page(new Page<>(current, size));
        return PageResult.fromPageCopyData(page, PluginResourceListVo.class);
    }

    @Override
    public void uploadPluginResource(UploadPluginResourceReq req) {
        MinioFileCommonVo fileCommonVo = null;
        Path tmpPath = null;
        try {
            tmpPath = CommonUtil.getTmpPath("scenario", UUID.fastUUID().toString(true), req.getFile().getOriginalFilename());
            Files.createDirectories(tmpPath.getParent());
            req.getFile().transferTo(tmpPath);
            fileCommonVo = MinioUtil.uploadPluginResource(tmpPath.toFile());
            PluginResource resource = new PluginResource();
            BeanUtil.copyProperties(req, resource);
            resource.setFileId(fileCommonVo.getId());
            resource.setResourceName(req.getResourceName());
            if (StringUtils.isEmpty(resource.getResourceName())) {
                resource.setResourceName(req.getFile().getOriginalFilename());
            }
            Long userId = LoginUtil.currentUserId();
            resource.setUserId(userId);
            Integer count = pluginResourceProvider.lambdaQuery()
                    .eq(PluginResource::getResourceName, resource.getResourceName())
//                    .eq(PluginResource::getUserId, resource.getUserId())
                    .eq(PluginResource::getIsDelete, CommonConstants.FALSE)
                    .count();
            if (count > 0) {
                throw new ServiceException("文件已经存在");
            }
            pluginResourceProvider.save(resource);
        } catch (RuntimeException | IOException e) {
            try {
                MinioUtil.delByFileID(fileCommonVo.getId());
            } catch (Exception e2) {
                log.error("删除上传的文件失败", e2);
            }
            throw new RuntimeException(e);
        } finally {
            if (tmpPath != null) {
                FileUtil.del(tmpPath);
            }
        }

    }

    @Override
    public void del(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            log.info("删除的id列表为空,已忽略");
            return;
        }
        boolean update = pluginResourceProvider.lambdaUpdate()
                .set(PluginResource::getIsDelete, CommonConstants.TRUE)
                .in(PluginResource::getId, ids)
                .update();
        if (!update) {
            throw new ServiceException("删除失败");
        }
    }

    @SneakyThrows
    @Override
    public void download(HttpServletResponse response, List<Long> ids, Integer useZip) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("ids不能为空");
        }
        if (ids.size() == 1 && useZip == 0) {
            PluginResource resource = pluginResourceProvider.getById(ids.get(0));
            if (resource == null || Objects.equals(resource.getIsDelete(), CommonConstants.TRUE)) {
                throw new ServiceException("资源不存在");
            }
            try (InputStream inputStream = minioFeignClient.downloadFile(resource.getFileId())) {
                CommonUtil.setHeaderFileName(response, resource.getResourceName());
                IoUtil.copy(inputStream, response.getOutputStream());
            }
        } else {
            CommonUtil.setHeaderFileName(response, "batch_" + DateUtil.now() + ".zip");
            ServletOutputStream outputStream = response.getOutputStream();
            ArrayList<String> names = new ArrayList<>();
            ArrayList<InputStream> inputStreams = new ArrayList<>();
            for (Long id : ids) {
                PluginResource resource = pluginResourceProvider.getById(id);
                if (resource == null || Objects.equals(resource.getIsDelete(), CommonConstants.TRUE)) {
                    throw new ServiceException("资源不存在");
                }
                InputStream inputStream = minioFeignClient.downloadFile(resource.getFileId());
                if (!names.contains(resource.getResourceName())) {
                    names.add(resource.getResourceName());
                } else {
                    String resourceName = resource.getResourceName();
                    String prefix = FileUtil.getPrefix(resourceName);
                    String newName = prefix + "_" + UUID.fastUUID().toString(true) + "." + FileUtil.getSuffix(resourceName);
                    names.add(newName);
                }
                inputStreams.add(inputStream);
            }
            ZipUtil.zip(outputStream, names.toArray(new String[ids.size()]), inputStreams.toArray(new InputStream[ids.size()]));
        }

    }

    @Override
    public List<PluginResourceListVo> syncLocalPlugin(Path path, List<Long> enablePluginIds, List<Long> disablePluginIds) {
        //尝试删除之前的数据
        Path deletedPluginsPath = path.resolve("deleted_plugins");
        try {
            FileUtil.del(deletedPluginsPath);
        } catch (Exception ignored) {
        }
        for (Long id : disablePluginIds) {
            PluginResource resource = pluginResourceProvider.getById(id);
            if (resource == null || Objects.equals(resource.getIsDelete(), CommonConstants.TRUE)) {
                continue;
            }
            Path pluginPath = path.resolve(resource.getResourceName());
            try {
                FileUtil.del(pluginPath);
            } catch (Exception ignored) {
                //删除失败，移动至临时目录（插件被模型管理相关占用）
                try {
                    String newName = resource.getResourceName() + "." + UUID.fastUUID().toString(true);
                    FileUtil.move(pluginPath, path.resolve("deleted_plugins").resolve(newName), true);
                } catch (Exception ignored1) {
                }
            }
        }
        ArrayList<String> names = new ArrayList<>();
        for (Long id : enablePluginIds) {
            PluginResource resource = pluginResourceProvider.getById(id);
            if (resource == null || Objects.equals(resource.getIsDelete(), CommonConstants.TRUE)) {
                throw new ServiceException("资源不存在");
            }
            if (!names.contains(resource.getResourceName())) {
                names.add(resource.getResourceName());
            }
            Path pluginPath = path.resolve(resource.getResourceName());
            if (Files.exists(pluginPath)) {
                continue;
            }
            InputStream inputStream = minioFeignClient.downloadFile(resource.getFileId());
            FileUtil.writeFromStream(inputStream, pluginPath.toFile());
        }
        if (CollectionUtils.isEmpty(enablePluginIds)) {
            return Collections.emptyList();
        }
        List<PluginResource> pluginResources = pluginResourceProvider.listByIds(enablePluginIds);
        return BeanUtil.copyToList(pluginResources, PluginResourceListVo.class);
    }


    @Override
    public void setPluginAutoLoad(SetPluginAutoLoadReq req) {
        Path path = Paths.get(binPath, "wsf_plugins");
        List<PluginResourceListVo> listVos = null;
        try {
            //设置插件自动加载
            if (!req.isOnlyUpdateDb()) {
                listVos = syncLocalPlugin(path, req.getEnablePluginIds(), req.getDisablePluginIds());
            }
            //记录插件自动启动
            if (CollectionUtil.isNotEmpty(req.getEnablePluginIds())) {
                pluginResourceProvider.lambdaUpdate()
                        .set(PluginResource::getAutoLoad, CommonConstants.TRUE)
                        .in(PluginResource::getId, req.getEnablePluginIds())
                        .update();
            }
            if (CollectionUtil.isNotEmpty(req.getDisablePluginIds())) {
                pluginResourceProvider.lambdaUpdate()
                        .set(PluginResource::getAutoLoad, CommonConstants.FALSE)
                        .in(PluginResource::getId, req.getDisablePluginIds())
                        .update();
            }
        } catch (Exception e) {
            if (listVos != null) {
                for (PluginResourceListVo vo : listVos) {
                    Path pluginPath = path.resolve(vo.getResourceName());
                    FileUtil.del(pluginPath);
                }
            }
            throw e;
        }
    }

    @Override
    public List<PluginResourceListVo> getAllEnabledList() {
        List<PluginResource> list = pluginResourceProvider.lambdaQuery()
                .eq(PluginResource::getAutoLoad, CommonConstants.TRUE)
                .like(PluginResource::getIsDelete, CommonConstants.FALSE)
                .list();
        return BeanUtil.copyToList(list, PluginResourceListVo.class);
    }

    @Override
    public List<PluginResourceListVo> listByIds(String ids) {
        List<Long> collect = Arrays.stream(ids.split(",")).map(Long::parseLong).collect(Collectors.toList());
        if (collect.isEmpty()) {
            return new ArrayList<>();
        }
        List<PluginResource> pluginResources = pluginResourceProvider.listByIds(collect);
        return BeanUtil.copyToList(pluginResources, PluginResourceListVo.class);
    }

}