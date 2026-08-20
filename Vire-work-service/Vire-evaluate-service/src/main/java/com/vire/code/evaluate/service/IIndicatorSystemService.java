package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.form.IndicatorSystemAddForm;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.vo.IndicatorClassExportVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemExportVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 指标体系表 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
public interface IIndicatorSystemService extends IService<IndicatorSystem> {

    /**
     * 新增质保体系
     *
     * @param para 指标体系表
     * @return 是否成功
     */
    Integer add(IndicatorSystemAddForm para);

    /**
     * 根据id删除指标体系
     *
     * @param id 指标体系id
     */
    boolean deleteIndicatorSystemById(Integer id);

    /**
     * 复制指标体系
     *
     * @param id 指标体系id
     * @return 是否成功
     */
    boolean copy(Integer id);

    /**
     * 根据指标id获取关联的指标体系
     *
     * @param indicatorId 指标id
     * @return 指标体系
     */
    List<IndicatorSystem> getByIndicatorId(Integer indicatorId);

    void exportXml(Integer id, HttpServletResponse response);

    void importXml(Integer parentId, MultipartFile file);

    void importIndicatorSystem(MultipartFile file);

    List<Integer> importIndicatorSystem(IndicatorClassExportVo exportVo);

    IndicatorSystemExportVo exportIndicatorSystemData(Integer systemId);

    void exportIndicatorSystem(Integer classId, HttpServletResponse response);
}
