package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryDeleteRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryEditRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySaveRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySearchRequest;
import com.vire.code.asset.center.entity.model.EnvironmentLibrary;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryInfoVO;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryVO;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 环境库服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-28 11:33:43
 */
public interface IEnvironmentLibraryService extends IService<EnvironmentLibrary> {

    /**
     * 查询环境列表-分页
     * @param page 分页参数
     * @param searchRequest 查询参数
     * @return 环境列表-分页
     */
    Page<EnvironmentLibraryVO> selectPage(Page<EnvironmentLibrary> page, EnvironmentLibrarySearchRequest searchRequest);

    /**
     * 查询环境列表
     * @param searchRequest 查询参数
     * @return 环境列表
     */
    List<EnvironmentLibraryVO> list(EnvironmentLibrarySearchRequest searchRequest);

    /**
     * 获取环境详情
     * @param id ID
     * @return 环境详细信息
     */
    EnvironmentLibraryInfoVO getInfo(Long id);

    /**
     * 新增环境
     * @param request 新增环境数据
     */
    Long create(EnvironmentLibrarySaveRequest request);

    /**
     * 编辑环境
     * @param request 编辑环境数据
     */
    void update(EnvironmentLibraryEditRequest request);

    /**
     * 删除环境
     * @param id ID
     */
    void delete(Long id);

    /**
     * 批量删除数据
     * @param environmentLibraryDeleteRequest 删除条件
     */
    void deleteBatch(EnvironmentLibraryDeleteRequest environmentLibraryDeleteRequest);
}