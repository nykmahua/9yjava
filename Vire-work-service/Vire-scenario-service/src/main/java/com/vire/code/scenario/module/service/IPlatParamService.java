package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.PlatParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatParamModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatParam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.PlatParamVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IPlatParamService extends IService<PlatParam> {

    List<PlatParamVo> getList(Long platTypeId, String keyword);

    PlatParamVo get(@PathVariable Long id);

    long create(@RequestBody PlatParamCreateRequest request);

    void modify(Long id, PlatParamModifyRequest request);

    void remove(Long id);

    /**
     * 根据平台类型 ID 查询平台类型参数
     * @param platformTypeIdList 平台类型ID集合
     * @return 平台参数 map;  key : 平台类型 ID； value : 平台参数
     */
    Map<Long,List<PlatParam>> selectMapByPlatTypeId(List<Long> platformTypeIdList);

    /**
     * 查询平台类型参数
     * @param id 平台类型 ID
     * @return 平台类型参数列表
     */
    List<PlatParam> selectListByPlatTypeId(Long id);
}
