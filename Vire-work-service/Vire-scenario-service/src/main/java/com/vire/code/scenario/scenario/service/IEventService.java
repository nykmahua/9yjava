package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;

import java.io.IOException;
import java.util.List;

public interface IEventService {
    List<EvtObjectVo> readEvtFromByFileId(String FileId) throws IOException;
}
