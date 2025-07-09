package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.module.Listener.EvtFileParesEventListener;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReviewReportGenerator {

    public static final String[] WEAPON_EVENTS = new String[]{"WEAPON_FIRED", "WEAPON_HIT", "WEAPON_MISSED"};

    public static final String[] ALL_EVENTS = ArrayUtils.addAll(WEAPON_EVENTS);

    @Data
    public static class Event {
        @ApiModelProperty(value = "名称")
        private String name;
        @ApiModelProperty(value = "数量")
        private int count;
    }

    @Data
    public static class Combat {
        @ApiModelProperty(value = "时间(s)")
        private double startTimeSecs;
        @ApiModelProperty(value = "结束时间(s)")
        private double endTimeSecs;
        @ApiModelProperty(value = "攻击者")
        private String attacker;
        @ApiModelProperty(value = "目标")
        private String hitTarget;
        @ApiModelProperty(value = "预定目标")
        private String target;
        @ApiModelProperty(value = "武器")
        private String weapon;
        @ApiModelProperty(value = "轨道ID")
        private String trackId;
        @ApiModelProperty(value = "失准距离(m)")
        private double missDistance;
        @ApiModelProperty(value = "结果")
        private String result;
    }

    @Data
    public static class ReviewReport {
        @ApiModelProperty(value = "交战统计")
        private List<Combat> combats = new ArrayList<>();
        @ApiModelProperty(value = "事件统计")
        private List<Event> events = new ArrayList<>();
    }

    public static ReviewReport generateReportData(InputStream is) {
        EvtFileParesEventListener ev = new EvtFileParesEventListener();
        List<EvtObjectVo> events = ev.paresEvtFile(is, "");

        ReviewReport report = new ReviewReport();

        Map<String, Combat> combatMap = new LinkedHashMap<>();
        Map<String, Integer> eventCounter = new HashMap<>();

        events.forEach(e -> {
            String eventName = e.getPlatform();
            Integer count = eventCounter.get(eventName);
            if (count == null) {
                count = 0;
            }
            count++;
            eventCounter.put(eventName, count);
        });

        eventCounter.forEach((k, v) -> {
            Event event = new Event();
            event.setName(k);
            event.setCount(v);
            report.events.add(event);
        });

        report.events.sort((o1, o2) -> {
            if (o1.getCount() > o2.getCount()) {
                return -1;
            } else if (o1.getCount() < o2.getCount()) {
                return 1;
            }
            return 0;
        });

        events.stream().filter(e -> StringUtils.equalsAnyIgnoreCase(e.getPlatform(), ALL_EVENTS)).forEach(e -> {
            if (StringUtils.equalsAnyIgnoreCase(e.getPlatform(), WEAPON_EVENTS)) {
                handleCombatEvent(e, combatMap);
            }
        });

        combatMap.forEach((k, v) -> report.combats.add(v));

        return report;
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

    private static void handleCombatEvent(EvtObjectVo e, Map<String, Combat> combatMap) {
        String eventName = e.getPlatform();
        String time = e.getTime();
        String attacker = e.getInteractor();
        String target = "";
        String weapon = "";
        double missDistance = 0;
        List<EvtRow> rows = e.getRows();
        List<String> fieldList = e.getFieldList();
        if (fieldList != null) {
            target = getContent(fieldList.get(0));
            weapon = getContent(fieldList.get(1));
        }

        String key = attacker + "->" + target + "@" + weapon;
        Combat comat = combatMap.get(key);
        if (comat == null) {
            comat = new Combat();
        }

        if (StringUtils.equalsAnyIgnoreCase(eventName, "WEAPON_FIRED")) {
            comat.setStartTimeSecs(convertTimeToSeconds(time));
            comat.setAttacker(attacker);
            comat.setTarget(target);
            comat.setWeapon(weapon);
            for (EvtRow row : rows) {
                if (row.containsKey("Target_Track")) {
                    String targetTrack = row.getString("Target_Track");
                    comat.setTrackId(getContent(targetTrack));
                    break;
                }
            }
        } else if (StringUtils.equalsAnyIgnoreCase(eventName, "WEAPON_HIT")) {
            comat.setResult("命中目标");
            comat.setHitTarget(target);
            comat.setEndTimeSecs(convertTimeToSeconds(time));
        } else if (StringUtils.equalsAnyIgnoreCase(eventName, "WEAPON_MISSED")) {
            comat.setHitTarget(target);
            comat.setEndTimeSecs(convertTimeToSeconds(time));

            EvtRow missDistanceRow = rows.get(6);
            if (missDistanceRow != null) {
                String missDistanceStr = missDistanceRow.getString("Miss_Distance");
                missDistanceStr = getContent(missDistanceStr);
                String[] missDistanceStrList = StringUtils.split(missDistanceStr, " ");
                if (missDistanceStrList.length > 0) {
                    missDistance = Double.parseDouble(missDistanceStrList[0]);
                }
            }

            if (missDistance < 1) {
                comat.setResult("命中目标");
            } else {
                comat.setResult("空中爆炸，波及到目标");
            }

            comat.setMissDistance(missDistance);
        }

        combatMap.put(key, comat);
    }
}
