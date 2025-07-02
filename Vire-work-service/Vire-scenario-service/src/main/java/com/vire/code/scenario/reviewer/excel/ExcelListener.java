package com.vire.code.scenario.reviewer.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Data
public class ExcelListener extends AnalysisEventListener<AirTrackRadar> {
    private static final int dataStartRow = 1;
    private int index = 0;
    private BiConsumer<AirTrackRadar, Integer> consumer;
    private Consumer<List<AirTrackRadar>> consumerBatchData;
    private int groupNumber = -1;

    /**
     * 最后一条数据集
     */
    private AirTrackRadar lastData;
    /**
     * 第一条数据
     */
    private AirTrackRadar firstData;
    /**
     * 一组内的数量
     */
    private int numberInGroup;
    private List<AirTrackRadar> tmpData = new ArrayList<>();

    public ExcelListener(BiConsumer<AirTrackRadar, Integer> consumer) {
        this.consumer = consumer;
    }

    public ExcelListener(Consumer<List<AirTrackRadar>> consumerBatchData, int groupNumber) {
        this.consumerBatchData = consumerBatchData;
        this.groupNumber = groupNumber;
    }

    @Override
    public void invoke(AirTrackRadar airTrackRadar, AnalysisContext analysisContext) {
        if (index >= dataStartRow) {
            if (firstData == null || airTrackRadar.time() == firstData.time()) {
                numberInGroup++;
            }
            if (Objects.isNull(firstData)) {
                firstData = airTrackRadar;
            }
            lastData = airTrackRadar;
            if (groupNumber == -1) {
                consumer.accept(airTrackRadar, index);
            } else {
                if (index % groupNumber == 0) {
                    consumerBatchData.accept(tmpData);
                    tmpData.clear();
                } else {
                    tmpData.add(airTrackRadar);
                }
            }
        }
        index++;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
    }

    public static void main(String[] args) {
        String a = "C:\\Users\\Public\\Nwt\\cache\\recv\\冯雷\\Training files\\Air Tracks - Radar.csv";
        ExcelListener excelListener = new ExcelListener((airTrackRadar, index) -> {

        });
        EasyExcel.read(a, AirTrackRadar.class, excelListener).sheet(0).doRead();
        AirTrackRadar firstData = excelListener.getFirstData();
        AirTrackRadar lastData = excelListener.getLastData();
        int numberInGroup = excelListener.getNumberInGroup();
        System.out.println();
    }
}
