package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryAddForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryEditForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.vo.airport.AirportLibraryVO;
import com.vire.code.asset.center.mapper.AirportLibraryMapper;
import com.vire.code.asset.center.service.IAirportLibraryService;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 机场库表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@Service
public class AirportLibraryServiceImpl extends ServiceImpl<AirportLibraryMapper, AirportLibrary> implements IAirportLibraryService {

    @Override
    public Page<AirportLibraryVO> selectPage(Page<AirportLibrary> page, AirportLibrarySearchForm airportLibrarySearchForm) {
        LambdaQueryWrapper<AirportLibrary> queryWrapper = buildLambdaQueryWrapper(airportLibrarySearchForm.getAirportName());
        Page<AirportLibrary> airportLibraryPage = page(page, queryWrapper);
        return PageConvertUtil.autoConvert(airportLibraryPage,AirportLibraryVO.class);
    }

    @Override
    public List<AirportLibraryVO> list(AirportLibrarySearchForm airportLibrarySearchForm) {
        LambdaQueryWrapper<AirportLibrary> queryWrapper = buildLambdaQueryWrapper(airportLibrarySearchForm.getAirportName());
        List<AirportLibrary> airportLibraryList = list(queryWrapper);
        return BeanUtil.copyToList(airportLibraryList, AirportLibraryVO.class);
    }

    @Override
    public void create(AirportLibraryAddForm airportLibraryAddForm) {
        validateNameExist(airportLibraryAddForm.getAirportName(),null);
        AirportLibrary airportLibrary = BeanUtil.toBean(airportLibraryAddForm, AirportLibrary.class);
        save(airportLibrary);
    }

    @Override
    public void update(AirportLibraryEditForm airportLibraryEditForm) {
        validateNameExist(airportLibraryEditForm.getAirportName(),airportLibraryEditForm.getId());
        AirportLibrary airportLibrary = BeanUtil.toBean(airportLibraryEditForm, AirportLibrary.class);
        updateById(airportLibrary);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file) {
        Workbook workBook = ExcelUtil.getWorkBook(file);
        Sheet sheet = workBook.getSheetAt(0);
        List<AirportLibrary> airportLibraryList = buildAirportLibraryList(sheet);
        saveBatch(airportLibraryList);
    }

    private List<AirportLibrary> buildAirportLibraryList(Sheet sheet) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();

        List<AirportLibrary> airportLibraryList = new ArrayList<>();
        AirportLibrary airportLibrary;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            airportLibrary = new AirportLibrary();
            airportLibraryList.add(airportLibrary);
            // 1. ident
            String value = ExcelUtil.getStringCellValue(row, 1, evaluator);
            airportLibrary.setIdent(value);

            // 2. type
            value = ExcelUtil.getStringCellValue(row, 2, evaluator);
            airportLibrary.setAirportType(value);

            // 3. name
            value = ExcelUtil.getStringCellValue(row, 3, evaluator);
            airportLibrary.setAirportName(value);

            // 4. latitude
            value = ExcelUtil.getStringCellValue(row, 4, evaluator);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setLatitude(new BigDecimal(value));
            }


            // 5. longitude
            value = ExcelUtil.getStringCellValue(row, 5, evaluator);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setLongitude(new BigDecimal(value));
            }

            // 6. altitude
            value = ExcelUtil.getStringCellValue(row, 6, evaluator);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setAltitude(new BigDecimal(value));
            }

            // 7. continent
            value = ExcelUtil.getStringCellValue(row, 7, evaluator);
            airportLibrary.setContinent(value);


            // 8. country
            value = ExcelUtil.getStringCellValue(row, 8, evaluator);
            airportLibrary.setCountry(value);

            // 9. region
            value = ExcelUtil.getStringCellValue(row, 9, evaluator);
            airportLibrary.setRegion(value);

            // 10. municipality
            value = ExcelUtil.getStringCellValue(row, 10, evaluator);
            airportLibrary.setMunicipality(value);

            // 11. gps_code
            value = ExcelUtil.getStringCellValue(row, 11, evaluator);
            airportLibrary.setGpsCode(value);

            // 12. local_code
            value = ExcelUtil.getStringCellValue(row, 12, evaluator);
            airportLibrary.setLocalCode(value);

            // 13. home_link
            value = ExcelUtil.getStringCellValue(row, 13, evaluator);
            airportLibrary.setHomeLink(value);

            // 14. wikipedia_link
            value = ExcelUtil.getStringCellValue(row, 14, evaluator);
            airportLibrary.setWikipediaLink(value);

            // 15. keywords
            value = ExcelUtil.getStringCellValue(row, 15, evaluator);
            airportLibrary.setKeywords(value);
        }

        return airportLibraryList;
    }

    private LambdaQueryWrapper<AirportLibrary> buildLambdaQueryWrapper(String airportName) {
        return Wrappers.lambdaQuery(AirportLibrary.class)
                .like(StrUtils.isNotBlank(airportName), AirportLibrary::getAirportName, airportName);
    }

    private void validateNameExist(String airportName, Long id) {
        LambdaQueryWrapper<AirportLibrary> queryWrapper = Wrappers.lambdaQuery(AirportLibrary.class)
                .eq(AirportLibrary::getAirportName, airportName)
                .ne(ObjectUtil.isNotNull(id), AirportLibrary::getId, id);
        if (count(queryWrapper) > 0 ) {
            throw new ServiceException("机场库名称已存在");
        }
    }
}
