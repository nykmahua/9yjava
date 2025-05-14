package com.vire.code.evaluate.init;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.csv.CsvUtil;
import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.evaluate.consts.IndicatorDefault;
import com.vire.code.evaluate.consts.IndicatorInfoType;
import com.vire.code.evaluate.consts.IndicatorLevel;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.evaluatecalc.Formula;
import com.vire.code.evaluate.mapper.DataItemInfoMapper;
import com.vire.code.evaluate.service.IIndicatorInfoService;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/23 18:20
 */
@Slf4j
@Component
public class InitIndicatorTask {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private IIndicatorInfoService indicatorInfoService;

    @Autowired
    private DataItemInfoMapper dataItemInfoMapper;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @EventListener(ApplicationPreparedEvent.class)
    public void init() {
        //使用默认的管理员账户
        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");
        history.setDescription("初始化导入指标25.4.23");
        history.setInstalledBy("system");
        history.setScript("初始化导入指标25.4.23");
        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            try (InputStream inputStream = new ClassPathResource("init/indicator_init.csv").getInputStream()) {
                String string = IoUtil.readUtf8(inputStream);
                List<Map<String, String>> dataList = (List<Map<String, String>>) (List) CsvUtil.getReader().read(string, Map.class);
                //创建数据项itemInfo
                HashMap<String, DataItemInfo> formulaNameMap = new HashMap<>();
                for (Map<String, String> map : dataList) {
                    DataItemInfo itemInfo = new DataItemInfo();
                    itemInfo.setName(map.get("name"));
                    itemInfo.setType(map.get("type"));
                    itemInfo.setItemType(DataItemTypeEnum.valueOf(map.get("itemType")));
                    itemInfo.setUnit(map.get("unit"));
                    itemInfo.setEnglishName(map.get("englishName"));
                    dataItemInfoMapper.insert(itemInfo);
                    formulaNameMap.put(map.get("formulaName"), itemInfo);
                }
                for (Map<String, String> data : dataList) {
                    //仅创建指标项
                    if (data.get("onlyDataItem").equals("true")) {
                        continue;
                    }

                    IndicatorInfoAddForm form = new IndicatorInfoAddForm();
                    form.setIndicatorType(IndicatorInfoType.STATIC);
                    form.setLevel(IndicatorLevel.LEVEL3);
                    form.setName(data.get("name"));
                    form.setDescription(data.get("name"));
                    form.setDataProperties(IndicatorDefault.DEFAULT_PROPERTIES);
                    List<String> variableList = Formula.getVariableList(data.get("formula"));
                    List<Map<String, Object>> dataVariables = variableList.stream().map(name -> {
                        DataItemInfo info = formulaNameMap.get(name);
                        if (info == null) {
                            log.error("找不到数据项:{},公式: {}", name, data.get("formula"));
                            throw new ServiceException("找不到数据项");
                        }
                        HashMap<String, Object> dataVariable = new HashMap<>();
                        dataVariable.putIfAbsent("name", name);
                        dataVariable.put("dataItemId", info.getId());
                        return dataVariable;
                    }).collect(Collectors.toList());
                    form.setDataVariables(dataVariables);
                    form.setFormula(data.get("formula"));
                    indicatorInfoService.addIndicator(form);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

}
