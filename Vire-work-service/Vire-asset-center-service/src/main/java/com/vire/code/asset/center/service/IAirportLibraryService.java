package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryAddForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryEditForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibrarySearchForm;
import com.vire.code.asset.center.entity.form.area.AreaLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.vo.airport.AirportLibraryVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 机场库表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
public interface IAirportLibraryService extends IService<AirportLibrary> {


    /**
     * 查询机场库-分页
     * @param page 分页数据
     * @param airportLibrarySearchForm 查询条件
     * @return 机场库分页数据
     */
    Page<AirportLibraryVO> selectPage(Page<AirportLibrary> page, AirportLibrarySearchForm airportLibrarySearchForm);

    /**
     * 查询机场库
     * @param airportLibrarySearchForm 查询条件
     * @return 机场库数据
     */
    List<AirportLibraryVO> list(AirportLibrarySearchForm airportLibrarySearchForm);

    /**
     * 新增机场库
     * @param airportLibraryAddForm 新增机场库数据
     */
    void create(AirportLibraryAddForm airportLibraryAddForm);

    /**
     * 编辑机场库
     * @param airportLibraryEditForm 编辑机场库数据
     */
    void update(AirportLibraryEditForm airportLibraryEditForm);

    /**
     * 删除机场库
     * @param id ID
     */
    void delete(Long id);

    /**
     * 导入机场库
     * @param file 文件
     */
    void importExcel(MultipartFile file);

    /**
     * 批量删除机场库
     * @param airportLibraryDeleteForm 删除数据
     */
    void deleteBatch(AirportLibraryDeleteForm airportLibraryDeleteForm);
}