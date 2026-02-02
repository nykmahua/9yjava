package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.scenario.entity.dto.*;
import com.vire.code.scenario.scenario.entity.form.EditPlatformLocationPara;
import com.vire.code.scenario.scenario.entity.form.force.ForceProgrammingExportForm;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface ILcForceProgrammingService {

    /**
     * 兵力编成新增
     *
     * @param addDTO
     * @return
     */
    Long save(LcForceProgrammingDTO addDTO);

    /**
     * 兵力编成列表查询
     *
     * @param forceName
     * @param formation
     * @param parentId
     * @param scenarioId
     * @return
     */
    List<LcForceProgrammingListDTO> list(String forceName, String formation, Long parentId, String scenarioId);

    /**
     * 兵力编成删除
     *
     * @param id
     * @return
     */
    Set<Long> delete(Long id);

    /**
     * 兵力编成修改
     *
     * @param updateDTO
     * @return
     */
    Long update(LcForceProgrammingDTO updateDTO);

    /**
     * 兵力编成属性新增
     *
     * @param lcForceAttributeDTOS
     * @return
     */
    List<Long> saveAttribute(List<LcForceAttributeDTO> lcForceAttributeDTOS);

    /**
     * 兵力编成属性删除
     *
     * @param id
     */
    void deleteAttribute(Long id);

    /**
     * 兵力编成属性修改
     *
     * @param lcForceAttributeDTOS
     * @return
     */
    Long updateAttribute(List<LcForceAttributeDTO> lcForceAttributeDTOS);

    /**
     * 兵力编成复制
     *
     * @param copyDTO
     */
    void copy(LcForceProgrammingCopyDTO copyDTO);

    /**
     * 根据id查询兵力编成属性信息
     *
     * @param id
     * @return
     */
    List<LcForceAttributeDTO> detailAttribute(Long id);

    /**
     * 部署兵力编成
     *
     * @param dto
     */
    void saveForcePlat(ForcePlatformListDTO dto);

    /**
     * 查询部署兵力编成列表
     *
     * @param scenarioEditId
     * @param scenarioId
     * @return
     */
    List<LcForcePlatformQueryDTO> listForcePlat(String scenarioEditId, String scenarioId);

    /**
     * 查询部署兵力编成数量
     *
     * @param forceId
     * @param type
     * @param scenarioEditId
     * @param scenarioId
     * @return
     */
    List<ForcePlatformNumDTO> numForcePlat(Long forceId, String type, String scenarioEditId, String scenarioId);

    /**
     * 查询力量手段列表
     *
     * @param modelTreeForm
     * @return
     */
    List<LcModelCategoryFormTreeVo> lcModelTree(ModelTreeForm modelTreeForm);

    /**
     * 根据平台名称查询力量手段信息
     *
     * @param platformName
     * @return
     */
    List<LcForceModelDetailDTO> lcModelById(String platformName);

    /**
     * 力量手段删除
     *
     * @param forceId
     * @param scenarioId
     * @param forceName
     * @param scenarioEditId
     * @return
     */
    Set<Long> delForcePlat(Long forceId, String forceName, String scenarioId, String scenarioEditId);

    /**
     * excel导入
     *
     * @param file
     */
    void importExcel(MultipartFile file);

    /**
     * excel导出
     *
     * @param response
     */
    void exportExcel(ForceProgrammingExportForm programmingExportForm, HttpServletResponse response) throws IOException;

    void importExcel2(MultipartFile file);

    void editPlatformLocation(EditPlatformLocationPara editPlatformLocationPara);

    void scenarioForceExport(HttpServletResponse response, String scenarioId);

    void exportTemp(HttpServletResponse response);

    /**
     * 兵力编成导入json文件
     *
     * @param json
     * @param flag
     * @param forceId
     */
    void importForceJson(String json, Boolean flag, Long forceId);

    /**
     * 兵力编成生成json文件
     *
     * @param response
     * @param forceProgrammingExportForm
     * @param response
     */
    void generateForceJson(ForceProgrammingExportForm forceProgrammingExportForm,HttpServletResponse response);
}
