package com.vire.code.evaluate.entity.xml;

import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "result")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"taskName", "record", "indicators", "operators"})
public class IndicatorEvaluationRecordAllExport {
    @XmlElement(name = "任务名称")
    private String taskName;
    @XmlElement(name = "record")
    private IndicatorEvaluationRecordExport record;
    @XmlElementWrapper(name = "indicators")
    @XmlElement(name = "indicator")
    private List<IndicatorInfoExport> indicators;
    @XmlElementWrapper(name = "operators")
    @XmlElement(name = "operator")
    private List<OperatorInfoExport> operators;
}
