package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.port.PortLibraryAddForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryEditForm;
import com.vire.code.asset.center.entity.form.port.PortLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.model.PortLibrary;
import com.vire.code.asset.center.entity.vo.port.PortLibraryVO;
import com.vire.code.asset.center.mapper.PortLibraryMapper;
import com.vire.code.asset.center.service.IPortLibraryService;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


/**
 * <p>
 * 港口库表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@Service
public class PortLibraryServiceImpl extends ServiceImpl<PortLibraryMapper, PortLibrary> implements IPortLibraryService {


    @Override
    public Page<PortLibraryVO> selectPage(Page<PortLibrary> page, PortLibrarySearchForm portLibrarySearchForm) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = buildLambdaQueryWrapper(portLibrarySearchForm.getPortName());
        Page<PortLibrary> portLibraryPage = page(page, queryWrapper);
        return PageConvertUtil.autoConvert(portLibraryPage,PortLibraryVO.class);
    }

    @Override
    public List<PortLibraryVO> list(PortLibrarySearchForm portLibrarySearchForm) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = buildLambdaQueryWrapper(portLibrarySearchForm.getPortName());
        List<PortLibrary> portLibraryList = list(queryWrapper);
        return BeanUtil.copyToList(portLibraryList, PortLibraryVO.class);
    }

    @Override
    public void create(PortLibraryAddForm portLibraryAddForm) {
        validateNameExist(portLibraryAddForm.getPortName(),null);
        PortLibrary portLibrary = BeanUtil.toBean(portLibraryAddForm, PortLibrary.class);
        save(portLibrary);
    }



    @Override
    public void update(PortLibraryEditForm portLibraryEditForm) {
        validateNameExist(portLibraryEditForm.getPortName(),portLibraryEditForm.getId());
        PortLibrary portLibrary = BeanUtil.toBean(portLibraryEditForm, PortLibrary.class);
        updateById(portLibrary);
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
        List<PortLibrary> portLibraryList = buildPortLibraryList(sheet);
        saveBatch(portLibraryList);
    }

    private List<PortLibrary> buildPortLibraryList(Sheet sheet) {
        FormulaEvaluator evaluator = sheet.getWorkbook().getCreationHelper().createFormulaEvaluator();
        List<PortLibrary> result = new ArrayList<>();
        PortLibrary portLibrary;
        for (int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            portLibrary = new PortLibrary();
            result.add(portLibrary);
            // 1. code
            String value = ExcelUtil.getStringCellValue(row, 0, evaluator);
            portLibrary.setPortCode(value);

            // 2. name
            value = ExcelUtil.getStringCellValue(row, 1, evaluator);
            portLibrary.setPortNameEn(value);

            // 3. name_cn
            value = ExcelUtil.getStringCellValue(row, 2, evaluator);
            portLibrary.setPortName(value);

            // 4. latitude
            value = ExcelUtil.getStringCellValue(row, 3, evaluator);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setLatitude(new BigDecimal(value));
            }


            // 5. longitude
            value = ExcelUtil.getStringCellValue(row, 4, evaluator);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setLongitude(new BigDecimal(value));
            }

            // 6. country
            value = ExcelUtil.getStringCellValue(row, 5, evaluator);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setCountryCode(value);
            }

            // 7. zone
            value = ExcelUtil.getStringCellValue(row, 6, evaluator);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setRegionCode(value);
            }

        }
        return result;
    }

    private LambdaQueryWrapper<PortLibrary> buildLambdaQueryWrapper(String portName) {
        return Wrappers.lambdaQuery(PortLibrary.class)
                .like(PortLibrary::getPortName,portName);
    }

    private void validateNameExist(String portName, Long id) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = Wrappers.lambdaQuery(PortLibrary.class)
                .eq(PortLibrary::getPortName, portName)
                .ne(ObjectUtils.isNotEmpty(id), PortLibrary::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("港口库名称已存在");
        }
    }
}
