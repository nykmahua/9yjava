package com.vire.code.scenario.core.service;



import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.common.version.VersionAddForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionEditForm;
import com.vire.code.scenario.core.entity.form.common.version.VersionSearchForm;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;

import java.util.List;

/**
 * <p>
 * 版本表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */
public interface IVersionService extends IService<Version> {

    /**
     * 查询版本列表
     * @param versionSearchForm
     * @return
     */
    List<VersionVO> selectVersionVOList(VersionSearchForm versionSearchForm);

    /**
     * 保存版本
     * @param versionAddForm 版本添加数据
     */
    void save(VersionAddForm versionAddForm);

    /**
     * 编辑版本
     * @param versionEditForm 版本编辑数据
     */
    void edit(VersionEditForm versionEditForm);

    /**
     * 删除版本
     * @param versionId 版本ID
     */
    void delete(Long versionId);

    /**
     * 初始化版信息
     * @param businessId 业务ID
     * @param businessType 业务类型
     * @return 版本ID
     */
    Long initial(Long businessId, String businessType);
}