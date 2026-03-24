package com.vire.code.scenario.scenario.utils;

import com.aspose.words.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.Listener.EvtFileParesEventListener;
import com.vire.code.scenario.scenario.entity.pojo.EvtRow;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReviewReportGenerator {

    private static final String[] WEAPON_EVENTS = new String[]{"WEAPON_FIRED", "WEAPON_TERMINATED"};

    private static final String[] ALL_EVENTS = ArrayUtils.addAll(WEAPON_EVENTS);

    private static final DecimalFormat METER_FORMATTER = new DecimalFormat("#0.00");

    public static final int REPORT_TYPE_COMBAT = 1;

    public static final int REPORT_TYPE_EVENT = 2;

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
        private Double startTimeSecs;
        @ApiModelProperty(value = "结束时间(s)")
        private Double endTimeSecs;
        @ApiModelProperty(value = "攻击者")
        private String attacker;
        @ApiModelProperty(value = "命中目标")
        private String target;
        @ApiModelProperty(value = "预定目标")
        private String intendedTarget;
        @ApiModelProperty(value = "武器")
        private String weapon;
        @ApiModelProperty(value = "轨道ID")
        private String trackId;
        @ApiModelProperty(value = "失准距离(m)")
        private Double missDistance;
        @ApiModelProperty(value = "结果")
        private String result;
        @ApiModelProperty(value = "额外结果数据")
        private String extResult;
    }

    @Data
    public static class ReviewReport {
        @ApiModelProperty(value = "交战统计")
        private List<Combat> combats = new ArrayList<>();
        @ApiModelProperty(value = "事件统计")
        private List<Event> events = new ArrayList<>();
    }


    public static void generateReport(InputStream is, OutputStream os, String reportName, String format, int type) throws Exception {
        if (StringUtils.isBlank(reportName)) {
            reportName = "复盘报告";
        }
        ReviewReport report = generateReportData(is);

        Document document = new Document();
        DocumentBuilder builder = new DocumentBuilder(document);
        builder.getPageSetup().setPaperSize(PaperSize.A4);
        builder.getPageSetup().setOrientation(Orientation.PORTRAIT);
        builder.getPageSetup().setLeftMargin(42);
        builder.getPageSetup().setRightMargin(42);
        builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);

        builder.getParagraphFormat().setStyle(document.getStyles().get("Title"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(18);
        builder.write(reportName);
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();


        com.aspose.words.List list = document.getLists().add(ListTemplate.NUMBER_DEFAULT);
        ListLevel level0 = list.getListLevels().get(0);
        level0.setNumberStyle(NumberStyle.SIMP_CHIN_NUM_1);
        level0.setNumberFormat("\u0000、");
        level0.setTrailingCharacter(ListTrailingCharacter.NOTHING);
        level0.setTextPosition(document.getFirstSection().getPageSetup().getLeftMargin() - builder.getParagraphFormat().getFirstLineIndent());
        level0.setTabPosition(level0.getTextPosition());

        builder.getListFormat().setList(list);
        builder.getListFormat().setListLevelNumber(0);

        if (type == REPORT_TYPE_COMBAT) {
            writeCombatTable(report.getCombats(), document, builder, list);
            writeCombatChart(report.getCombats(), document, builder, list);
        } else if (type == REPORT_TYPE_EVENT) {
            writeEventTable(report.getEvents(), document, builder, list);
            writeEventChart(report.getEvents(), document, builder, list);
        } else {
            throw new ServiceException("未知的复盘报告类型");
        }

        if (StringUtils.equalsAnyIgnoreCase(format, "docx")) {
            document.save(os, SaveFormat.DOCX);
        } else if (StringUtils.equalsAnyIgnoreCase(format, "pdf")) {
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_17);
            document.save(os, pdfSaveOptions);
        }
    }

    public static void writeCombatTable(List<Combat> combats, Document document, DocumentBuilder builder, com.aspose.words.List list) throws Exception {
        if (CollectionUtils.isEmpty(combats)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.getListFormat().setList(list);
        builder.write("交战统计表");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Table table = builder.startTable();

        builder.getRowFormat().setHeightRule(HeightRule.AUTO);
        builder.getCellFormat().setVerticalAlignment(TableAlignment.CENTER);
        builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);

        builder.insertCell();
        builder.getCellFormat().setWidth(50);

        table.autoFit(AutoFitBehavior.FIXED_COLUMN_WIDTHS);
        table.setAlignment(TableAlignment.CENTER);
        table.setTitle("交战统计表");

        builder.write("时间(s)");

        builder.insertCell();
        builder.getCellFormat().setWidth(80);
        builder.write("结束时间(s)");

        builder.insertCell();
        builder.getCellFormat().setWidth(80);
        builder.write("攻击者");

        builder.insertCell();
        builder.write("目标");

        builder.insertCell();
        builder.write("武器");

        builder.insertCell();
        builder.getCellFormat().setWidth(50);
        builder.write("失准距离(m)");

        builder.insertCell();
        builder.write("结果");

        builder.endRow();

        for (Combat combat : combats) {
            builder.insertCell();
            builder.getCellFormat().setWidth(50);
            builder.write(Double.toString(combat.getStartTimeSecs()));

            builder.insertCell();
            builder.getCellFormat().setWidth(80);
            builder.write(Double.toString(combat.getEndTimeSecs()));

            builder.insertCell();
            builder.getCellFormat().setWidth(80);
            builder.write(ensureNotNull(combat.getAttacker()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getTarget()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getWeapon()));

            builder.insertCell();
            builder.getCellFormat().setWidth(80);
            builder.write(METER_FORMATTER.format(combat.getMissDistance()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getResult()));

            builder.endRow();
        }

        builder.endTable();
        builder.getParagraphFormat().clearFormatting();
    }

    private static void writeCombatChart(List<Combat> combats, Document document, DocumentBuilder builder, com.aspose.words.List list) throws Exception {
        if (CollectionUtils.isEmpty(combats)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.getListFormat().setList(list);
        builder.write("交战统计图");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Shape shape = builder.insertChart(ChartType.PIE, 400, 300);
        shape.setStroked(false);
        shape.setWrapType(WrapType.SQUARE);
        shape.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);
        shape.setHorizontalAlignment(HorizontalAlignment.CENTER);

        Chart chart = shape.getChart();
        chart.getSeries().clear();

        ChartLegend legend = chart.getLegend();
        legend.setPosition(LegendPosition.RIGHT);

        Map<String, Integer> counter = new HashMap<>();
        for (Combat combat : combats) {
            String result = combat.getResult();
            if (result == null) {
                result = "其他";
            }
            int count = counter.getOrDefault(result, 0);
            count++;
            counter.put(result, count);
        }

        String[] categories = new String[counter.size()];
        double[] values = new double[counter.size()];

        int idx = 0;
        for (Map.Entry<String, Integer> entrySet : counter.entrySet()) {
            categories[idx] = entrySet.getKey();
            values[idx] = entrySet.getValue().doubleValue();
            idx++;
        }

        ChartSeries chartSeries = chart.getSeries().add("交战统计图", categories, values);

        ChartDataLabelCollection labels = chartSeries.getDataLabels();
        labels.setShowPercentage(true);
        labels.setShowCategoryName(true);
    }

    private static void writeEventTable(List<Event> events, Document document, DocumentBuilder builder, com.aspose.words.List list) throws Exception {
        if (CollectionUtils.isEmpty(events)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.getListFormat().setList(list);
        builder.write("事件统计表");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Table table = builder.startTable();

        builder.getCellFormat().setVerticalAlignment(TableAlignment.CENTER);
        builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);
        builder.insertCell();

        table.setTitle("事件统计表");

        builder.write("事件名称");

        builder.insertCell();
        builder.write("事件数量");

        builder.endRow();

        for (Event event : events) {
            builder.insertCell();
            builder.getCellFormat().setWrapText(true);
            builder.write(ensureNotNull(event.getName()));

            builder.insertCell();
            builder.getCellFormat().setWrapText(true);
            builder.write(Integer.toString(event.getCount()));

            builder.endRow();
        }


        builder.endTable();
        builder.getParagraphFormat().clearFormatting();
    }

    private static void writeEventChart(List<Event> events, Document document, DocumentBuilder builder, com.aspose.words.List list) throws Exception {
        if (CollectionUtils.isEmpty(events)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.getListFormat().setList(list);
        builder.write("事件统计图");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Shape shape = builder.insertChart(ChartType.PIE, 400, 300);
        shape.setStroked(false);
        shape.setWrapType(WrapType.SQUARE);
        shape.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);
        shape.setHorizontalAlignment(HorizontalAlignment.CENTER);

        Chart chart = shape.getChart();
        chart.getSeries().clear();

        ChartLegend legend = chart.getLegend();
        legend.setPosition(LegendPosition.RIGHT);


        String[] categories = new String[events.size()];
        double[] values = new double[events.size()];
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            categories[i] = event.getName();
            values[i] = event.getCount();
        }

        ChartSeries chartSeries = chart.getSeries().add("事件统计图", categories, values);

        ChartDataLabelCollection labels = chartSeries.getDataLabels();
        labels.setShowPercentage(true);
        labels.setShowCategoryName(false);
    }

    private static String ensureNotNull(String str) {
        return str == null ? "" : str;
    }

    public static ReviewReport generateReportData(InputStream is) {
        EvtFileParesEventListener ev = new EvtFileParesEventListener();
        List<EvtObjectVo> events;
        if (is != null) {
            events = ev.paresEvtFile(is, "");
        } else {
            events = new ArrayList<>();
        }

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

    public static List<Combat> generateCombatsData(InputStream is) {
        EvtFileParesEventListener ev = new EvtFileParesEventListener();
        List<EvtObjectVo> events = ev.paresEvtFile(is, "", ALL_EVENTS);

        Map<String, Combat> combatMap = new LinkedHashMap<>();
        events.forEach(e -> handleCombatEvent(e, combatMap));

        List<Combat> combats = new ArrayList<>();
        combatMap.forEach((s, combat) -> combats.add(combat));

        return combats;
    }

    private static final Pattern pattern = Pattern.compile("<\\d*?>(.*?)<\\d*?>");

    public static String getContent(String str) {
        Matcher m = pattern.matcher(str);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }

    // TODO: 时间会有可能是时分秒吗？
    public static double convertTimeToSeconds(String time) {
        if (!StringUtils.contains(time, ":")) {
            return Double.parseDouble(time);
        }

        double hours = 0;
        double minutes = 0;
        double seconds = 0;

        String[] hmsParts = StringUtils.split(time, ":");
        if (hmsParts.length > 0) {
            hours = Double.parseDouble(hmsParts[0]);
        }
        if (hmsParts.length > 1) {
            minutes = Double.parseDouble(hmsParts[1]);
        }
        if (hmsParts.length > 2) {
            seconds = Double.parseDouble(hmsParts[2]);
        }

        return hours * 3600 + minutes * 60 + seconds;
    }

    private static void handleCombatEvent(EvtObjectVo e, Map<String, Combat> combatMap) {
        String eventName = e.getPlatform();
        String time = e.getTime();
        String attacker = e.getInteractor();
        String target = "";
        String weapon = "";
        List<EvtRow> rows = e.getRows();
        List<String> fieldList = e.getFieldList();
        if (fieldList != null) {
            target = getContent(fieldList.get(0));
            weapon = getContent(fieldList.get(1));
        }

        String key = attacker + "->" + target + "@" + weapon;
        Combat combat = combatMap.get(key);
        if (combat == null) {
            combat = new Combat();
            combatMap.put(key, combat);
        }

        if (StringUtils.equalsAnyIgnoreCase(eventName, "WEAPON_FIRED")) {
            combat.setStartTimeSecs(convertTimeToSeconds(time));
            combat.setAttacker(attacker);
            combat.setTarget(target);
            combat.setWeapon(weapon);

            for (EvtRow row : rows) {
                for (String rowKey : row.keySet()) {
                    if (rowKey.equals("Target_Track")) {
                        String targetTrack = row.getString(rowKey);
                        combat.setTrackId(getContent(targetTrack));
                    } else if (rowKey.contains("Target_Truth")) {
                        String name = row.getString(rowKey);
                        combat.setIntendedTarget(getContent(name));
                    }
                }
            }
        } else if (StringUtils.equalsAnyIgnoreCase(eventName, "WEAPON_TERMINATED")) {
            combat.setEndTimeSecs(convertTimeToSeconds(time));

            for (EvtRow row : rows) {
                if (row.containsKey("Result")) {
                    String resultStr = row.getString("Result");
                    resultStr = getContent(resultStr);
                    switch (resultStr) {
                        case "MISSED":
                            resultStr = "未命中";
                            break;
                        case "DAMAGED":
                            resultStr = "受损";
                            break;
                        case "KILLED":
                            resultStr = "击杀";
                            break;
                        default:
                            resultStr = "未知";
                    }
                    combat.setResult(resultStr);
                } else if (row.containsKey("Extended_Result")) {
                    String extendedResultStr = row.getString("Extended_Result");
                    combat.setExtResult(getContent(extendedResultStr));
                } else if (row.containsKey("Miss_Distance")) {
                    String missDistanceStr = row.getString("Miss_Distance");
                    missDistanceStr = getContent(missDistanceStr);
                    String[] missDistanceStrList = StringUtils.split(missDistanceStr, " ");
                    if (missDistanceStrList.length > 0) {
                        double missDistance = Double.parseDouble(missDistanceStrList[0]);
                        combat.setMissDistance(missDistance);
                    }
                }
            }
        }
    }
}
