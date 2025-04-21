package com.vire.code.scenario.module.controller;


import cn.hutool.core.bean.BeanUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.ParaModuleJsonVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.service.IParaModuleJsonService;
import com.vire.code.scenario.module.service.IParaModuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@RestController
@Api(value = "模型详细信息", tags = "模型详细信息")
@RequestMapping("/para-module-json")
public class ParaModuleJsonController {

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private IParaModuleService paraModuleService;

    @ApiOperation(value = "根据模型ID获取模型信息")
    @GetMapping("/getInfo/{moduleId}")
    public Result<ParaModuleJsonVo> getInfo(@PathVariable Long moduleId) {
        ParaModule paraModule = paraModuleService.checkParaModule(moduleId);
        if (Objects.isNull(paraModule)) {
            throw new ServiceException("模型已删除, 请刷新页面后尝试");
        }

        // 实时数据查询
        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(moduleId);
        ParaModuleJsonVo vo = BeanUtil.copyProperties(moduleJson, ParaModuleJsonVo.class);

        // 填充基本信息
        List<ParaModule> paraModuleList = new ArrayList<>();
        paraModuleList.add(paraModule);
        List<ParaModuleVo> paraModuleVos = paraModuleService.fillInfo(paraModuleList);
        vo.setBaseInfo(paraModuleVos.get(0));

        paraModuleService.dealDisplay(vo, paraModule.getLibraryId());
        return Result.success(vo);
    }

}

