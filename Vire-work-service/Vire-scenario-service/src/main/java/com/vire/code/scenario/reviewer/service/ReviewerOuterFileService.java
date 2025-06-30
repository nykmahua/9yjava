package com.vire.code.scenario.reviewer.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.reviewer.entity.form.ReviewerOuterFileAddForm;
import com.vire.code.scenario.reviewer.entity.form.ReviewerSearchForm;
import com.vire.code.scenario.reviewer.entity.model.ReviewerOuterFile;
import com.vire.code.scenario.reviewer.enums.ReviewerOuterFileType;
import com.vire.code.scenario.reviewer.excel.ExcelFactory;
import com.vire.code.scenario.reviewer.mapper.ReviewerOuterFileMapper;
import com.vire.code.scenario.scenario.consts.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Paths;
import java.util.Objects;

@Service
public class ReviewerOuterFileService extends ServiceImpl<ReviewerOuterFileMapper, ReviewerOuterFile> {

    @Autowired
    private MinioFeignClient minioFeignClient;

    public void addReviewerOuterFile(ReviewerOuterFileAddForm addForm) {
        String name = addForm.getName();
        if (count(new LambdaQueryWrapper<ReviewerOuterFile>().eq(ReviewerOuterFile::getName, name)) > 0) {
            throw new ServiceException("名称重复");
        }

        MultipartFile file = addForm.getFile();
        Assert.notNull(file);
        Assert.notNull(file.getOriginalFilename());
        String fileType = addForm.getFileType();

        if (ReviewerOuterFileType.AIR_TRACK_RADAR.name().equals(fileType)) {
            if (!file.getOriginalFilename().endsWith(".csv")) {
                throw new ServiceException("上传文件格式不对");
            }
        }
        ReviewerOuterFile reviewerOuterFile = new ReviewerOuterFile();

        String tmpDir = LocalCacheUtil.genModelCommonCacheRandomPath("reviewer-outer-file");
        try {
            FileUtil.mkdir(tmpDir);
            File fileTmp = new File(tmpDir, file.getOriginalFilename());
            file.transferTo(fileTmp);
            if (ReviewerOuterFileType.AIR_TRACK_RADAR.name().equals(fileType)) {
                reviewerOuterFile.setData(ExcelFactory.getDataFromAirTrackRadarFile(fileTmp.toPath().toAbsolutePath().toString()));
            } else {
                throw new ServiceException("暂不支持该文件解析");
            }
            MinioFileCommonVo fileResult = ResultHandleUtil.handle(() -> minioFeignClient.addFileWithInputStream(Constants.REVIEWER_OUTER_FILE, fileTmp), "上传文件失败");
            Long fileId = fileResult.getId();
            reviewerOuterFile.setFileId(fileId);
        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            throw new ServiceException("文件解析异常");
        } finally {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(tmpDir));
            } catch (Exception ignore) {
            }
        }

        reviewerOuterFile.setName(name);
        reviewerOuterFile.setFileType(fileType);
        save(reviewerOuterFile);
    }

    public PageResult<ReviewerOuterFile> selectList(ReviewerSearchForm searchForm) {
        LambdaQueryWrapper<ReviewerOuterFile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(ReviewerOuterFile::getName, ReviewerOuterFile::getId);
        Page<ReviewerOuterFile> page = page(searchForm.page(ReviewerOuterFile.class), queryWrapper);
        return PageResult.fromPage(page);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ReviewerOuterFile reviewerOuterFile = getById(id);
        if (Objects.isNull(reviewerOuterFile)) {
            throw new ServiceException("数据不存在");
        }

        minioFeignClient.delete(reviewerOuterFile.getFileId());
        removeById(id);
    }
}
