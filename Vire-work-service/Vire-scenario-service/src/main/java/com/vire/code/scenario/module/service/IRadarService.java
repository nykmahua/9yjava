package com.vire.code.scenario.module.service;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.scenario.module.entity.form.RadarForm;
import com.vire.code.scenario.module.entity.form.RadarSearchForm;
import com.vire.code.scenario.module.entity.form.RadarUpdateForm;
import com.vire.code.scenario.module.entity.form.SignatureForm;
import com.vire.code.scenario.module.entity.vo.RadarSearchVO;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/10 11:29
 */
public interface IRadarService {
    Double[][] radarRcs(RadarForm radarForm);

    Double[][] antenna(RadarForm radarForm);

    /**
     * 雷达探测
     *
     * @param radarForm
     * @return
     */
    List<RadarSearchVO> radarSearch(RadarSearchForm radarForm);

    /**
     * 查看雷达目标特性文件内容
     *
     * @param radarForm
     * @return
     */
    String getSignature(RadarForm radarForm);

    /**
     * 修改雷达目标特性文件内容
     *
     * @param radarForm
     * @return
     */
    void updateSignature(RadarUpdateForm radarForm);
}
