package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatType;
import com.vire.code.scenario.module.entity.vo.PlatTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.entity.vo.PlatformTypeManageInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeVO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface IPlatTypeService extends IService<PlatType> {

    List<PlatTypeVo> getList(String categoryLevel1, String categoryLevel2, String keyword);

    List<String> getAllSides();

    List<PlatTypeTreeVo> getTree(String side, String keyword);

    PlatTypeVo get(Long id, boolean withTemplate);

    Long getIdByName(String name);

    long create(@RequestBody PlatTypeCreateRequest request);

    @Transactional(rollbackFor = Exception.class)
    long createFromTemplate(PlatTypeCreateFromTplRequest request);

    void modify(Long id, PlatTypeModifyRequest request);

    void remove(Long id);

    /**
     * 获取平台类型列表
     * @param name 名称筛选
     * @return 平台类型列表
     */
    List<PlatformTypeVO> getPlatformTypeList(String name);

    /**
     * 根据平台类型获取平台类型详情
     * @param id 平台类型 ID
     * @return 类型详情
     */
    PlatformTypeInfoVO getPlatformTypeInfo(Long id);

    /**
     * 查询平台类型数据
     * @return 平台类型集合
     */
    List<PlatType> selectListNotTemplate();

    /**
     * 获取平台类型管理信息
     * @param id 平台类型 ID
     * @return 平台类型管理信息
     */
    PlatformTypeManageInfoVO getPlatformTypeManageInfo(Long id);

    /**
     * 获取平台类型以及父类型
     * @param id 平台类型 ID
     * @return 平台类型数据
     */
    List<PlatformTypeVO> getPlatformTypeParent(Long id,String isSelf);
}
