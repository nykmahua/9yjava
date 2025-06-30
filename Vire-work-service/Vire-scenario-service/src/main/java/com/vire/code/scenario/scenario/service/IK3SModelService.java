package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.module.entity.dto.BehaviorAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.BehaviorModelDTO;
import com.vire.code.scenario.module.entity.dto.NavigationAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.NavigationModelDTO;
import com.vire.code.scenario.module.entity.vo.BehaviorModelVo;
import com.vire.code.scenario.module.entity.vo.ModelUpdateVo;
import com.vire.code.scenario.module.entity.vo.NavigationModelVo;
import com.vire.code.scenario.scenario.entity.dto.K3SBehaviorModelDTO;
import com.vire.code.scenario.scenario.entity.dto.K3SNavigationModelDTO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IK3SModelService {

    void addBehaviorModel(String behaviorGroupName);

    List<K3SBehaviorModelDTO> listBehaviorModel();

    void addNavigationModel(String navigationGroupName);

    List<K3SNavigationModelDTO> listNavigationModel();

    BehaviorModelDTO saveBehTxt(String txtJson, String fileName, BehaviorModelVo vo);

    NavigationModelDTO saveNavTxt(String txtJson, String fileName, NavigationModelVo vo);

    void behTxtAnalysis(BehaviorAnalysisDTO dto, HttpServletResponse response);

    void navTxtAnalysis(NavigationAnalysisDTO dto, HttpServletResponse response);

    void deleteBehaviorModel(String id);

    void deleteNavigationModel(String id);

    void updateBehaviorModel(ModelUpdateVo vo);

    void updateNavigationModel(ModelUpdateVo vo);
}
