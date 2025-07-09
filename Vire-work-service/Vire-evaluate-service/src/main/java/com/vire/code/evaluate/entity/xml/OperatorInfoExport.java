package com.vire.code.evaluate.entity.xml;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import lombok.Data;

import javax.xml.bind.annotation.*;
import java.util.*;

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

    public OperatorInfo to(Map<String, Integer> dataItemNameMap) {
        OperatorInfo operatorInfo = new OperatorInfo();
        operatorInfo.setName(this.name);
        if (StringUtils.isEmpty(this.type)) {
            throw new ServiceException("算子的类型不能为空，可选范围值[自定义算子, 基础算子]");
        }
        int targetType;
        switch (this.type) {
            case "自定义算子":
                targetType = IndicatorInfoType.CUSTOM;
                break;
            case "基础算子":
                targetType = IndicatorInfoType.BASIC;
                break;
            default:
                throw new ServiceException("无法识别算子的类型，可填值范围[自定义算子, 基础算子]");
        }
        operatorInfo.setType(targetType);

        List<FactorInfoExport> factors = this.factors;
        if (CollectionUtil.isEmpty(factors)) {
            throw new ServiceException("算子的因子不能为空");
        }
        Map<String, Object> dataMap = new HashMap<>();
        String valueNames = null;
        List<Map<String, Object>> dataVariables = new ArrayList<>();
        for (FactorInfoExport export : factors) {
            String dataItemName = export.getDataItemName();
            if (StringUtils.isEmpty(dataItemName)) {
                valueNames = export.getName();
            } else {
                Map<String, Object> tmp = new HashMap<>();
                tmp.put("name", export.getName());
                Integer dataItemId = dataItemNameMap.get(dataItemName);
                if (Objects.isNull(dataItemId)) {
                    throw new ServiceException("未找到算子中包含的数据项, " + dataItemName);
                }
                tmp.put("dataItemId", dataItemId);
                dataVariables.add(tmp);
            }
        }
        if (StringUtils.isNotEmpty(valueNames)) {
            dataMap.put("valuesName", dataVariables);
        } else {
            dataMap.put("dataVariables", dataVariables);
        }
        if (StringUtils.isEmpty(this.formula)) {
            throw new ServiceException("算子的公式为空, " + this.name);
        }
        dataMap.put("formula", this.formula);
        operatorInfo.setData(JSON.toJSONString(dataVariables));
        return operatorInfo;
    }
}
