package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.area.AreaLibrarySearchForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryAddForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryEditForm;
import com.vire.code.asset.center.entity.form.port.PortLibrarySearchForm;
import com.vire.code.asset.center.entity.model.PortLibrary;
import com.vire.code.asset.center.entity.vo.port.PortLibraryVO;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 港口库表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
public interface IPortLibraryService extends IService<PortLibrary> {

    /**
     * 查询港口库-分页
     * @param page 分页数据
     * @param portLibrarySearchForm 查询条件
     * @return 港口库-分页
     */
    Page<PortLibraryVO> selectPage(Page<PortLibrary> page, PortLibrarySearchForm portLibrarySearchForm);

    /**
     * 查询港口库
     * @param portLibrarySearchForm 查询条件
     * @return 港口库
     */
    List<PortLibraryVO> list(PortLibrarySearchForm portLibrarySearchForm);

    /**
     * 新增港口库
     * @param portLibraryAddForm 新增港口库数据
     */
    void create(PortLibraryAddForm portLibraryAddForm);

    /**
     * 编辑港口库
     * @param portLibraryEditForm 修改港口库数据
     */
    void update(PortLibraryEditForm portLibraryEditForm);

    /**
     * 删除港口库
     * @param id ID
     */
    void delete(Long id);


    /**
     * 导入港口库
     * @param file 文件
     */
    void importExcel(MultipartFile file);

    /**
     * 批量删除港口库
     * @param portLibraryDeleteForm 删除数据
     */
    void deleteBatch(PortLibraryDeleteForm portLibraryDeleteForm);
}