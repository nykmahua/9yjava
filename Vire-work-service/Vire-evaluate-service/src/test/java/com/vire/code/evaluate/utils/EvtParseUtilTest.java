package com.vire.code.evaluate.utils;

import com.alibaba.fastjson2.JSONObject;
import com.vire.code.evaluate.entity.vo.EvaluateDataVo;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

class EvtParseUtilTest {

    private static final String[] WEAPON_EVENTS = new String[]{"WEAPON_FIRED", "WEAPON_HIT", "WEAPON_MISSED"};

    private static final Pattern TARGET_KEY_PATTERN = Pattern.compile("Target_\\d*?");

    @Test
    void parseEvtFile() {
        InputStream testFileIs = getClass().getClassLoader().getResourceAsStream("timeline_demo.evt");
        List<EvtParseUtil.EvtObject> events = EvtParseUtil.parseEvtFile(testFileIs);

        List<EvaluateDataVo> evaluateData = new ArrayList<>();
        events.stream().filter(e -> StringUtils.equalsAnyIgnoreCase(e.getPlatform(), WEAPON_EVENTS)).forEach(e -> {
            List<EvtParseUtil.EvtRow> rows = e.getRows();

            if (StringUtils.equalsAnyIgnoreCase(e.getPlatform(), "WEAPON_MISSED")) {
                EvtParseUtil.EvtRow missDistanceRow = rows.get(6);
                if (missDistanceRow != null) {
                    String missDistanceStr = EvtParseUtil.getContent(missDistanceRow.getString("Miss_Distance"));
                    String[] missDistanceStrList = StringUtils.split(missDistanceStr, " ");
                    if (missDistanceStrList.length > 0) {
                        double missDistance = Double.parseDouble(missDistanceStrList[0]);
                        EvaluateDataVo headingData = new EvaluateDataVo();
                        headingData.setName("失准距离(m)");
                        headingData.setValue(Double.toString(missDistance));
                        headingData.setTime(Double.toString(EvtParseUtil.convertTimeToSeconds(e.getTime())));
                        evaluateData.add(headingData);
                    }
                }
            }


            for (EvtParseUtil.EvtRow row : rows) {
                for (String key : row.keySet()) {
                    if (TARGET_KEY_PATTERN.matcher(key).matches()) {
                        JSONObject target = row.getJSONObject(key);
                        String heading = EvtParseUtil.getContent(target.getString("Heading"));
                        heading = StringUtils.split(heading, " ")[0];
                        EvaluateDataVo headingData = new EvaluateDataVo();
                        headingData.setName("航向(deg)");
                        headingData.setValue(heading);
                        headingData.setTime(Double.toString(EvtParseUtil.convertTimeToSeconds(e.getTime())));
                        evaluateData.add(headingData);
                    }
                }

            }
        });

        System.out.println(evaluateData);
    }

}