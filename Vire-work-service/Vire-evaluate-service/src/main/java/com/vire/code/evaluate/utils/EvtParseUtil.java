package com.vire.code.evaluate.utils;

import com.alibaba.fastjson2.JSONObject;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class EvtParseUtil {

    public static final String SPECIAL_FIELD_LLA = "LLA";
    //是否带标头的状态
    public static final String STATUS = "status";
    //首行
    public static final String STATUS_1 = "1";
    //带标头的事件
    public static final String STATUS_2 = "2";
    //不带标头的事件
    public static final String STATUS_3 = "3";

    //事件阅读器的首行 key:value 属性 存储时是 “attribute”：[{key:value}...] 格式。;
    public static final String ATTRIBUTE = "attribute";
    //事件阅读器的首行 的标头字段，存储时是 “fieldList”：["a","b"....]
    public static final String FIELD_LIST = "fieldList";

    @Data
    public static class EvtObject {
        private String id;
        private String evtId;
        private String evtParesId;
        private String time;
        private String interactor;
        private String platform;
        private String status;
        private List<String> fieldList;
        private LinkedHashMap<String, String> evtObjectAttribute;
        @Getter(AccessLevel.NONE)
        private List<EvtRow> rows;

        public List<EvtRow> getRows() {
            if (this.rows == null) {
                synchronized (this) {
                    if (this.rows == null) {
                        this.rows = new ArrayList<>();
                    }
                }
            }
            return this.rows;
        }

    }


    public static class EvtRow extends JSONObject {

    }


    public static List<EvtObject> parseEvtFile(InputStream inputStream) {
        BufferedReader br = null;
        List<EvtObject> evtObjectList = new ArrayList<>();
        try {
            br = new BufferedReader(new InputStreamReader(inputStream));
            String line = null;

            //正则过滤evt文件，AI 人肉检索的，不做多解释
            String regex = "(?:\\w[\\w_]*:)?(\\w[\\w_]*):\\s*((?:(?!\\s+\\w[\\w_]*:).)+)";  //

            Pattern pattern = Pattern.compile(regex);
            //一次事件是一个对象
            EvtObject evtObject = null;
            //每行是个row 是个 json对象，
            int column = 0;
            while ((line = br.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                //确认是否是事件的开始
                if (evtIsStart(line) && evtObject == null) { //判断是否开启新的事件，如果开启，首个事件不添加到事件list中
                    column = 0;
                    evtObject = new EvtObject();
                    evtObject.setStatus(STATUS_1);
                    column = headerLinePare(line, evtObject, column);
                    continue;
                } else if (evtIsStart(line) && evtObject != null) { // 判断 是否开启新的事件，如果开启新的事件，将上一个事件添加到集合中，创建当前事件
                    column = 0;
                    evtObjectList.add(evtObject);
                    evtObject = new EvtObject();
                    evtObject.setStatus(STATUS_1);
                    column = headerLinePare(line, evtObject, column);
                    continue;
                }

                //对有标头的事件进行解析
                String header = "";

                Pattern patternMark = Pattern.compile("^\\s*([^:\\s]+:)(\\s+)([^:\\s]+:)(\\s+)[^:\\s].*$");
                Matcher matcherMark = patternMark.matcher(line);
                if (matcherMark.find()) {
                    header = matcherMark.group(1);
                    line = line.substring(line.indexOf(header) + header.length());
                    header = header.substring(0, header.length() - 1) + "_" + column;
                }

                if (evtObject == null) {
                    evtObject = new EvtObject();
                }
                //取出事件集合
                List<EvtRow> rows = evtObject.getRows();
                //创建事件的最小记录单元
                EvtRow evtRowAtom = new EvtRow();

                // 对LLA 特殊行进行解析
                int offset = specialFieldLLAHandle(line, header, rows, evtRowAtom, column);
                if (offset > column) {
                    column = offset;
                    continue;
                }

                //对事件进行匹配
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    ++column;
                    String key = matcher.group(1);
                    String value = matcher.group(2);
                    // 事件的value最后一行可能存在 \ ，过滤掉
                    if (value.length() > 0 && value.charAt(value.length() - 1) == '\\') {
                        value = value.substring(0, value.length() - 1);
                    }
                    value = seqNum(column) + value.trim() + seqNum(column);
                    //事件保存
                    if (evtRowAtom.containsKey(key)) {
                        evtRowAtom.put(key + "_" + column, value);
                    } else {
                        evtRowAtom.put(key, value);
                    }
                }

                addEvtRow(header, rows, evtRowAtom);
            }
        } catch (Exception e) {
            log.error("evt文件解析失败，失败原因：{}", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        log.info("解析evt事件文件成功");
        return evtObjectList;
    }


    public static final String VALUE_SEPARATOR = "||";

    public static String seqNum(int column) {
        return "<" + column + ">";
    }

    public static void addEvtRow(String header, List<EvtRow> rows, EvtRow evtRowAtom) {
        evtRowAtom.put(STATUS, STATUS_3);
        //存在事件标头的单独处理
        if (StringUtils.isEmpty(header)) {
            rows.add(evtRowAtom);
        } else {
            EvtRow evtRow = new EvtRow();
            evtRow.put(STATUS, STATUS_2);
            evtRow.put(header, evtRowAtom);
            rows.add(evtRow);
        }
    }

    public static int headerLinePare(String line, EvtObject evtObject, int column) {
        Pattern pattern = Pattern.compile("(\\w+):\\s+(\\w+)");
        Matcher matcher = pattern.matcher(line);
        StringBuilder buffer = new StringBuilder();
        int firstKeyValueIndex = -1;

        while (matcher.find()) {

            if (firstKeyValueIndex == -1) {
                firstKeyValueIndex = matcher.start();
            }

            if (evtObject.getEvtObjectAttribute() == null) {
                evtObject.setEvtObjectAttribute(new LinkedHashMap<>());
            }
            String key = matcher.group(1);
            ++column;
            String value = seqNum(column) + matcher.group(2).trim() + seqNum(column);
            if (evtObject.getEvtObjectAttribute().containsKey(key)) {
                evtObject.getEvtObjectAttribute().put(key + "_" + column, value);
            } else {
                evtObject.getEvtObjectAttribute().put(key, value);
            }

        }

        if (firstKeyValueIndex != -1) {
            String[] parts = line.split(" ");
            for (int i = 0; i < parts.length; i++) {
                if (buffer.length() + parts[i].length() < firstKeyValueIndex) {
                    column = setColumn(evtObject, column, buffer, parts, i);
                } else {
                    break;
                }
            }
        } else {
            String[] parts = line.split(" ");
            for (int i = 0; i < parts.length; i++) {
                column = setColumn(evtObject, column, buffer, parts, i);
            }
        }
        return column;
    }

    private static int setColumn(EvtObject evtObject, int column, StringBuilder buffer, String[] parts, int i) {
        switch (i) {
            case 0:
                evtObject.setTime(parts[i]);
                break;
            case 1:
                evtObject.setPlatform(parts[i]);
                break;
            case 2:
                evtObject.setInteractor(parts[i]);
                break;
        }
        if (i > 2) {
            if (evtObject.getFieldList() == null) {
                evtObject.setFieldList(new ArrayList<>());
            }
            ++column;
            evtObject.getFieldList().add(seqNum(column) + parts[i] + seqNum(column));
        }
        buffer.append(parts[i]).append(" ");
        return column;
    }

    public static boolean evtIsStart(String str) {
        if (str == null || str.length() < 8) {
            return false;
        }
        String prefix = str.substring(0, 8);
        //正则表达式，匹配 00:00:00 格式字符串
        String pattern = "^([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$";
        String patternStr = "^\\s*(\\s|\\d)\\d*\\.\\d{5}.*$";
        Pattern pattern2 = Pattern.compile(patternStr);
        Matcher matcher = pattern2.matcher(str);
        boolean matches = matcher.matches();
        return prefix.matches(pattern) || matches;
    }


    public static int specialFieldLLAHandle(String line, String header, List<EvtRow> rows, EvtRow evtRowAtom, int column) {
        if (line.contains(SPECIAL_FIELD_LLA)) {
            Pattern pattern2 = Pattern.compile("(\\w+)(?=:\\s)(:\\s+((?:(?!\\w+:\\s).)*))");
            Matcher matcher = pattern2.matcher(line);
            while (matcher.find()) {
                String key = matcher.group(1);
                String value = matcher.group(2).trim();

                if (value.length() > 0 && value.charAt(value.length() - 1) == '\\') {
                    value = value.substring(0, value.length() - 1);
                }

                if (value.length() > 0 && value.startsWith(":")) {
                    value = value.substring(1);
                }
                ++column;
                value = seqNum(column) + value.trim() + seqNum(column);
                if (evtRowAtom.containsKey(key)) {
                    evtRowAtom.put(key + "_" + column, value);
                } else {
                    evtRowAtom.put(key, value);
                }
            }
            addEvtRow(header, rows, evtRowAtom);
            return column;
        }
        return column;
    }

    private static final Pattern pattern = Pattern.compile("<\\d*?>(.*?)<\\d*?>");

    public static String getContent(String str) {
        Matcher m = pattern.matcher(str);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }

    public static double convertTimeToSeconds(String time) {
        String[] timeParts = StringUtils.split(time, ".");
        String hmsPart = null;
        String millPart = null;

        double hours = 0;
        double minutes = 0;
        double seconds = 0;

        if (timeParts.length > 0) {
            hmsPart = timeParts[0];
        }
        if (timeParts.length > 1) {
            millPart = timeParts[1];
        }

        if (StringUtils.isNotBlank(hmsPart)) {
            String[] hmsParts = StringUtils.split(hmsPart, ":");
            if (hmsParts.length > 0) {
                hours = Double.parseDouble(hmsParts[0]);
            }
            if (hmsParts.length > 1) {
                minutes = Double.parseDouble(hmsParts[1]);
            }
            if (hmsParts.length > 2) {
                seconds = Double.parseDouble(hmsParts[2]);
            }
        }

        if (StringUtils.isNotBlank(millPart)) {
            seconds += Double.parseDouble(millPart);
        }

        return hours * 3600 + minutes * 60 + seconds;
    }
}
