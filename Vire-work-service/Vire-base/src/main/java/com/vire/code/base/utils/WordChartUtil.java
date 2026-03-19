package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFChart;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.openxmlformats.schemas.drawingml.x2006.chart.CTBarChart;
import org.openxmlformats.schemas.drawingml.x2006.chart.CTChart;
import org.openxmlformats.schemas.drawingml.x2006.chart.CTPlotArea;
import org.openxmlformats.schemas.drawingml.x2006.chart.STBarGrouping;

import java.io.IOException;
import java.util.List;

public class WordChartUtil {

    /**
     * 创建柱状图
     *
     * @param doc
     * @param category
     * @param value
     */
    public static void createBarChart(XWPFDocument doc, String barName, String[] category, List<Double[]> value) throws IOException, InvalidFormatException {
        // 校验数据是否正确
        validateData(category.length,value.size());

        XWPFParagraph p = doc.createParagraph();
        p.createRun().setText(barName);
        XWPFChart chart = doc.createChart(15 * Units.EMU_PER_CENTIMETER, 10 * Units.EMU_PER_CENTIMETER);



        XDDFCategoryAxis cat = chart.createCategoryAxis(AxisPosition.BOTTOM);
        XDDFValueAxis val = chart.createValueAxis(AxisPosition.LEFT);

        val.setCrosses(AxisCrosses.AUTO_ZERO);
        XDDFChartData data = chart.createData(ChartTypes.BAR, cat, val);

        XDDFCategoryDataSource catData = XDDFDataSourcesFactory.fromArray(category);

        for (Double[] doubles : value) {
            XDDFNumericalDataSource<Double> valData = XDDFDataSourcesFactory.fromArray(doubles);
            data.addSeries(catData, valData).setTitle(null, null);
        }
        XDDFBarChartData bar = (XDDFBarChartData) data;
        bar.setBarDirection(BarDirection.COL);
        bar.setBarGrouping(BarGrouping.CLUSTERED);
        bar.setOverlap((byte)0);
        bar.setGapWidth(200);
        chart.plot(data);
    }

    public static void createLineChart(XWPFDocument doc,String lineName,String[] category,List<Double[]> value) {

    }



    private static void validateData(int category, int value) {
        if (category != value) {
            throw new ServiceException("数据格式不正确");
        }
    }
}
