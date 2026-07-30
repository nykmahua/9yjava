package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.SysEnvSetting;
import com.vire.code.scenario.scenario.entity.vo.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 仿真想定表 服务类
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
public interface ISysEnvSettingService extends IService<SysEnvSetting> {


    SysEnvSetting qury(String scenarioId);

    void addOrUpdate(SysEnvSetting data);
}
