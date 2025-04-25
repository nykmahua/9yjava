package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.entity.vo.EvtResourceVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IEvtResourceService extends IService<EvtResource> {
    List<String> addEvtResource(MultipartFile[] files, Long currentUserId);

    List<EvtResource> selectEvtResourceVos(EvtResourceVo evtResourceVo);

    void deleteVetByFileIds(List<String> fileIds);
}
