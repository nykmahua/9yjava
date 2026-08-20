package com.vire.code.base.utils;

import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.function.WordChartGenerator;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.drawingml.x2006.wordprocessingDrawing.CTInline;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTDrawing;
import org.springframework.core.io.ClassPathResource;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Word 工具类
 */

public class WordExportUtil {

    /** 匹配题注的正则 */
    private static final Pattern CAPTION_PATTERN = Pattern.compile("^图\\s*(\\d+)\\s*(.+)$");

    public static void exportWord(HttpServletResponse response,
                                  String templateFile,
                                  String fileName,
                                  Map<String,Object> paramMap,
                                  Map<Integer,List<Map<String,Object>>> tableDataMap,
                                  Map<String,String> captionImageMap,
                                  WordChartGenerator consumer)throws Exception {
        ClassPathResource resource = new ClassPathResource(templateFile);
        InputStream inputStream = resource.getInputStream();
        exportWord(response,inputStream,fileName,paramMap,tableDataMap,captionImageMap,consumer);
    }

    public static void exportWord(HttpServletResponse response,
                                  InputStream inputStream,
                                  String fileName,
                                  Map<String,Object> paramMap,
                                  Map<Integer,List<Map<String,Object>>> tableDataMap,
                                  Map<String,String> captionImageMap,
                                  WordChartGenerator consumer) throws Exception {
        XWPFDocument doc = buildXWPFDocument(inputStream, paramMap, tableDataMap, captionImageMap);
        if (ObjectUtil.isNotNull(consumer)) {
            consumer.accept(doc);
        }
        // 4.设置头信息
        setResponse(response,fileName);
        // 5.输出
        try(OutputStream os = response.getOutputStream()) {
            doc.write(os);
            os.flush();
        }
    }

    /**
     * 同一题注支持插入多张图片；用于一个报告章节包含多个下拉指标图表的场景。
     */
    public static void exportWordWithCaptionImageLists(HttpServletResponse response,
                                                       String templateFile,
                                                       String fileName,
                                                       Map<String,Object> paramMap,
                                                       Map<Integer,List<Map<String,Object>>> tableDataMap,
                                                       Map<String,List<String>> captionImageMap,
                                                       WordChartGenerator consumer) throws Exception {
        XWPFDocument doc = buildXWPFDocumentWithCaptionImageLists(templateFile, paramMap, tableDataMap, captionImageMap);
        if (ObjectUtil.isNotNull(consumer)) {
            consumer.accept(doc);
        }
        setResponse(response,fileName);
        try(OutputStream os = response.getOutputStream()) {
            doc.write(os);
            os.flush();
        }
    }

    public static XWPFDocument buildXWPFDocument(String templateFile,Map<String,Object> paramMap,Map<Integer,List<Map<String,Object>>> tableDataMap,Map<String,String> captionImageMap) throws Exception {
        ClassPathResource resource = new ClassPathResource(templateFile);
        InputStream inputStream = resource.getInputStream();
        return buildXWPFDocument(inputStream,paramMap,tableDataMap,captionImageMap);
    }

    public static XWPFDocument buildXWPFDocument(InputStream inputStream,Map<String,Object> paramMap,Map<Integer,List<Map<String,Object>>> tableDataMap,Map<String,String> captionImageMap) throws Exception {
        XWPFDocument doc = new XWPFDocument(inputStream);
        // 1.替换普通文本占位符
        replaceOnlyBodyText(doc,paramMap);
        // 2.替换表格循环数据
        if (MapUtils.isNotEmpty(tableDataMap)) {
            replaceTableLoop(doc,tableDataMap);
        }
        // 3.按题注替换图片
        if (MapUtils.isNotEmpty(captionImageMap)) {
            replaceImagesByCaption(doc,captionImageMap);
        }
        return doc;

    }

    public static XWPFDocument buildXWPFDocumentWithCaptionImageLists(String templateFile,
                                                                      Map<String,Object> paramMap,
                                                                      Map<Integer,List<Map<String,Object>>> tableDataMap,
                                                                      Map<String,List<String>> captionImageMap) throws Exception {
        ClassPathResource resource = new ClassPathResource(templateFile);
        try (InputStream inputStream = resource.getInputStream()) {
            XWPFDocument doc = new XWPFDocument(inputStream);
            replaceOnlyBodyText(doc,paramMap);
            if (MapUtils.isNotEmpty(tableDataMap)) {
                replaceTableLoop(doc,tableDataMap);
            }
            if (MapUtils.isNotEmpty(captionImageMap)) {
                replaceImageListsByCaption(doc,captionImageMap);
            }
            return doc;
        }
    }

    private static void chart(XWPFDocument doc) throws IOException, InvalidFormatException {
        XWPFParagraph para = doc.createParagraph();
        XWPFRun run = para.createRun();

        // 柱状
        XWPFChart chart = doc.createChart(15 * Units.EMU_PER_CENTIMETER, 10 * Units.EMU_PER_CENTIMETER);

        XDDFCategoryAxis categoryAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis valueAxis = chart.createValueAxis(AxisPosition.LEFT);
        valueAxis.setCrosses(AxisCrosses.AUTO_ZERO);

        String[] categories = {"A","B","C","D"};
        XDDFDataSource<String> categoryData = XDDFDataSourcesFactory.fromArray(categories);

        Double[] values = {10.0,20.0,30.0,40.0};
        XDDFNumericalDataSource<Double> valueData = XDDFDataSourcesFactory.fromArray(values);

        XDDFChartData data = chart.createData(ChartTypes.BAR3D, categoryAxis, valueAxis);
        XDDFChartData.Series series = data.addSeries(categoryData, valueData);
        series.setTitle("数据",null);
        chart.plot(data);

        // 折线
        XWPFParagraph paraLine = doc.createParagraph();
        XWPFRun runLine = paraLine.createRun();
        XWPFChart chartLine = doc.createChart(15 * Units.EMU_PER_CENTIMETER, 10 * Units.EMU_PER_CENTIMETER);

        XDDFCategoryAxis categoryAxisLine = chartLine.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis valueAxisLine = chartLine.createValueAxis(AxisPosition.LEFT);
        valueAxisLine.setCrosses(AxisCrosses.AUTO_ZERO);

        XDDFChartData dataLine = chartLine.createData(ChartTypes.LINE, categoryAxisLine, valueAxisLine);
        XDDFChartData.Series seriesLine = dataLine.addSeries(categoryData, valueData);
        seriesLine.setTitle("趋势值",null);
        chartLine.plot(dataLine);

        // 饼图
        XWPFParagraph paraPie = doc.createParagraph();
        XWPFRun runPie = paraPie.createRun();
        XWPFChart chartPie = doc.createChart(15 * Units.EMU_PER_CENTIMETER, 10 * Units.EMU_PER_CENTIMETER);
        XDDFChartData dataPie = chartPie.createData(ChartTypes.PIE, null, null);
        XDDFChartData.Series seriesPie = dataPie.addSeries(categoryData, valueData);
        seriesPie.setTitle("占比",null);
        chartPie.plot(dataPie);
    }

    private static void replaceImagesByCaption(XWPFDocument doc, Map<String, String> captionImageMap) throws Exception {
        List<XWPFParagraph> paragraphs = doc.getParagraphs();
        if (CollUtils.isEmpty(paragraphs)) return;

        for (int i = paragraphs.size() - 1; i >= 0; i--) {
            XWPFParagraph para = paragraphs.get(i);
            String text = para.getText().trim();
            Matcher matcher = CAPTION_PATTERN.matcher(text);
            if (matcher.matches()) {
                String captionTitle = matcher.group(2).trim();

                String realImgPath = captionImageMap.get(captionTitle);
                int reservedParaIndex = i - 1;
                XWPFParagraph xwpfParagraph = doc.getParagraphs().get(reservedParaIndex);
                XWPFRun imageRun = xwpfParagraph.createRun();
                createImage(imageRun,realImgPath);
            }
        }
    }

    /**
     * 将同一题注对应的多张图片按上传顺序纵向插入，保留模板原有章节和题注结构。
     */
    private static void replaceImageListsByCaption(XWPFDocument doc, Map<String, List<String>> captionImageMap) throws Exception {
        List<XWPFParagraph> paragraphs = doc.getParagraphs();
        if (CollUtils.isEmpty(paragraphs)) return;

        for (int i = paragraphs.size() - 1; i >= 0; i--) {
            XWPFParagraph captionParagraph = paragraphs.get(i);
            Matcher matcher = CAPTION_PATTERN.matcher(captionParagraph.getText().trim());
            if (!matcher.matches() || i < 1) continue;

            List<String> imagePaths = captionImageMap.get(matcher.group(2).trim());
            if (CollUtils.isEmpty(imagePaths)) continue;
            XWPFParagraph imageParagraph = paragraphs.get(i - 1);
            for (int imageIndex = 0; imageIndex < imagePaths.size(); imageIndex++) {
                XWPFRun imageRun = imageParagraph.createRun();
                createImage(imageRun,imagePaths.get(imageIndex));
                if (imageIndex < imagePaths.size() - 1) {
                    imageRun.addBreak(BreakType.TEXT_WRAPPING);
                }
            }
        }
    }

    private static void createImage(XWPFRun run,String realImgPath) throws Exception{
        try (FileInputStream fis = new FileInputStream(realImgPath)) {
            run.addPicture(
                    fis,
                    getImageType(realImgPath),
                    "real_image.png",
                    Units.toEMU(450),  // 原宽度
                    Units.toEMU(250)); // 原高度
        }
    }

    private static void replaceImageInRun(XWPFRun run, String realImgPath) throws Exception {
        CTDrawing drawing = run.getCTR().getDrawingArray(0);
        CTInline inline = drawing.getInlineArray(0);
        // 清空原图片
        run.getCTR().removeDrawing(0);
        // 插入新图片(复用原尺寸)
        try (FileInputStream fis = new FileInputStream(realImgPath)) {
            run.addPicture(
                    fis,
                    getImageType(realImgPath),
                    "real_image.png",
                    (int) inline.getExtent().getCx(),  // 原宽度
                    (int) inline.getExtent().getCy()); // 原高度
        }
    }

    private static int getImageType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".png")) return XWPFDocument.PICTURE_TYPE_PNG;
        if (lower.endsWith(".jpg") || lower.endsWith("jpeg")) return XWPFDocument.PICTURE_TYPE_JPEG;
        if (lower.endsWith(".gif")) return XWPFDocument.PICTURE_TYPE_GIF;
        return XWPFDocument.PICTURE_TYPE_PNG;
    }

    private static XWPFRun findNearestImageRunAbove(List<XWPFParagraph> paragraphs, int captionIndex) {
        for (int i = captionIndex - 1; i >=0; i--) {
            XWPFParagraph para = paragraphs.get(i);
            for (XWPFRun run : para.getRuns()) {
                CTDrawing[] drawings = run.getCTR().getDrawingArray();
                if (drawings != null && drawings.length > 0){
                    CTDrawing drawing = drawings[0];
                    if (drawing != null && !drawing.getInlineList().isEmpty()) {
                        return run;
                    }
                }

            }
        }
        return null;
    }

    private static void replaceTableLoop(XWPFDocument doc, Map<Integer,List<Map<String, Object>>> tableDataMap) {
        if (MapUtils.isEmpty(tableDataMap)) {
            return;
        }
        for (int i = 0; i < doc.getTables().size(); i++) {
            List<Map<String, Object>> dataList = tableDataMap.get(i);
            if (CollUtils.isEmpty(dataList)) {
                continue;
            }
            XWPFTable table = doc.getTables().get(i);

            int targetIndex = -1;
            for (int j = 0; j < table.getRows().size(); j++) {
                XWPFTableRow row = table.getRow(j);
                String rowText = getRowText(row);
                // 找到包含占位符的模板行
                if (rowText.contains("${")) {
                    targetIndex = j;
                    break;
                }
            }

            if (targetIndex == -1) {
                continue;
            }

            XWPFTableRow templateRow = table.getRow(targetIndex);

            for (int k = 1; k < dataList.size(); k++) {
                XWPFTableRow newRow = table.insertNewTableRow(targetIndex + k);
                for (XWPFTableCell templateCell : templateRow.getTableCells()) {
                    XWPFTableCell newCell = newRow.addNewTableCell();

                    for (XWPFParagraph templatePara : templateCell.getParagraphs()) {
                        XWPFParagraph newPara = newCell.addParagraph();
                        for (XWPFRun templateRun : templatePara.getRuns()) {
                            XWPFRun newRun = newPara.createRun();
                            String text = templateRun.getText(0);
                            if (StrUtils.isNotBlank(text)) {
                                newRun.setText(text);
                            }
                            newRun.getCTR().setRPr(templateRun.getCTR().getRPr());
                        }
                    }
                }
            }

            for (int k = 0; k < dataList.size(); k++) {
                fillRowData(table.getRow(targetIndex + k),dataList.get(k));
            }
        }
    }

    private static void fillRowData(XWPFTableRow row, Map<String, Object> data) {
        for (XWPFTableCell cell : row.getTableCells()) {
            for (XWPFParagraph p : cell.getParagraphs()) {
                replaceNormalPlaceholder(p,data);
            }
        }
    }

    private static void replaceNormalPlaceholder(XWPFParagraph paragraph, Map<String, Object> paramMap) {
        StringBuilder sb = new StringBuilder();
        for (XWPFRun run : paragraph.getRuns()) {
            String text = run.getText(0);
            if (StrUtils.isNotBlank(text)) {
                text = text.trim();
                sb.append(text);
            }

        }
        String text = sb.toString();
        // 替换所有 ${key} 占位符
        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = entry.getValue() == null ? "" : entry.getValue().toString();
            text = text.replace(placeholder,value);
        }

        List<XWPFRun> runs = paragraph.getRuns();
        if (CollUtils.isEmpty(runs)) return;

        runs.get(0).setText(text,0);

        for (int i = 1; i < runs.size(); i++) {
            runs.get(i).setText("",0);
        }
    }

    private static String getRowText(XWPFTableRow row) {
        StringBuilder sb = new StringBuilder();
        for (XWPFTableCell cell : row.getTableCells()) {
            for (XWPFParagraph p : cell.getParagraphs()) {
                for (XWPFRun run : p.getRuns()) {
                    sb.append(run.text());
                }
            }
        }
        return sb.toString();
    }

    private static void replaceOnlyBodyText(XWPFDocument doc, Map<String, Object> paramMap) {
        // 替换段落文本
        for (XWPFParagraph paragraph : doc.getParagraphs()) {
            replaceNormalPlaceholder(paragraph,paramMap);
        }
        // 替换表格文本
        for (XWPFTable table : doc.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell tableCell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : tableCell.getParagraphs()) {
                        replaceNormalPlaceholder(paragraph,paramMap);
                    }
                }
            }
        }

    }


    private static void setResponse(HttpServletResponse response,String fileName) throws UnsupportedEncodingException {
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("UTF-8");
        fileName = URLEncoder.encode(fileName,"UTF-8");
        response.setHeader("Content-Disposition","attachment;filename=" + fileName);
    }

}
