package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkDeleteRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformExternalLink;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 想定平台外部链接服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 12:19:04
 */
public interface IScenarioPlatformExternalLinkService extends IService<ScenarioPlatformExternalLink> {

    /**
     * 查询平台外部链接列表数据
     * @param searchRequest 查询条件
     * @return 外部链接列表数据
     */
    List<ScenarioPlatformExternalLinkVO> list(ScenarioPlatformExternalLinkSearchRequest searchRequest);

    /**
     * 外部链接详情
     * @param platformId 平台 ID
     * @return 外部链接详情
     */
    ScenarioPlatformExternalLinkInfoVO getInfo(Long platformId);

    /**
     * 创建外部链接数据
     * @param request 创建数据
     */
    void create(ScenarioPlatformExternalLinkSaveRequest request);

    /**
     * 删除外部链接数据
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     */
    void delete(Long scenarioId,Long platformId);

    /**
     * 批量删除外部链接数据
     * @param request 删除条件
     */
    void deleteBatch(ScenarioPlatformExternalLinkDeleteRequest request);

}
