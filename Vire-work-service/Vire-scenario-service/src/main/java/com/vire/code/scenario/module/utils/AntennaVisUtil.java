package com.vire.code.scenario.module.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.CharsetUtil;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/5 14:14
 */
@Component
@Slf4j
public class AntennaVisUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(AntennaVisUtil.class);
    private static AntennaVis instance;

    private static RadarVis radarInstance;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    @PostConstruct
    public void init() {
        String dllPath = "EWVisualization";
        if (StringUtils.isNotBlank(ewxBinPath) && Platform.isWindows()) {
            // 加载前缀
            dllPath = Paths.get(ewxBinPath, dllPath).toAbsolutePath().toString();
        }
        loadDll(dllPath);
    }

    public void loadDll(String libName) {
        try {
            Native.setProtected(true);
            instance = Native.load(libName, AntennaVis.class);
            radarInstance = Native.load(libName, RadarVis.class);
        } catch (Throwable e) {
            LOGGER.error("加载动态库失败：{}", libName, e);
        }
    }

    public static Double[][] getAntennaVis(String dbRoot, String filePath, String moduleName, float freq) {
        String uuid = UUID.fastUUID().toString(true);
        File file = new File(FileUtil.getTmpDirPath(), uuid + ".csv");
        String csvFilePath = file.getAbsolutePath();
        try {
            log.info("获取雷达天线方向图, dbRoot:{}, filePath:{}, moduleName:{}, freq:{}, csvFilePath:{}",
                    dbRoot, filePath, moduleName, freq, csvFilePath);
            instance.AntennaVis2CSVWithDB(dbRoot, filePath, moduleName, freq, csvFilePath);
            return dealAntennaData(csvFilePath);
        } finally {
            FileUtil.del(file);
        }
    }

    public static Double[][] getRadarVis(String dbRoot, String filePath, String tgtSig, String aState, int tgtPolarization, float freq) {
        String uuid = UUID.fastUUID().toString(true);
        File file = new File(FileUtil.getTmpDirPath(), uuid + ".csv");
        String csvFilePath = file.getAbsolutePath();
        try {
            log.info("获取雷达目标特性, dbRoot:{}, filePath:{}, tgtSig:{}, aState:{}, tgtPolarization:{}, freq:{}, csvFilePath:{}",
                    dbRoot, filePath, tgtSig, aState, tgtPolarization, freq, csvFilePath);
            radarInstance.RadarVis2CSVWithDB(dbRoot, filePath, tgtSig, aState, tgtPolarization, freq, csvFilePath);
            return dealAntennaData(csvFilePath);
        } finally {
            FileUtil.del(file);
        }
    }

    private interface AntennaVis extends Library {
        int AntennaVis2CSV(String tgtFilePath, String tgtAntenna, float freq, String resFilePath);

        /**
         * @param dbRoot      模型库根目录
         * @param tgtFilePath 指定组件的sourceFile，即平台文件位置
         * @param tgtAntenna  天线发射机/接收机组件名称
         * @param freq        频率表
         * @param resFilePath 结果输出文件
         * @return
         */
        int AntennaVis2CSVWithDB(String dbRoot, String tgtFilePath, String tgtAntenna, float freq, String resFilePath);


        String AntennaVis2Char(String tgtPath, String tgtAntenna, float freq);
    }

    public interface RadarVis extends Library {
        /**
         * @param tgtFilePath     目标特性所在文件路径
         * @param tgtSig          目标特性名
         * @param aState          目标的状态
         * @param tgtPolarization 目标极化状态
         * @param freq            目标的频率
         * @param resFilePath     输出的csv路径
         * @return
         */
        int RadarVis2CSV(String tgtFilePath, String tgtSig, String aState, int tgtPolarization, float freq, String resFilePath);

        /**
         * @param dbRoot          模型库目录
         * @param tgtFilePath     目标特性所在文件路径
         * @param tgtSig          目标特性名
         * @param aState          目标的状态
         * @param tgtPolarization 目标极化状态
         * @param freq            目标的频率
         * @param resFilePath     输出的csv路径
         * @return
         */
        int RadarVis2CSVWithDB(String dbRoot, String tgtFilePath, String tgtSig, String aState, int tgtPolarization, float freq, String resFilePath);


        String RadarVis2Char(String tgtFilePath, String tgtSig, String aState, int tgtPolarization, float freq);
    }

    public static void main(String[] args) throws IOException {
        new AntennaVisUtil().init();
        String dbRoot = "D:\\workspace_lhr\\tmp\\vire_model_lj";
        String sourceFile;
        String path;
        String filePath;

        // 雷达天线方向图
        sourceFile = "sensors\\radar\\an_apg-78.txt";
        path = Paths.get(dbRoot, sourceFile).toString();
        filePath = Paths.get(dbRoot, "xxx.csv").toString();
        instance.AntennaVis2CSV(path, "AN_APG-78_RADAR_ANTENNA_PATTERN", 1000, filePath);
        System.out.println();

        // 雷达目标特性
        sourceFile = "platforms\\ssn-21_seawolf.txt";
        path = Paths.get(dbRoot, sourceFile).toString();
        String filePath2 = Paths.get(dbRoot, "xxx2.csv").toString();
        radarInstance.RadarVis2CSV(path, "SSN-21_RADAR_SIGNATURE_SIMPLE", "default", 0, 1000000, filePath2);
        System.out.println();
    }

    private static Double[][] dealAntennaData(String csvPath) {
        List<String> lines = FileUtil.readLines(csvPath, CharsetUtil.CHARSET_UTF_8);
        log.info("雷达天线方向图/雷达目标特性[csv文件路径]：{}，数据行数：{}", csvPath, lines.size());
        Double[][] result = new Double[lines.size()][3];
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] lineSplit = line.split(",");
            result[i][0] = Double.parseDouble(lineSplit[0]);
            result[i][1] = formatDouble(Double.parseDouble(lineSplit[1]));
            result[i][2] = Double.parseDouble(lineSplit[2]);
        }
        FileUtil.del(new File(csvPath));
        return result;
    }

    /**
     * 格式化数字类型
     *
     * @param number
     * @return
     */
    private static Double formatDouble(Double number) {
        if (BaseUtils.isNotEmpty(number)) {
            // 先四舍五入取一位小数
            DecimalFormat df = new DecimalFormat("#.0");
            String format = df.format(number);
            // 再根据该位小数计算
            String point = format.substring(format.indexOf(".") + 1);
            int parseInt = Integer.parseInt(point);
            if (parseInt < 5) {
                format = format.replace("." + parseInt, "." + 0);
            } else {
                format = format.replace("." + parseInt, "." + 5);
            }
            number = Double.parseDouble(format);
        }
        return number;
    }

}
