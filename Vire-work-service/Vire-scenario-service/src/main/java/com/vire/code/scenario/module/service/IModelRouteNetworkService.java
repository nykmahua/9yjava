package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelRouteNetwork;
import com.vire.code.scenario.module.entity.vo.ModelRouteNetworkVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * <p>
 * 路网数据 服务类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-07-22 09:43:41
 */
public interface IModelRouteNetworkService extends IService<ModelRouteNetwork> {


    List<ModelRouteNetworkVo> getAll(String searchString);

    ModelRouteNetworkVo get(@PathVariable Long id);

    void create(@RequestBody ModelRouteNetworkCreateRequest request);

    void modify(Long id, ModelRouteNetworkModifyRequest request);

    void remove(Long id);

}
