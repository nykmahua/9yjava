package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.io.resource.InputStreamResource;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.entity.vo.EvtResourceVo;
import com.vire.code.scenario.module.mapper.EvtResourceMapper;
import com.vire.code.scenario.module.service.IEvtResourceService;
import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.mapper.EvtParesContentMapper;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IEvtResourceServiceImp extends ServiceImpl<EvtResourceMapper, EvtResource> implements IEvtResourceService {

    @Resource
    private EvtResourceMapper evtResourceMapper;

    @Resource
    private EvtParesContentMapper evtParesContentMapper;

    @Resource
    private MinioFeignClient minioFeignClient;

    /**
     * @param files
     * @param currentUserId
     */
    @Override
    public List<String> addEvtResource(MultipartFile[] files, Long currentUserId) {

        List<String> fileIds = new ArrayList<>();
        //上传文件
        for (MultipartFile file : files) {
            String fileName = null;
            try {
                //切割,找到文件名， 文件后缀， 上传的文件名
                String originalFilename = file.getOriginalFilename();
                int lastIndex = originalFilename.lastIndexOf(".");
                fileName = originalFilename.substring(0, lastIndex);
                String alias = fileName + currentUserId;
                QueryWrapper<EvtResource> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(EvtResource::getAlias, alias);
                EvtResource evtResource = evtResourceMapper.selectOne(queryWrapper);
                //存在的evt文件直接进行更新
                if (evtResource != null) {
                    log.info("用户:{},上传的{}文件已存在,正在进行文件更新", currentUserId, originalFilename);
                    Result<MinioFileCommonVo> minioFileCommonVoResult = minioFeignClient.updateFile(Long.parseLong(evtResource.getFileId()), file);
                    if (minioFileCommonVoResult == null || minioFileCommonVoResult.getData() == null) {
                        continue;
                    }
                    MinioFileCommonVo data = minioFileCommonVoResult.getData();
                    evtResource.setFileSize(String.valueOf(data.getSize()));
                    evtResource.setUpdateTime(new Date());
                    evtResourceMapper.updateById(evtResource);
                    log.info("用户:{},上传的{}文件更新成功", currentUserId, originalFilename);
                    fileIds.add(evtResource.getFileId());
                    continue;
                }

                log.info("用户:{},正在上传{}文件", currentUserId, originalFilename);
                //不存在的evt文件进行新建
                InputStreamResource resource = new InputStreamResource(file.getInputStream(), file.getOriginalFilename());
                minioFeignClient.addFileWithFileName("scenario-file", alias, resource.getStream());
                Result<MinioFileCommonVo> minioFileCommonVoResult = minioFeignClient.addFile("scenario-file", file);
                if (minioFileCommonVoResult == null || minioFileCommonVoResult.getData() == null) {
                    log.info("用户:{},上传{}文件失败,原因未知,请排查minio日志", currentUserId, originalFilename);
                    continue;
                }
                MinioFileCommonVo data = minioFileCommonVoResult.getData();
                evtResource = new EvtResource();
                evtResource.setFileSize(String.valueOf(data.getSize()));
                evtResource.setAlias(alias);
                evtResource.setBucket(data.getBucketName());
                evtResource.setFileId(String.valueOf(data.getId()));
                evtResource.setFileSuffix(".evt");
                evtResource.setFullName(originalFilename);
                evtResource.setFileName(fileName);
                evtResource.setCreateTime(new Date());
                evtResource.setCreateUserId(String.valueOf(currentUserId));
                evtResource.setRemoteFileLocal(data.getFullPath());
                evtResourceMapper.insert(evtResource);
                fileIds.add(evtResource.getFileId());
                log.info("用户:{},上传{}文件成功", currentUserId, originalFilename);
            } catch (Exception e) {
                log.error("上传evt文件失败，文件名：{},上传用户id：{},错误原因：{}", fileName, currentUserId, e.getMessage());
                continue;
            }
        }
        return fileIds;
    }

    @Override
    public List<EvtResource> selectEvtResourceVos(EvtResourceVo evtResourceVo) {
        Long userId = null;
        if (StringUtils.isEmpty(evtResourceVo.getCreateUserId())) {
            userId = LoginUtil.currentUserId();
        } else {
            userId = Long.parseLong(evtResourceVo.getCreateUserId());
        }

        LambdaQueryWrapper<EvtResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EvtResource::getCreateUserId, userId);
        if (!StringUtils.isEmpty(evtResourceVo.getFileName())) {
            queryWrapper.like(EvtResource::getFileName, evtResourceVo.getFileName());
        }
        return evtResourceMapper.selectList(queryWrapper);
    }


    @Override
    public void deleteVetByFileIds(List<String> fileIds) {
        //防止前端传错id删错文件，做一个权限的校验
        Long userId = LoginUtil.currentUserId();
        EvtResourceVo evtResourceVo = new EvtResourceVo();
        evtResourceVo.setCreateUserId(String.valueOf(userId));
        List<EvtResource> evtResources = this.selectEvtResourceVos(evtResourceVo);
        if (evtResources == null || evtResources.isEmpty()) {
            log.info("用户:{} 删除evt文件失败,fileIds:{},原因当前用户不存在上传的evt文件", userId, JSONArray.toJSONString(fileIds));
            return;
        }

        Set<String> deleteFileIds = new HashSet<>();
        Set<String> deleteEvtIds = new HashSet<>();
        for (EvtResource evtResource : evtResources) {
            if (fileIds.contains(evtResource.getFileId())) {
                deleteFileIds.add(evtResource.getFileId());
                deleteEvtIds.add(evtResource.getId());
            }
        }
//deleteFileIds
        if (!deleteFileIds.isEmpty()) {
            //权限校验完进行删除
            LambdaQueryWrapper<EvtResource> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(EvtResource::getFileId, deleteFileIds);
            evtResourceMapper.delete(queryWrapper);
        }

        if (!deleteEvtIds.isEmpty()) {
            //权限校验完进行删除
            LambdaQueryWrapper<EvtParesContent> contentWrapper = new LambdaQueryWrapper<>();
            contentWrapper.in(EvtParesContent::getEvtId, deleteEvtIds);
            evtParesContentMapper.delete(contentWrapper);
        }

        for (String fileId : deleteFileIds) {
            log.info("用户:{} 正在删除evt文件,fileId:{}", userId, fileId);
            minioFeignClient.delete(Long.valueOf(fileId));
            log.info("用户:{} 删除evt文件成功,fileId:{}", userId, fileId);
        }

    }

}
