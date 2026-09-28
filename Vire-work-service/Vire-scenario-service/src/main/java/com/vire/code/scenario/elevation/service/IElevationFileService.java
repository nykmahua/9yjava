package com.vire.code.scenario.elevation.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.elevation.entity.form.ElevationFileAssociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFileDisassociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFilePageRequest;
import com.vire.code.scenario.elevation.entity.vo.ElevationFileVO;
import org.springframework.web.multipart.MultipartFile;

public interface IElevationFileService {

    ElevationFileVO upload(MultipartFile file);

    Page<ElevationFileVO> page(ElevationFilePageRequest request);

    void associate(ElevationFileAssociateRequest request);

    void disassociate(Long id, ElevationFileDisassociateRequest request);

    void delete(Long id);
}
