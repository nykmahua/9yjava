package com.vire.code.base.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import com.vire.code.base.annotation.ExcelTitle;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/4 9:49
 */
public class ExcelUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelUtil.class);


    public static Workbook parseWorkbook(InputStream is) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Workbook workbook;
        IoUtil.copy(is, os);
        is.close();
        ByteArrayInputStream baIs = new ByteArrayInputStream(os.toByteArray());
        try {
            workbook = new XSSFWorkbook(baIs);
        } catch (Exception e) {
            try {
                baIs.reset();
                workbook = new HSSFWorkbook(baIs);
            } catch (Exception e2) {
                throw new ServiceException("文件无法解析");
            }
        }
        return workbook;
    }

    public static Workbook parseWorkbook(File file) {
        Workbook workbook;
        try {
            workbook = new XSSFWorkbook(file);
        } catch (Exception e) {
            try (InputStream is = Files.newInputStream(file.toPath())) {
                workbook = new HSSFWorkbook(is);
            } catch (Exception e2) {
                throw new ServiceException("文件无法解析");
            }
        }
        return workbook;
    }

    /**
     * 解析excel到map
     */
    public static Map<Integer, Map<Integer, Object>> importExcelToMap(InputStream is, Integer sheetIndex) throws IOException {
        Workbook workbook = parseWorkbook(is);
        Sheet sheet = workbook.getSheetAt(sheetIndex);
        return getExcelMapData(sheet);
    }

    /**
     * 解析excel到map
     */
    public static Map<Integer, Map<Integer, Object>> importExcelToMap(InputStream is, String sheetName) throws Exception {
        Workbook workbook = parseWorkbook(is);
        Sheet sheet = workbook.getSheet(sheetName);
        return getExcelMapData(sheet);
    }


    /**
     * 解析excel到实体类
     */
    public static <T> List<T> importExcelToObject(InputStream is, Integer sheetIndex, int dataStartRow, Class<T> clazz) throws IOException {
        Workbook workbook = parseWorkbook(is);
        Sheet sheet = workbook.getSheetAt(sheetIndex);
        Map<Integer, Map<Integer, Object>> excelMapData = getExcelMapData(sheet);
        return mapToObject(excelMapData, dataStartRow, clazz);
    }

    /**
     * 解析excel到实体类
     */
    public static <T> List<T> importExcelToObject(InputStream is, String sheetName, int dataStartRow, Class<T> clazz) throws Exception {
        Workbook workbook = parseWorkbook(is);
        Sheet sheet = workbook.getSheet(sheetName);
        Map<Integer, Map<Integer, Object>> excelMapData = getExcelMapData(sheet);
        return mapToObject(excelMapData, dataStartRow, clazz);
    }

    /**
     * 解析sheet页数据
     */
    public static Map<Integer, Map<Integer, Object>> getExcelMapData(Sheet sheet) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        evaluator.evaluateAll();
        Map<Integer, Map<Integer, Object>> allRows = new HashMap<>();
        //获取合并的单元格
        List<CellRangeAddress> regions = sheet.getMergedRegions();
        for (Row row : sheet) {
            int rowNum = row.getRowNum();
            Map<Integer, Object> rowData = new HashMap<>();
            allRows.put(rowNum, rowData);
            for (Cell cell : row) {
                int columnIndex = cell.getColumnIndex();
                //检查当前单元格是否是合并单元格
                boolean isMerged = false;
                Object cellValue = null;
                for (CellRangeAddress region : regions) {
                    if (region.isInRange(cell)) {
                        Row startRow = sheet.getRow(region.getFirstRow());
                        Cell startCell = startRow.getCell(region.getFirstColumn());
                        if (startCell != null) {
                            cellValue = getCellValue(evaluator, startCell);
                            isMerged = true;
                            break;
                        }
                    }
                }
                if (!isMerged) {
                    cellValue = getCellValue(evaluator, cell);
                }
                rowData.put(columnIndex, cellValue);
            }
        }

        return allRows;
    }

    private static Object getCellValue(FormulaEvaluator evaluator, Cell cell) {
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue();
                case NUMERIC:
                    return cell.getNumericCellValue();
                case BOOLEAN:
                    return cell.getBooleanCellValue();
                case FORMULA:
                    //计算公式
                    return getCellValue(evaluator, evaluator.evaluateInCell(cell));
                default:
                    return null;
            }
        } catch (Exception e) {
            LOGGER.error("解析excel单元格({})出现错误", cell.getAddress());
        }
        return null;
    }

    /**
     * 自动尝试转换值
     */
    private static void setValueByField(Object instance, Field field, Object value) {
        if (value == null || field.getType() == value.getClass()) {
            try {
                field.set(instance, value);
                return;
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        Object converted = Convert.convert(field.getType(), value);
        ReflectUtil.setFieldValue(instance, field, converted);
    }

    public static <T> List<T> mapToObject(Map<Integer, Map<Integer, Object>> data, int dataStartRow, Class<T> clazz) {

        Field[] fields = clazz.getDeclaredFields();

        Map<Field, ExcelTitle> titleMap = new HashMap<>();

        Map<String, Set<Integer>> nameColMap = new HashMap<>();

        data.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .filter(e -> e.getKey() < dataStartRow)
                .forEach(e -> {
                    Map<Integer, Object> value = e.getValue();
                    value.forEach((col, name) -> {
                        if (name != null) {
                            Set<Integer> set = nameColMap.getOrDefault(name.toString(), new HashSet<>());
                            set.add(col);
                            nameColMap.put(name.toString(), set);
                        }
                    });
                });

        ArrayList<String> ignoreFiledNames = new ArrayList<>();
        for (Field field : fields) {
            ExcelTitle annotation = field.getAnnotation(ExcelTitle.class);
            if (annotation == null) {
                ignoreFiledNames.add(field.getName());
                continue;
            }
            field.setAccessible(true);
            titleMap.put(field, annotation);
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("忽略字段:{}", ignoreFiledNames);
        }

        return data.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .filter(e -> e.getKey() >= dataStartRow)
                .map(e -> {
                    final T instance;
                    try {
                        instance = clazz.newInstance();
                    } catch (InstantiationException | IllegalAccessException ex) {
                        throw new RuntimeException(ex);
                    }
                    Map<Integer, Object> rowData = e.getValue();
                    titleMap.forEach((f, annotation) -> {
                        //当名称能匹配到唯一一列时，使用名称；否则使用列匹配
                        Object cellValue;
                        String name = annotation.name();
                        if (name != null && !name.isEmpty()) {
                            Set<Integer> colSet = nameColMap.get(name);
                            if (CollectionUtil.isNotEmpty(colSet)) {
                                if (colSet.size() == 1) {
                                    setValueByField(instance, f, rowData.get(colSet.toArray(new Integer[1])[0]));
                                } else {
                                    String value = colSet.stream().map(rowData::get).filter(Objects::nonNull)
                                            .map(String::valueOf).collect(Collectors.joining(","));
                                    if (StringUtils.isNotBlank(value)) {
                                        setValueByField(instance, f, value);
                                    }
                                }
                            }
                        }
                    });
                    return instance;
                })
                .collect(Collectors.toList());
    }

    public static void exportExcel(OutputStream os, Map<String, Object> map, List<?> data, String templatePath)
            throws IOException {
        ExcelWriterBuilder writerBuilder = EasyExcel.write(os).withTemplate(templatePath);
        WriteSheet sheet = writerBuilder.sheet().build();
        ExcelWriter writer = writerBuilder.build();
        FillConfig fillConfig = FillConfig.builder().forceNewRow(true).autoStyle(true).build();
        writer.fill(map, fillConfig, sheet);
        writer.fill(data, fillConfig, sheet);
        writer.close();
        os.close();
    }

    /**
     * @param os
     * @param dataMap
     * @param templateInputStream
     * @throws IOException
     */
    public static void exportExcelNoConfig(OutputStream os, Map<String, List<?>> dataMap, InputStream templateInputStream)
            throws IOException {
        ExcelWriterBuilder writerBuilder = EasyExcel.write(os).excelType(ExcelTypeEnum.XLSX).withTemplate(templateInputStream);
        ExcelWriter writer = writerBuilder.build();
        for (Map.Entry<String, List<?>> entry : dataMap.entrySet()) {
            String sheetName = entry.getKey();
            List<?> data = entry.getValue();
            FillConfig fillConfig = FillConfig.builder().forceNewRow(true).autoStyle(true).build();
            writer.fill(data, fillConfig, EasyExcel.writerSheet(sheetName).build());
        }
        writer.close();
        os.close();
    }

    public static void exportDescriptionExcelNoConfig(OutputStream os, List<?> data, InputStream templateInputStream)
            throws IOException {
        ExcelWriterBuilder writerBuilder = EasyExcel.write(os).excelType(ExcelTypeEnum.XLSX).withTemplate(templateInputStream);
        ExcelWriter writer = writerBuilder.build();
        FillConfig fillConfig = FillConfig.builder().forceNewRow(true).autoStyle(true).build();
        writer.fill(data, fillConfig, EasyExcel.writerSheet(0).build());
        writer.close();
        os.close();
    }

    /**
     * 导出数据列表至模板
     *
     * @param os           输出流
     * @param data         数据列表
     * @param templatePath 模版文件路径
     */
    public static void exportExcel(OutputStream os, List<?> data, String templatePath) throws IOException {
        exportExcel(os, new HashMap<>(), data, templatePath);
    }

    public static String getStringCellValue(Row row, int index, FormulaEvaluator evaluator) {
        Cell cell = row.getCell(index);
        Object cellValue = getCellValue(evaluator, cell);
        return ObjectUtil.isNull(cellValue) ? null : cellValue.toString().trim();
    }

    public static Workbook getWorkBook(MultipartFile file) {
        try {
            return WorkbookFactory.create(file.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setResponse(HttpServletResponse response, String fileName) throws Exception {
        fileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");

//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    public static void appendDataToExcel(String excelFilePath,List<String> rowData) throws Exception {
        try (FileInputStream fis = new FileInputStream(excelFilePath);
                Workbook workbook = new XSSFWorkbook(fis);) {
            Sheet sheet = workbook.getSheetAt(0);
            // 找到最后一个有数据的行，写入
            int nextRowIndex = findNextEmptyRowIndex(sheet);
            Row newRow = sheet.createRow(nextRowIndex);
            // 循环写入多列数据
            for (int colIndex = 0; colIndex < rowData.size(); colIndex++) {
                Cell cell = newRow.createCell(colIndex);
                Object value = rowData.get(colIndex);
                if (value == null) {
                    cell.setCellValue("");
                } else if (value instanceof String) {
                    cell.setCellValue((String)value);
                } else if (value instanceof Integer) {
                    cell.setCellValue((Integer)value);
                } else if (value instanceof Double){
                    cell.setCellValue((Double)value);
                } else if (value instanceof Boolean) {
                    cell.setCellValue((Boolean)value);
                } else {
                    cell.setCellValue(String.valueOf(value));
                }
            }
            try(FileOutputStream fos = new FileOutputStream(excelFilePath)) {
                workbook.write(fos);
            }
        }
    }

    private static int findNextEmptyRowIndex(Sheet sheet) {
        int lastRowNum = sheet.getLastRowNum();
        for (int i = lastRowNum; i >= 0; i--) {
            Row row = sheet.getRow(i);
            if (row != null && isRowNotEmpty(row)) {
                return  i + 1;
            }
        }
        return 0;
    }

    private static boolean isRowNotEmpty(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() != CellType.BLANK) {
                return true;
            }
        }
        return false;
    }


}
