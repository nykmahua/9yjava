package com.vire.code.scenario.module.entity.convert.para;


import com.vire.code.scenario.module.entity.aggregation.para.ParaModuleInfoAggregation;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.para.ParaModuleForm;
import com.vire.code.scenario.module.entity.model.ModelMetaInfo;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleInfoAggregationVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.mapstruct.ConvertMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IParaModuleConvert extends ConvertMapper<ParaModule, ParaModuleVo> {

    ParaModule toParaModule(ParaModuleForm form);

    ParaModuleInfoAggregationVo toParaModuleInfoAggregationVo(ParaModuleInfoAggregation paraModuleInfoAggregation);

    ParaModule toEntity(LibraryModelInfoImport libraryModelInfoImport);

    ModelMetaInfo toModelMeta(LibraryModelInfoImport libraryModelInfoImport);

    LibraryModelInfoImport toInfoImport(ModelMetaInfo modelMetaInfo);
}
