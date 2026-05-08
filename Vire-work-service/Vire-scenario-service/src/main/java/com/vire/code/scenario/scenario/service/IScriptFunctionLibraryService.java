package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibraryEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibraryDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.ScriptFunctionLibrary;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryVO;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 脚本函数库服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 09:14:32
 */
public interface IScriptFunctionLibraryService extends IService<ScriptFunctionLibrary> {

    /**
     * 查询列表
     * @param searchRequest 查询条件
     * @return 脚本函数列表
     */
    List<ScriptFunctionLibraryVO> list(ScriptFunctionLibrarySearchRequest searchRequest);

    /**
     * 创建脚本函数
     * @param request 创建数据
     * @return ID
     */
    Long create(ScriptFunctionLibrarySaveRequest request);

    /**
     * 修改脚本函数
     * @param request 修改数据
     */
    void update(ScriptFunctionLibraryEditRequest request);

    /**
     * 删除脚本函数
     * @param id ID
     */
    void delete(Long id);
}
