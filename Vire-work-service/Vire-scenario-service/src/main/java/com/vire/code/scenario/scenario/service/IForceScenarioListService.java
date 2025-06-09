package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.dto.ForcePlatformQueryDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListCopyDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListReqDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Set;

public interface IForceScenarioListService {

    void saveForceScenario(ForceScenarioListDTO addDTO);

    Long updateForceScenario(ForceScenarioListDTO updateDTO);

    void importExcelScenario(MultipartFile file, String scenarioId, String scenarioEditId);

    void exportExcelScenario(HttpServletResponse response, String scenarioEditId, ForceScenarioListReqDTO reqDTO);

    void copyScenario(ForceScenarioListCopyDTO copyDTO);

    /**
     * 查询部署兵力编成列表
     *
     * @param scenarioEditId
     * @param scenarioId
     * @return
     */
    List<ForcePlatformQueryDTO> listForcePlat(String scenarioEditId, String scenarioId, String forceName, String formation);

    /**
     * 删除
     *
     * @param forceId
     * @param scenarioId
     * @param forceName
     * @param scenarioEditId
     * @return
     */
    Set<Long> delForcePlat(Long forceId, String forceName, String scenarioId, String scenarioEditId);


}
