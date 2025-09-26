package com.vire.code.scenario.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.form.ResourceLayerCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerModifyRequest;
import com.vire.code.scenario.common.entity.model.ResourceLayer;
import com.vire.code.scenario.common.entity.vo.ResourceLayerVo;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


public interface IResourceLayerExchangeService {

    void exportLayers(OutputStream os) throws IOException;

    void importLayers(File file) throws IOException;

}
