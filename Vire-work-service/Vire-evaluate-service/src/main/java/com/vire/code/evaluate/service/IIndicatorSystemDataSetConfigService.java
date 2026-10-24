package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.common.ResultPage;
import com.vire.code.base.feign.entity.vo.ScenarioVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemDataSetConfigVo;
import com.vire.code.evaluate.entity.form.IndicatorSystemDataSetConfigSaveForm;
import com.vire.code.evaluate.entity.model.DataSetInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标-数据集配置 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
public interface IIndicatorSystemDataSetConfigService extends IService<IndicatorSystemDataSetConfig> {

    /**
     * 事后评估
     * @param configId 配置id
     * @return 本次生成的评估记录id
     */
    Integer runConfigTaskAfter(Integer configId);

    /**
     * 保存任务配置
     * @param form 配置参数
     */
    Integer saveConfig(IndicatorSystemDataSetConfigSaveForm form);

    /**
     * 列出所有任务配置
     * @param current
     * @param size
     */
    ResultPage<IndicatorSystemDataSetConfigVo> listAll(Long current, Long size);

    /**
     * 复制评估任务配置
     *
     * @param id 任务配置
     */
    IndicatorSystemDataSetConfig copy(Integer id);

    /**
     * 通过配置id查询对应想定
     */
    Map<Integer, ScenarioVo> getScenarioMapByIds(List<Integer> ids);
    /**
     * 通过配置id查询对应数据集
     */
    Map<Integer, DataSetInfo> getDataSetByIds(List<Integer> ids);

    /**
     * 通过配置id查询对应数据集
     */
    Map<Integer, IndicatorSystem> getIndicatorSystemByIds(List<Integer> ids);

    boolean del(Integer id);

    /**
     * 导出 Word
     * @param recordId 任务记录 ID
     * @param files 文件
     * @param locale 报告语言
     * @param translations 报告文字翻译映射
     * @param response 响应
     */
    void exportWord(Integer recordId,
                    MultipartFile[] files,
                    String locale,
                    String translations,
                    HttpServletResponse response) throws Exception;

    /**
     * 导出PDF
     * @param recordId 任务记录 ID
     * @param files 文件
     * @param locale 报告语言
     * @param translations 报告文字翻译映射
     * @param response 响应
     */
    void exportPDF(Integer recordId,
                   MultipartFile[] files,
                   String locale,
                   String translations,
                   HttpServletResponse response) throws Exception;
}
