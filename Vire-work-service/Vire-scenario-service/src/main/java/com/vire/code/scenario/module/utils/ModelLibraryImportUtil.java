package com.vire.code.scenario.module.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.jna.Native;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.ExecUtil;
import com.vire.code.base.utils.PicUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.constant.ModelCategoryConstant;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/5 14:14
 */
@Component
@Slf4j
public class ModelLibraryImportUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(ModelLibraryImportUtil.class);

    private static String ewxBinPath;

    @Value("${ewx.bin-path:.}")
    public void setEwxBinPath(String path) {
        ewxBinPath = StringUtils.isEmpty(path) ? "." : path;
    }

    /**
     * 模型库解析为json
     *
     * @param path 模型库位置
     * @return JsonFilePath
     */
    public static String getModelLibraryJsonFile(String path) {
        try {
            String jsonFileName = UUID.fastUUID().toString(true) + ".json";
            String jsonFilePath = path + "/" + jsonFileName;
            String command = ewxBinPath + "/ModelImportTool " + path + " " + jsonFilePath;
            LOGGER.info("解析模型库json,执行命令:{}", command);
            // 模型库解析程序10分钟超时
            int code = ExecUtil.exec(command, null, null, 10 * 60, "模型库解析", null);
            if (code != 0) {
                LOGGER.error("调用EXE程序解析模型库返回值错误, 返回值:{}", code);
                throw new ServiceException("解析模型库出现错误");
            }
            File file = new File(jsonFilePath);
            return file.toPath().toAbsolutePath().toString();
        } catch (Exception e) {
            LOGGER.error("调用EXE程序解析模型库执行异常", e);
            throw new ServiceException("解析模型库出现错误");
        }
    }

    @SneakyThrows
    public static List<LibraryModelInfoImport> parseFromExcel(InputStream is) {
        List<String> sheetNames = Arrays.asList(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_HJ, GlobalConst.IMPORT_LIBRARY_SHEET_NAME_LJ);
        List<String> sideList = Arrays.asList("红方", "蓝方");
        Workbook workbook = ExcelUtil.parseWorkbook(is);
        List<LibraryModelInfoImport> data = new ArrayList<>();
        int missSheet = 0;
        for (int i = 0; i < sheetNames.size(); i++) {
            String sheetName = sheetNames.get(i);
            String sideName = sideList.get(i);
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                missSheet++;
                continue;
            }
            Map<Integer, Map<Integer, Object>> excelMapData = ExcelUtil.getExcelMapData(sheet);
            List<LibraryModelInfoImport> list = ExcelUtil.mapToObject(excelMapData, 2, LibraryModelInfoImport.class);
            for (LibraryModelInfoImport info : list) {
                String moduleName = info.getModule();
                if (Objects.nonNull(moduleName)) {
                    // 必须有模型名称
                    info.setSide(sideName);
                    if (StringUtils.isNotBlank(info.getImage())) {
                        info.setImage(PicUtil.getNameWithoutSuffix(info.getImage()));
                    }
                    if (StringUtils.isNotBlank(info.getThreeDimension())) {
                        info.setThreeDimension(PicUtil.getNameWithoutSuffix(info.getThreeDimension()));
                    }
                    // 做一下模型分类的切分
                    String classification = info.getModelClassification();
                    info.setModelClassification(cutName(classification));
                    // 类型分类
                    info.setModelTypeFir(cutName(info.getModelTypeFir()));
                    if (ModelCategoryConstant.NO_CLASSIFICATION.equals(info.getModelTypeFir())) {
                        info.setModelTypeFir(ModelCategoryConstant.OTHER);
                    }
                    // 具体分类
                    info.setModelTypeSec(cutName(info.getModelTypeSec()));

                    data.add(info);
                }
            }
        }
        if (missSheet == sheetNames.size()) {
            throw new ServiceException("缺失sheet页：" + StringUtils.join(sheetNames, "，"));
        }
        return data.stream()
                .filter(e -> StringUtils.isNotEmpty(e.getModule()))
                .collect(Collectors.toList());
    }

    @SneakyThrows
    public static List<LibraryModelInfoImport> parseFromDescriptionExcel(InputStream is) {
        Workbook workbook = ExcelUtil.parseWorkbook(is);
        List<LibraryModelInfoImport> data = new ArrayList<>();
        Sheet sheet = workbook.getSheetAt(0);
        Map<Integer, Map<Integer, Object>> excelMapData = ExcelUtil.getExcelMapData(sheet);
        List<LibraryModelInfoImport> list = ExcelUtil.mapToObject(excelMapData, 2, LibraryModelInfoImport.class);
        for (LibraryModelInfoImport info : list) {
            String moduleName = info.getModule();
            if (Objects.nonNull(moduleName)) {
                // 必须有模型名称
                if (StringUtils.isNotBlank(info.getImage())) {
                    info.setImage(info.getImage());
                }
//                if (StringUtils.isNotBlank(info.getThreeDimension())) {
//                    info.setThreeDimension(PicUtil.getNameWithoutSuffix(info.getThreeDimension()));
//                }
                // 做一下模型分类的切分
                String classification = info.getModelClassification();
                info.setModelClassification(cutName(classification));
                // 类型分类
                info.setModelTypeFir(cutName(info.getModelTypeFir()));
                if (ModelCategoryConstant.NO_CLASSIFICATION.equals(info.getModelTypeFir())) {
                    info.setModelTypeFir(ModelCategoryConstant.OTHER);
                }
                // 具体分类
                info.setModelTypeSec(cutName(info.getModelTypeSec()));

                data.add(info);
            }
        }
        return data.stream()
                .filter(e -> StringUtils.isNotEmpty(e.getModule()))
                .collect(Collectors.toList());
    }

    private static String cutName(String name) {
        if (StringUtils.isNotBlank(name)) {
            name = name.trim();
            String[] split = name.split("\n");
            if (split.length > 1) {
                name = split[0];
            }
        }
        return name;
    }

    public static void main(String[] args) throws IOException {
//        ModelImport load = Native.load("D:\\EWX-v3.7.0-User\\EWX\\bin\\ModelImport", ModelImport.class);
//
//        String path = "C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model";
//        String s = load.ParseModelDB("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model");
//        System.out.println(s);
//
//        Memory memory = new Memory(path.length() + 1);
//        memory.setString(0,path);
//        Pointer p = load.ParseModelDB(memory);
//        System.out.println(p);

//        new ModelLibraryImportUtil().setEwxBinPath("D:\\EWX-v3.7.0-User\\EWX\\bin");
//
//        JSONObject json = readModelLibraryToJSON("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model");
//        System.out.println(json);

        ModelLibraryImportUtil modelLibraryImportUtil = new ModelLibraryImportUtil();
        modelLibraryImportUtil.setEwxBinPath("D:\\EWX-Dev\\bin");

        String path = "D:\\workspace_lhr\\tmp\\model_output_new";
        String modelLibraryJsonFile = getModelLibraryJsonFile(path);
        System.out.println(modelLibraryJsonFile);

        ModelLibraryAnalyseUtil.getModels(modelLibraryJsonFile, componentInfo -> {
            JsonNode behaviorTree = componentInfo.getBehaviorTree();
            if (Objects.nonNull(behaviorTree)) {
                System.out.println(behaviorTree.toString());
            }
        }, behaviorNode -> {});

    }

}
