package com.vire.code.evaluate.entity.xml;

import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.List;

/**
 * 指标体系导出
 */
@XmlRootElement(name = "result")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class IndicatorSystemExport {
    @XmlElement(name = "体系名称")
    private String name;
    private String description;
    @XmlElement(name = "record")
    private IndicatorSystemNodeExport record;
    @XmlElementWrapper(name = "indicators")
    @XmlElement(name = "indicator")
    private List<IndicatorInfoExport> indicators;
    @XmlElementWrapper(name = "operators")
    @XmlElement(name = "operator")
    private List<OperatorInfoExport> operators;
}
