package com.vire.code.scenario.scenario.utils;

import com.aspose.words.*;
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
import java.util.List;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReviewReportGenerator {

    private static final String[] WEAPON_EVENTS = new String[]{"WEAPON_FIRED", "WEAPON_HIT", "WEAPON_MISSED"};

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


        if (type == REPORT_TYPE_COMBAT) {
            writeCombatTable(report.getCombats(), document, builder);
            writeCombatChart(report.getCombats(), document, builder);
        } else if (type == REPORT_TYPE_EVENT) {
            writeEventTable(report.getEvents(), document, builder);
            writeEventChart(report.getEvents(), document, builder);
        }

        if (StringUtils.equalsAnyIgnoreCase(format, "docx")) {
            document.save(os, SaveFormat.DOCX);
        } else if (StringUtils.equalsAnyIgnoreCase(format, "pdf")) {
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_17);
            document.save(os, pdfSaveOptions);
        }
    }

    public static void writeCombatTable(List<Combat> combats, Document document, DocumentBuilder builder) throws Exception {
        if (CollectionUtils.isEmpty(combats)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.write("一、交战统计表");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Table table = builder.startTable();

        builder.getRowFormat().setHeightRule(HeightRule.AUTO);
        builder.getCellFormat().setPreferredWidth(PreferredWidth.AUTO);
        builder.insertCell();

        table.setPreferredWidth(PreferredWidth.AUTO);
        table.setTitle("交战统计表");

        builder.write("时间(s)");

        builder.insertCell();
        builder.write("结束时间(s)");

        builder.insertCell();
        builder.write("攻击者");

        builder.insertCell();
        builder.write("目标");

        builder.insertCell();
        builder.write("武器");

        builder.insertCell();
        builder.write("失准距离(m)");

        builder.insertCell();
        builder.write("结果");

        builder.endRow();

        for (Combat combat : combats) {
            builder.insertCell();
            builder.write(Double.toString(combat.getStartTimeSecs()));

            builder.insertCell();
            builder.write(Double.toString(combat.getEndTimeSecs()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getAttacker()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getHitTarget()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getWeapon()));

            builder.insertCell();
            builder.getCellFormat().setWidth(10);
            builder.write(METER_FORMATTER.format(combat.getMissDistance()));

            builder.insertCell();
            builder.write(ensureNotNull(combat.getResult()));

            builder.endRow();
        }


        builder.endTable();
    }

    private static void writeCombatChart(List<Combat> combats, Document document, DocumentBuilder builder) throws Exception {
        if (CollectionUtils.isEmpty(combats)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.write("二、交战统计图");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Shape shape = builder.insertChart(ChartType.PIE, 400, 300);
        shape.setStroked(false);
        shape.setWrapType(WrapType.TOP_BOTTOM);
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

    private static void writeEventTable(List<Event> events, Document document, DocumentBuilder builder) throws Exception {
        if (CollectionUtils.isEmpty(events)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.write("三、事件统计表");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Table table = builder.startTable();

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
    }

    private static void writeEventChart(List<Event> events, Document document, DocumentBuilder builder) throws Exception {
        if (CollectionUtils.isEmpty(events)) {
            return;
        }

        builder.getParagraphFormat().setStyle(document.getStyles().get("Heading 1"));
        builder.getParagraphFormat().setLineSpacingRule(LineSpacingRule.MULTIPLE);
        builder.getParagraphFormat().setLineSpacing(12);
        builder.write("四、事件统计图");
        builder.insertParagraph();
        builder.getParagraphFormat().clearFormatting();

        Shape shape = builder.insertChart(ChartType.PIE, 400, 300);
        shape.setStroked(false);
        shape.setWrapType(WrapType.TOP_BOTTOM);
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
