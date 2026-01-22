package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.asset.center.constants.InstructionConstants;
import com.vire.code.asset.center.entity.form.banner.InstructionBannerAddForm;
import com.vire.code.asset.center.entity.form.banner.InstructionBannerEditForm;
import com.vire.code.asset.center.entity.form.banner.InstructionBannerSearchForm;
import com.vire.code.asset.center.entity.model.InstructionBanner;
import com.vire.code.asset.center.entity.vo.banner.InstructionBannerVO;
import com.vire.code.asset.center.mapper.InstructionBannerMapper;
import com.vire.code.asset.center.service.IInstructionBannerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 使用说明轮播图服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:21
 */
@Service
public class InstructionBannerServiceImpl extends ServiceImpl<InstructionBannerMapper, InstructionBanner> implements IInstructionBannerService {

    @Resource
    private MinioFeignClient minioFeignClient;


    @Override
    public List<InstructionBannerVO> list(InstructionBannerSearchForm instructionBannerSearchForm) {
        LambdaQueryWrapper<InstructionBanner> queryWrapper = Wrappers.lambdaQuery(InstructionBanner.class);
        List<InstructionBanner> list = list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<InstructionBannerVO> instructionBannerVOList = new ArrayList<>();
        InstructionBannerVO instructionBannerVO;
        for (InstructionBanner instructionBanner : list) {
            instructionBannerVO = BeanUtil.toBean(instructionBanner, InstructionBannerVO.class);
            instructionBannerVOList.add(instructionBannerVO);
            if (StrUtils.isNotBlank(instructionBanner.getImagePath())) {
                String[] split = instructionBanner.getImagePath().split("/");
                instructionBannerVO.setFileName(split[1]);
                instructionBannerVO.setBucket(split[0]);
            }
        }
        return instructionBannerVOList;
    }

    @Override
    public void create(InstructionBannerAddForm instructionBannerAddForm) {
        InstructionBanner instructionBanner = BeanUtil.toBean(instructionBannerAddForm, InstructionBanner.class);

        MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionBannerAddForm.getFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        instructionBanner.setImagePath(minioFileCommonVo.getFullPath());
        save(instructionBanner);
    }

    @Override
    public void update(InstructionBannerEditForm instructionBannerEditForm) {
        InstructionBanner instructionBanner = BeanUtil.toBean(instructionBannerEditForm, InstructionBanner.class);

        if (ObjectUtil.isNotNull(instructionBannerEditForm.getFile())) {
            MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile(InstructionConstants.MINIO_BUCKET, instructionBannerEditForm.getFile()), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
            instructionBanner.setImagePath(minioFileCommonVo.getFullPath());
        }

        updateById(instructionBanner);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
