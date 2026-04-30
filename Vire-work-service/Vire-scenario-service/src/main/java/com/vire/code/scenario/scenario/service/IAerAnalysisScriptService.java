package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptEditRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSaveRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSearchRequest;
import com.vire.code.scenario.scenario.entity.model.AerAnalysisScript;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptInfoVO;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * AER解析脚本表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-29 09:23:15
 */
public interface IAerAnalysisScriptService extends IService<AerAnalysisScript> {

    /**
     * 查询列表
     * @param searchRequest 查询条件
     * @return 列表数据
     */
    List<AerAnalysisScriptVO> list(AerAnalysisScriptSearchRequest searchRequest);

    /**
     * 获取详情
     * @param id ID
     * @return 详情数据
     */
    AerAnalysisScriptInfoVO getInfo(Long id);

    /**
     * 新增脚本
     * @param request 新增数据
     * @return ID
     */
    Long create(AerAnalysisScriptSaveRequest request);

    /**
     * 修改脚本
     * @param request 修改数据
     */
    void update(AerAnalysisScriptEditRequest request);

    /**
     * 删除脚本
     * @param id ID
     */
    void delete(Long id);

    /**
     * 上传AER解析脚本
     * @param scriptName 脚本名称
     * @param file 文件
     * @param response 响应
     */
    void upload(String scriptName,String outputFormat,MultipartFile file, HttpServletResponse response) throws IOException;
}
