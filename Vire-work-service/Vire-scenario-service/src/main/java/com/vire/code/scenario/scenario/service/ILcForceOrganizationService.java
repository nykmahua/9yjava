package com.vire.code.scenario.scenario.service;

import org.springframework.web.multipart.MultipartFile;

public interface ILcForceOrganizationService {

    /**
     * 解析word文档
     *
     * @param file
     */
    void analysisWord(MultipartFile file);
}
