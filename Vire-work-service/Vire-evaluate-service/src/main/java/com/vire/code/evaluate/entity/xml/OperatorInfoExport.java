package com.vire.code.evaluate.entity.xml;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 算子信息
 */
@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name", "type", "factors", "formula"})
public class OperatorInfoExport {

    private String name;
    // 基础类型、自定义类型
    private String type;

    // 因子数量
    @XmlElementWrapper(name = "factors")
    @XmlElement(name = "factor")
    private List<FactorInfoExport> factors;

    // 公式
    private String formula;

    @Data
    public static class FactorInfoExport {
        // 因子名称
        private String name;
        // 数据项名称
        private String dataItemName;
    }

    public void from(OperatorInfo operatorInfo, Map<Integer, DataItemInfo> dataItemInfoMap) {
        this.name = operatorInfo.getName();
        String data = operatorInfo.getData();
        JSONObject jsonObject = JSON.parseObject(data);
        this.formula = jsonObject.getString("formula");
        switch (operatorInfo.getType()) {
            case IndicatorInfoType.BASIC:
                this.type = "基础算子";
                String name = jsonObject.get("valuesName").toString();
                FactorInfoExport factorInfoExport = new FactorInfoExport();
                factorInfoExport.setName(name);
                this.factors = Collections.singletonList(factorInfoExport);
                break;
            case IndicatorInfoType.CUSTOM:
                this.type = "自定义算子";
                JSONArray dataVariables = jsonObject.getJSONArray("dataVariables");
                this.factors = new ArrayList<>();
                for (Object object : dataVariables) {
                    FactorInfoExport factorInfoExport1 = new FactorInfoExport();
                    JSONObject tmpJsonObj = (JSONObject) object;
                    factorInfoExport1.setName(tmpJsonObj.getString("name"));
                    factorInfoExport1.setDataItemName(dataItemInfoMap.get(tmpJsonObj.getInteger("dataItemId")).getName());
                    this.factors.add(factorInfoExport1);
                }
                break;
            default:
                this.type = operatorInfo.getType() + "";
                break;
        }
    }
}
