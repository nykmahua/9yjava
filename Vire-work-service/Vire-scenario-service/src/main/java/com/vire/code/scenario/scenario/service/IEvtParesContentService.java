package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.entity.vo.EvtPlatVo;
import com.vire.code.scenario.scenario.entity.vo.ReqEvtContentVo;

import java.util.List;

public interface IEvtParesContentService extends IService<EvtParesContent> {
    Page<EvtObjectVo> getEvtContent(ReqEvtContentVo evtContentVo);

    List<EvtPlatVo> getEvtPlatList(ReqEvtContentVo evtContentVo);
}
