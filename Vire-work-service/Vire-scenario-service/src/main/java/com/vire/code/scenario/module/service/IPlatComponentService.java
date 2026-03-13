package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.PlatComponentCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatComponent;
import com.vire.code.scenario.module.entity.vo.PlatComponentVo;
import com.vire.code.scenario.module.entity.vo.core.PlatformComponentInfoVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IPlatComponentService extends IService<PlatComponent> {

    List<PlatComponentVo> getList(Long platTypeId, String keyword);

    PlatComponentVo get(@PathVariable Long id);

    long create(@RequestBody PlatComponentCreateRequest request);

    void modify(Long id, PlatComponentModifyRequest request);

    void remove(Long id);

    /**
     * 根据平台类型ID 查询平台类型组件
     * @param id 平台类型 ID
     * @param isEdit 是否编辑过
     * @return 平台组件详情
     */
    List<PlatformComponentInfoVO> selectListByPlatTypeId(Long id,String isEdit);

    /**
     * 获取平台组件以及参数
     * @param platformTypeIdList 平台类型 ID
     * @param isEdit 是否编辑过
     * @return 平台组件以及参数
     */
    Map<Long, List<PlatformComponentInfoVO>> selectMapByPlatTypeId(List<Long> platformTypeIdList,String isEdit);
}
