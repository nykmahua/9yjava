package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EvtReaderUtil {
    public static final Map<String,String> evtFieldMap = new HashMap<>();
    static {
        EvtReaderUtil.evtFieldMap.put(EvtReaderUtil.TARGET_TRUTH,"Target_Truth");
        EvtReaderUtil.evtFieldMap.put(EvtReaderUtil.ORIGINATOR,"Originator");
        EvtReaderUtil.evtFieldMap.put(EvtReaderUtil.TRACK,"Track");
        EvtReaderUtil.evtFieldMap.put(EvtReaderUtil.TRUTH,"Truth");
        EvtReaderUtil.evtFieldMap.put(EvtReaderUtil.ASSIGNEE,"Assignee->");
    }

    //时间内容每行标头关键字
    public static final String  TARGET_TRUTH  ="Target_Truth:";
    public static final String  ORIGINATOR = "Originator:";
    public static final String  TRACK = "Track:";
    public static final String  TRUTH = "Truth:";
    public static final String  ASSIGNEE = "Assignee->";

    public static final String  SPECIAL_FIELD_LLA = "LLA";
    //是否带标头的状态
    public static final String  STATUS= "status" ;
    //首行
    public static final String  STATUS_1 = "1" ;
    //带标头的事件
    public static final String  STATUS_2 = "2" ;
    //不带标头的事件
    public static final String  STATUS_3 = "3" ;

    //事件阅读器的首行 key:value 属性 存储时是 “attribute”：[{key:value}...] 格式。;
    public static final String ATTRIBUTE  ="attribute";
    //事件阅读器的首行 的标头字段，存储时是 “fieldList”：["a","b"....]
    public static final String FIELD_LIST  ="fieldList";


    public static final String VALUE_SEPARATOR  ="||";

    public static String seqNum(int column){
        return "<" + column + ">";
    }

    /**
     *  把当前evt的一次事件中发生的各种状态记录下来，存到事件rowList中
     * @param header 事件的标头
     * @param rows 事件数列表
     * @param evtRowAtom 事件的最小原子单位
     */
    public static void addEvtRow(String header, List<EvtRow> rows, EvtRow evtRowAtom) {
        evtRowAtom.put(EvtReaderUtil.STATUS, EvtReaderUtil.STATUS_3);
        //存在事件标头的单独处理
        if(StringUtils.isEmpty(header)){
            rows.add(evtRowAtom);
        }else {
            EvtRow evtRow = new EvtRow();
            evtRow.put(EvtReaderUtil.STATUS, EvtReaderUtil.STATUS_2);
            evtRow.put(header, evtRowAtom);
            rows.add(evtRow);
        }
    }

    /**
     *  对开启的新的事件的首行进行处理
     * @param line 新事件的首行
     * @param evtObject 事件对象
     */
    public static int headerLinePare(String line, EvtObjectVo evtObject,int column) {
        Pattern pattern = Pattern.compile("(\\w+):\\s+(\\w+)");
        Matcher matcher = pattern.matcher(line);
        StringBuilder buffer = new StringBuilder();
        int firstKeyValueIndex = -1;

        while (matcher.find()) {

            if (firstKeyValueIndex == -1) {
                firstKeyValueIndex = matcher.start();
            }

            if (evtObject.getEvtObjectAttribute() == null) {
                evtObject.setEvtObjectAttribute(new HashMap<>());
            }
            String key = matcher.group(1);
            ++column;
            String value = EvtReaderUtil.seqNum(column)+ matcher.group(2).trim()+ EvtReaderUtil.seqNum(column);
            if(  evtObject.getEvtObjectAttribute().containsKey(key)){
                evtObject.getEvtObjectAttribute().put(key+"_"+column, value);
            }else {
                evtObject.getEvtObjectAttribute().put(key, value);
            }

        }

        if (firstKeyValueIndex != -1) {
            String[] parts = line.split(" ");

            for (int i = 0; i < parts.length; i++) {
                if (buffer.length() + parts[i].length() < firstKeyValueIndex) {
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
                        evtObject.getFieldList().add(EvtReaderUtil.seqNum(column) +parts[i]+EvtReaderUtil.seqNum(column));
                    }
                    buffer.append(parts[i]).append(" ");
                } else {
                    break;
                }
            }
        }
        return column;
    }


    /**
     * 否是事件开始判断
     * @param str 是否是事件开始判断
     * @return true 是 false 否
     */
    public static boolean evtIsStart(String str){
        if(str == null || str.length() < 8){
            return false;
        }
        String prefix = str.substring(0,8);
        //正则表达式，匹配 00:00:00 格式字符串
        String pattern = "^([01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$";
        return prefix.matches(pattern);
    }

    /**
     *  判断是否是LLA特殊行 ，是的话进行处理。
     *
     * @param line 每行的事件
     * @param header 每行事件的头部
     * @param rows 记录当前发生事件的集合
     * @param evtRowAtom 最小不可分的事件行
     * @return 是否是LLA特殊行
     */
    public static int specialFieldLLAHandle(String line, String header, List<EvtRow> rows, EvtRow evtRowAtom,int column) {
        if(line.contains(EvtReaderUtil.SPECIAL_FIELD_LLA)){
            Pattern pattern2 = Pattern.compile("(\\w+)(?=:\\s)(:\\s+((?:(?!\\w+:\\s).)*))");
            Matcher matcher = pattern2.matcher(line);
            while (matcher.find()){
                String key = matcher.group(1);
                String value = matcher.group(2).trim();

                if(value.length() >0 && value.charAt(value.length() -1)=='\\'){
                    value = value.substring(0,value.length()-1);
                }

                if(value.length() >0 && value.startsWith(":")){
                    value = value.substring(1);
                }
                ++column;
                value =  EvtReaderUtil.seqNum(column)+value.trim() +  EvtReaderUtil.seqNum(column);
                if(evtRowAtom.containsKey(key)){
                    evtRowAtom.put(key+"_"+column,value);
                }else {
                    evtRowAtom.put(key,value);
                }
            }
            addEvtRow(header, rows, evtRowAtom);
            return column;
        }
        return column;
    }

}
