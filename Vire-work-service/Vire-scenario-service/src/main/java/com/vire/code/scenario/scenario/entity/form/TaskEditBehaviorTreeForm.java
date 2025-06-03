package com.vire.code.scenario.scenario.entity.form;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value = "获取平台行为树请求")
@Data
public class TaskEditBehaviorTreeForm {

    @ApiModelProperty(value = "平台名称")
    private String platName;

    @ApiModelProperty(value = "任务名称")
    private String procName;

    @ApiModelProperty(value = "节点列表")
    private List<NodeEdit> nodes;

    @Data
    public static class NodeEdit {
        @ApiModelProperty(value = "节点类型")
        private String nodeType;
        @ApiModelProperty(value = "节点名称")
        private String nodeName;
        @ApiModelProperty(value = "节点参数列表")
        private List<JSONObject> paraList;
    }

//    @Data
//    public static class NodeEditPara {
//        @ApiModelProperty(value = "参数类型")
//        private String type;
//        @ApiModelProperty(value = "参数名称")
//        private String key;
//        @ApiModelProperty(value = "参数值")
//        private String value;
//        @ApiModelProperty(value = "label")
//        private String label;
//    }

}
