package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.model.version.ModelVersionSearchRequest;
import com.vire.code.scenario.module.entity.model.ModelVersion;
import com.vire.code.scenario.module.entity.vo.ModelVersionVO;

import java.util.List;

/**
 * <p>
 * 模型库版本表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-13 15:39:09
 */
public interface IModelVersionService extends IService<ModelVersion> {

    /**
     * 查询版本列表
     * @param searchRequest 查询参数
     * @return 版本列表
     */
    List<ModelVersionVO> list(ModelVersionSearchRequest searchRequest);

    /**
     * 初始化模型库版本
     * @param libraryId 模型库 ID
     * @param localPath 本地文件
     * @return 版本 ID
     */
    Long initialModelVersion(Long libraryId, String localPath);

    /**
     * 校验是否存在
     * @param versionId 版本 ID
     * @return 模型版本
     */
    ModelVersion validateExist(Long versionId);

    /**
     * 查询模型库版本数量
     * @param libraryId 模型库 ID
     * @return 模型库版本数量
     */
    Integer selectCountByLibraryId(Long libraryId);

    /**
     * 校验版本名称是否存在
     * @param versionName 版本名称
     * @return 存在否
     */
    Boolean validateNameExist(String versionName,Long libraryId);
}
