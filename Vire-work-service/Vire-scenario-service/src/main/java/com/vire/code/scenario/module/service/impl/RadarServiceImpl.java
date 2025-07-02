package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.utils.ExecUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.dto.PlatformInfo;
import com.vire.code.scenario.module.entity.form.RadarForm;
import com.vire.code.scenario.module.entity.form.RadarSearchForm;
import com.vire.code.scenario.module.entity.form.RadarUpdateForm;
import com.vire.code.scenario.module.entity.form.SignatureForm;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryCommit;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.RadarSearchVO;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IRadarService;
import com.vire.code.scenario.module.service.PlatformCacheService;
import com.vire.code.scenario.module.utils.AntennaVisUtil;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/10 11:32
 */
@Slf4j
@Service
public class RadarServiceImpl implements IRadarService {

    @Autowired
    private IModelLibraryService modelLibraryService;

    @Autowired
    private PlatformCacheService platformCacheService;

    @Value("${ewx.bin-path:}")
    private String ewxBinPath;

    /**
     * 雷达目标特性计算
     *
     * @param radarForm
     * @return
     */
    @Override
    public Double[][] radarRcs(RadarForm radarForm) {
        try {
            String localPath = modelLibraryService.getModuleLibraryLocalPath(radarForm.getLibraryId());
            // 决定filePath路径是否使用平台的缓存目录
            String tmpDir = localPath;
            String filePath = Paths.get(tmpDir, radarForm.getModulePath()).toAbsolutePath().toString();
            return AntennaVisUtil.getRadarVis(localPath, filePath, radarForm.getTgtSig(), radarForm.getAState(),
                    radarForm.getTgtPolarization(), radarForm.getFreq());
        } catch (Exception e) {
            log.error("雷达目标特性[异常信息]", e);
            throw new ServiceException("雷达目标特性生成失败");
        }
    }

    /**
     * 雷达天线方向图计算
     *
     * @return
     */
    @Override
    public Double[][] antenna(RadarForm radarForm) {
        try {
            String localPath = modelLibraryService.getModuleLibraryLocalPath(radarForm.getLibraryId());
            // 决定filePath路径是否使用平台的缓存目录
            String tmpDir = localPath;
            String filePath = Paths.get(tmpDir, radarForm.getModulePath()).toAbsolutePath().toString();
            Double[][] result = AntennaVisUtil.getAntennaVis(localPath, filePath, radarForm.getTgtSig(), radarForm.getFreq());
            List<Double[]> target = new ArrayList<>();
            Set<String> keySet = new HashSet<>();
            for (Double[] doubles : result) {
                String key = "H" + BigDecimal.valueOf(doubles[0]) + "P" + BigDecimal.valueOf(doubles[1]);
                if (keySet.contains(key)) {
                    continue;
                }
                keySet.add(key);
                target.add(doubles);
            }
            result = new Double[target.size()][3];
            for (int i = 0; i < target.size(); i++) {
                Double[] doubles = target.get(i);
                result[i][0] = doubles[0];
                result[i][1] = doubles[1];
                result[i][2] = doubles[2];
            }
            return result;
        } catch (Exception e) {
            log.error("天线方向图[异常信息]", e);
            throw new ServiceException("天线方向图生成失败");
        }
    }

    @Override
    public List<RadarSearchVO> radarSearch(RadarSearchForm radarForm) {
        List<RadarSearchVO> result = new ArrayList<>();
        log.info("雷达探测性能计算[开始]===============================================>");
        String localPath = modelLibraryService.getModuleLibraryLocalPath(radarForm.getLibraryId());

        String tmpDir = localPath;
        String executeDir = LocalCacheUtil.genModelCommonCacheRandomPath("RadarSearch");
        try {
            if (!FileUtil.exist(executeDir)) {
                FileUtil.mkdir(executeDir);
            }
            String initFile = new File(executeDir, "RadarDetect_" + cn.hutool.core.lang.UUID.randomUUID().toString(true) + ".ini").getAbsolutePath();
            // 兼容下initFile文件路径问题
            initFile = initFile.replace("\\", "/");

            // 生成init文件
            createIni(radarForm, localPath, initFile, executeDir, tmpDir);
            // 执行指令 调起exe进行雷达探测性能计算
            executeExe(initFile, executeDir);
            // 获取C端输出流
            return getDataFromFile(initFile, result);
        } catch (Exception e) {
            log.error("雷达探测性能[异常信息]", e);
            throw new ServiceException("雷达探测性能图生成失败！");
        } finally {
            try {
                // 删除init文件
//                FileUtil.del(new File(initFile));
                // 删除输出路径
                FileUtil.del(new File(executeDir));
            } catch (Exception e) {
                log.error("清理临时目录异常", e);
            }
        }
    }

    @Override
    public String getSignature(RadarForm radarForm) {
        String localPath = modelLibraryService.getModuleLibraryLocalPath(radarForm.getLibraryId());
        String filePath = Paths.get(localPath, "signatures\\" + radarForm.getTgtSig().toLowerCase() + ".txt").toAbsolutePath().toString();
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(filePath));
            return new String(bytes);
        } catch (Exception e) {
            e.printStackTrace();
            return "文件处理失败{" + e.getMessage() + "}";
        }
    }

    @Override
    public void updateSignature(RadarUpdateForm radarForm) {
        String localPath = modelLibraryService.getModuleLibraryLocalPath(radarForm.getLibraryId());
        String filePath = Paths.get(localPath, "signatures\\" + radarForm.getTgtSig().toLowerCase() + ".txt").toAbsolutePath().toString();
        try {
            writerFile(filePath, radarForm.getText());

            ModelLibrary byId = modelLibraryService.getById(radarForm.getLibraryId());
            String msg = "修改【" + radarForm.getTgtSig().toLowerCase() + "】雷达目标特性模型文本内容";
            ModelLibraryCommit commit = modelLibraryService.addCommit(byId.getUniqueId(), msg);
            // 提交git
            modelLibraryService.syncLocalToVcsServer(radarForm.getLibraryId(), commit.getId(), msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void writerFile(String filePath, String newText){
        try {
            FileWriter fileWriter = new FileWriter(filePath, false);
            fileWriter.write(newText);
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param radarForm
     * @param localPath
     * @param initFile
     * @param executeDir 执行路径
     */
    private void createIni(RadarSearchForm radarForm, String localPath, String initFile, String executeDir, String platformDir) {
        List<String> lines = new ArrayList<>();
        lines.add("[RadarDetect]");
        lines.add("SensorTypeName=" + radarForm.getSensorTypeName());
        // ModelDBRoot：模型库根路径
        lines.add("ModelDBRoot=" + localPath.replace("\\", "\\\\"));
        // 指定的传感器组件文件路径
        // 不能用绝对路径，暂时只能用相对路径
//        String sensorFilePath = Paths.get(platformDir, radarForm.getModulePath()).toAbsolutePath().toString();
        String sensorFilePath = radarForm.getModulePath();

        lines.add("SensorFilePath=" + sensorFilePath.replace("\\", "\\\\"));
        lines.add("OutputDir=" + executeDir.replace("\\", "/"));
        lines.add("Rcs=" + radarForm.getRcs());
        lines.add("AziMax=" + radarForm.getAziMax() + " deg");
        lines.add("AziMin=" + radarForm.getAziMin() + " deg");
        lines.add("AziStep=" + radarForm.getAziStep() + " deg");
        lines.add("Atitude=" + radarForm.getAtitude() + " ft");
        lines.add("EleMax=" + radarForm.getEleMax() + " deg");
        lines.add("EleMin=" + radarForm.getEleMin() + " deg");
        lines.add("EleStep=" + radarForm.getEleStep() + " deg");
        FileUtil.appendLines(lines, initFile, "UTF-8");
        log.info("雷达探测性能[ini文件地址]：{}", initFile);
    }


    private List<RadarSearchVO> getDataFromFile(String initFile, List<RadarSearchVO> result) {
        try {
            byte[] bytes = IoUtil.readBytes(new FileInputStream(initFile));
            String content = new String(bytes, StandardCharsets.UTF_8);
            String[] contentSplit = content.split("\n");
            if (contentSplit.length > 2) {
                // ini文件中, 最后两行记录了hcdPath和cvdPath
                // example:
                // HCDFilePath=D:/workspace_lhr/projects/atss-after-end/fa855c21-8b6e-4fb1-816a-09628f405def/HCD_AN_APS-145_1m2_180.0_deg_-180.0_deg_1.0_deg_1.0_ft.plt
                // VCDFilePath=D:/workspace_lhr/projects/atss-after-end/fa855c21-8b6e-4fb1-816a-09628f405def/VCD_AN_APS-145_1m2_89.999_deg_-89.999_deg_1.0_deg.plt
                String vcdTmpPath = null;
                String hcdTmpPath = null;
                for (String tmpLine : contentSplit) {
                    if (tmpLine.startsWith("VCDFilePath")) {
                        vcdTmpPath = tmpLine;
                    }
                    if (tmpLine.startsWith("HCDFilePath")) {
                        hcdTmpPath = tmpLine;
                    }
                }
                if (StringUtils.isBlank(hcdTmpPath) || StringUtils.isBlank(vcdTmpPath)) {
                    log.error("雷达探测性能, 导出文件路径为空");
                    throw new ServiceException("雷达探测性能文件导出失败");
                }

                String vcdPath = vcdTmpPath.substring(vcdTmpPath.indexOf("=") + 1).trim();
                String hcdPath = hcdTmpPath.substring(hcdTmpPath.indexOf("=") + 1).trim();
                if (StringUtils.isBlank(hcdPath) || StringUtils.isBlank(vcdPath)) {
                    log.error("雷达探测性能, 导出文件路径为空");
                    throw new ServiceException("雷达探测性能文件导出失败");
                }

                // 根据文件地址解析内容
                List<String> hcdLines = FileUtil.readLines(hcdPath, CharsetUtil.CHARSET_UTF_8);
                Double[][] hcdData = new Double[hcdLines.size()][2];
                for (int i = 0; i < hcdLines.size(); i++) {
                    String line = hcdLines.get(i);
                    String[] hcdLineSplit = line.split("\\t");
                    hcdData[i][0] = Double.parseDouble(hcdLineSplit[1]);
                    hcdData[i][1] = Double.parseDouble(hcdLineSplit[0]);
                }
                result.add(new RadarSearchVO("水平覆盖", hcdData));
                FileUtil.del(new File(hcdPath));
                List<String> vcdLines = FileUtil.readLines(vcdPath, CharsetUtil.CHARSET_UTF_8);
                Double[][] vcdData = new Double[vcdLines.size()][2];
                for (int i = 0; i < vcdLines.size(); i++) {
                    String line = vcdLines.get(i);
                    String[] vcdLineSplit = line.split("\\t");
                    vcdData[i][0] = Double.parseDouble(vcdLineSplit[3]);
                    vcdData[i][1] = Double.parseDouble(vcdLineSplit[2]);
                }
                result.add(new RadarSearchVO("垂直覆盖", vcdData));
                FileUtil.del(new File(vcdPath));
                log.info("雷达探测性能计算[结束]");
                log.debug("雷达探测性能计算[结束],结果为：{}", JSON.toJSONString(result));
                return result;
            } else {
                log.error("雷达探测性能, Ini文件内容中无法获取到hcdPath和vcdPath");
                throw new ServiceException("雷达探测性能读取结果文件失败");
            }
        } catch (FileNotFoundException e) {
            log.error("雷达探测性能, 读取ini文件失败", e);
            throw new ServiceException("雷达探测性能读取结果文件失败");
        }
    }

    private void executeExe(String initFile, String executeDir) throws IOException, InterruptedException {
        String radarExePath = Paths.get(ewxBinPath, "EWX.radardetect_output").toAbsolutePath().toString();
        radarExePath = radarExePath.replace("\\", "/");
        StringBuilder radarCmd = new StringBuilder(radarExePath + " -i " + initFile);
        log.info("雷达探测性能[执行目录]:{}, [指令]：{}", executeDir, radarCmd);
        // 2min超时
        ExecUtil.exec(radarCmd.toString(), null, new File(executeDir), 2 * 60, "雷达探测性能", null);
    }

    public static void main(String[] args) throws IOException, InterruptedException {
//        List<RadarSearchVO> result = new ArrayList<>();
//        RadarSearchForm radarSearchForm = new RadarSearchForm();
//        radarSearchForm.setSensorTypeName("AN_APG-79");
//        radarSearchForm.setModulePath("sensors\\radar\\an_apg-79.txt");
//        radarSearchForm.setRcs(1);
//        radarSearchForm.setAziMax(180.0);
//        radarSearchForm.setAziMin(-180.0);
//        radarSearchForm.setAziStep(0.1);
//        radarSearchForm.setAtitude(25000.0);
//        radarSearchForm.setEleMax(89.9);
//        radarSearchForm.setEleMin(-89.9);
//        radarSearchForm.setEleStep(0.1);
//        String localPath = "C:\\Users\\zhangqi\\AppData\\Local\\Temp\\37a3aa912bae45ee9b3eb946e1b9672b\\a1e81d367d0f47d8b79b4a8f1e24f98f\\vire_model_lj";
//        String executeDir = new File(".", UUID.randomUUID().toString()).getAbsolutePath();
//        String initFile = new File(localPath, "RadarDetect_" + UUID.randomUUID() + ".ini").getAbsolutePath();
//        createIni(radarSearchForm, localPath, initFile);
        // 执行指令 调起exe
//        String resultString = excuteExe(initFile, executeDir);
        // 删除init文件
//        FileUtil.del(new File(initFile));
        // 获取C端输出流
//        List<RadarSearchVO> dataFromFile = getDataFromFile(resultString, result, executeDir);

        String executeDir = new File(UUID.randomUUID().toString()).getAbsolutePath();
        System.out.println(executeDir);

    }
}
