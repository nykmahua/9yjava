package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeCreateRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeModifyRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeSwitchRequest;
import com.vire.code.scenario.module.entity.model.LoadoutScheme;
import com.vire.code.scenario.module.entity.vo.LoadoutSchemeVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 挂载方案服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-12-10 14:18:37
 */
public interface ILoadoutSchemeService extends IService<LoadoutScheme> {

    List<LoadoutSchemeVo> getList(long libraryId, String platformType);

    LoadoutSchemeVo getById(Long id);

    Long create(LoadoutSchemeCreateRequest request);

    Long createDefault(String platformType, String scriptPath, String modelLibraryDir, Long libraryId);

    void modify(Long id, LoadoutSchemeModifyRequest request);

    void switchScheme(LoadoutSchemeSwitchRequest request);

    void remove(Long id);

}