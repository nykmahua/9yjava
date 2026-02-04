package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.area.*;
import com.vire.code.asset.center.entity.model.AreaLibrary;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;


import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 全局区域规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IAreaLibraryService extends IService<AreaLibrary> {


    /**
     * 获取全局区域列表
     * @param areaLibrarySearchForm 查询条件
     * @return 全局区域数据
     */
    List<AreaLibraryVO> list(AreaLibrarySearchForm areaLibrarySearchForm);

    /**
     * 新增全局区域
     * @param areaLibraryAddForm 新增全局区域数据
     */
    void create(AreaLibraryAddForm areaLibraryAddForm);

    /**
     * 新增全局区域-网格
     * @param areaLibraryAddGridForm 新增全局区域-网格数据
     */
    void saveAreaPlanGrid(AreaLibraryAddGridForm areaLibraryAddGridForm);

    /**
     * 编辑全局区域数据
     * @param areaPlanEditForm 编辑全局区域数据
     */
    void update(AreaLibraryEditForm areaPlanEditForm);

    /**
     * 删除全局区域数据
     * @param areaLibraryDeleteForm ID
     */
    void delete(AreaLibraryDeleteForm areaLibraryDeleteForm);

    /**
     * 查询分页
     * @param page 分页数据
     * @param areaLibrarySearchForm 查询条件
     * @return 分页数据
     */
    Page<AreaLibraryVO> selectPage(Page<AreaLibrary> page, AreaLibrarySearchForm areaLibrarySearchForm);

    void deleteBatch(AreaLibraryDeleteForm areaLibraryDeleteForm);

    /**
     * 编辑区域-网格
     * @param areaLibraryAddGridForm 网格编辑数据
     */
    void editAreaPlanGrid(AreaLibraryAddGridForm areaLibraryAddGridForm);
}