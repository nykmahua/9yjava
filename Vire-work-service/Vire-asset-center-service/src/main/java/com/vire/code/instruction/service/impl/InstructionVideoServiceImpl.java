package com.vire.code.instruction.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.instruction.constants.InstructionConstants;
import com.vire.code.instruction.entity.form.video.InstructionVideoAddForm;
import com.vire.code.instruction.entity.form.video.InstructionVideoEditForm;
import com.vire.code.instruction.entity.form.video.InstructionVideoSearchForm;
import com.vire.code.instruction.entity.model.InstructionBanner;
import com.vire.code.instruction.entity.model.InstructionVideo;
import com.vire.code.instruction.entity.vo.banner.InstructionBannerVO;
import com.vire.code.instruction.entity.vo.video.InstructionVideoVO;
import com.vire.code.instruction.mapper.InstructionVideoMapper;
import com.vire.code.instruction.service.IInstructionVideoService;

import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * <p>
 * 使用说明视频表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@Service
public class InstructionVideoServiceImpl extends ServiceImpl<InstructionVideoMapper, InstructionVideo> implements IInstructionVideoService {

    @Resource
    private MinioFeignClient minioFeignClient;

    @Override
    public List<InstructionVideoVO> list(InstructionVideoSearchForm instructionVideoSearchForm) {
        LambdaQueryWrapper<InstructionVideo> queryWrapper = Wrappers.lambdaQuery(InstructionVideo.class);
        List<InstructionVideo> list = list(queryWrapper);
        List<InstructionVideoVO> instructionVideoVOList = new ArrayList<>();
        InstructionVideoVO instructionVideoVO;
        for (InstructionVideo instructionVideo : list) {
            instructionVideoVO = BeanUtil.toBean(instructionVideo, InstructionVideoVO.class);
            instructionVideoVOList.add(instructionVideoVO);
            if (StrUtils.isNotBlank(instructionVideo.getVideoPath())) {
                String[] split = instructionVideo.getVideoPath().split("/");
                instructionVideoVO.setVideoFileName(split[1]);
                instructionVideoVO.setVideoBucket(split[0]);
            }

            if (StrUtils.isNotBlank(instructionVideo.getCoverPath())) {
                String[] split = instructionVideo.getCoverPath().split("/");
                instructionVideoVO.setCoverPath(split[1]);
                instructionVideoVO.setCoverBucket(split[0]);
            }
        }
        return instructionVideoVOList;
    }

    @Override
    public void create(InstructionVideoAddForm instructionVideoAddForm) {
        InstructionVideo instructionVideo = BeanUtil.toBean(instructionVideoAddForm, InstructionVideo.class);

        MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionVideoAddForm.getFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        instructionVideo.setVideoPath(minioFileCommonVo.getFullPath());

        minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionVideoAddForm.getCoverFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        instructionVideo.setCoverPath(minioFileCommonVo.getFullPath());
        save(instructionVideo);
    }

    @Override
    public void update(InstructionVideoEditForm instructionVideoEditForm) {
        InstructionVideo instructionVideo = BeanUtil.toBean(instructionVideoEditForm, InstructionVideo.class);

        if (ObjectUtil.isNotNull(instructionVideoEditForm.getFile())) {
            MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionVideoEditForm.getFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
            instructionVideo.setVideoPath(minioFileCommonVo.getFullPath());
        }

        if (ObjectUtil.isNotNull(instructionVideoEditForm.getCoverFile())) {
            MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionVideoEditForm.getCoverFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
            instructionVideo.setCoverPath(minioFileCommonVo.getFullPath());
        }

        updateById(instructionVideo);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
