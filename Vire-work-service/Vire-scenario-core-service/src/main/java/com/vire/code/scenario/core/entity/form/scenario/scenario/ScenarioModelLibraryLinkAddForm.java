package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "想定关联模型库保存数据")
public class ScenarioModelLibraryLinkAddForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "关联模型库信息")
    private List<ModelLibraryLink> modelLibraryLinkList;


    @Data
    public static class ModelLibraryLink {

        @ApiModelProperty(value = "模型库ID")
        private Long modelLibraryId;

        @ApiModelProperty(value = "模型库版本ID")
        private Long versionId;

    }

}
