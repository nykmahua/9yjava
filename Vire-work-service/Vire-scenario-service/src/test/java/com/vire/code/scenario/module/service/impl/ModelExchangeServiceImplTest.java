package com.vire.code.scenario.module.service.impl;

import com.vire.code.scenario.module.entity.model.ModelType;
import com.vire.code.scenario.module.mapper.ModelMapper;
import com.vire.code.scenario.module.mapper.ModelParamMapper;
import com.vire.code.scenario.module.mapper.ModelTypeMapper;
import com.vire.code.scenario.module.service.IModelExchangeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
class ModelExchangeServiceImplTest {

    @Mock
    ModelTypeMapper modelTypeMapper;

    @Mock
    ModelMapper modelMapper;

    @Mock
    ModelParamMapper modelParamMapper;

    @InjectMocks
    IModelExchangeService modelExchangeService = new ModelExchangeServiceImpl();

    @Test
    void exportComponents() {
    }

    @Test
    void exportPlatformTypes() {
    }

    @Test
    void exportComponentGroups() throws IOException {
        List<ModelType> mockModelTypes = new ArrayList<>();
        ModelType mockModelType = new ModelType();
        mockModelType.setId(1L);
        mockModelType.setName("组件模型");
        mockModelTypes.add(mockModelType);

        Mockito.when(modelTypeMapper.selectList(Mockito.any())).thenReturn(mockModelTypes);

        modelExchangeService.exportComponentGroups(new ByteArrayOutputStream());
    }

}