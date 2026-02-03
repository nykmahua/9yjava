package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.port.PortLibraryAddForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryEditForm;
import com.vire.code.asset.center.entity.form.port.PortLibrarySearchForm;
import com.vire.code.asset.center.entity.model.PortLibrary;
import com.vire.code.asset.center.entity.vo.port.PortLibraryVO;
import com.vire.code.asset.center.mapper.PortLibraryMapper;
import com.vire.code.asset.center.service.IPortLibraryService;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
public class PortLibraryServiceImpl extends ServiceImpl<PortLibraryMapper, PortLibrary> implements IPortLibraryService {


    @Override
    public Page<PortLibraryVO> selectPage(Page<PortLibrary> page, PortLibrarySearchForm portLibrarySearchForm) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = buildLambdaQueryWrapper(portLibrarySearchForm.getPortName());
        Page<PortLibrary> portLibraryPage = page(page, queryWrapper);
        return PageConvertUtil.convert(portLibraryPage,PortLibraryVO.class);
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
        List<String[]> csvList = CsvUtils.parse(file);
        List<PortLibrary> portLibraryList = buildPortLibraryList(csvList);
        // 去重
        List<PortLibrary> deduplicate = CollUtils.deduplicate(portLibraryList, PortLibrary::getPortName);
        List<String> portNameList = CollUtils.mapToList(deduplicate, PortLibrary::getPortName);
        validateNameExist(portNameList);
        saveBatch(deduplicate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(PortLibraryDeleteForm portLibraryDeleteForm) {
        List<Long> idList = portLibraryDeleteForm.getIdList();
        if (CollUtils.isEmpty(idList)) {
            throw new ServiceException("请选择要删除的数据");
        }
        removeByIds(idList);
    }

    private void validateNameExist(List<String> portNameList) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = Wrappers.lambdaQuery(PortLibrary.class)
                .in(PortLibrary::getPortName, portNameList);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("港口名称已存在");
        }
    }

    private List<PortLibrary> buildPortLibraryList(List<String[]> csvList) {
        List<PortLibrary> result = new ArrayList<>();
        PortLibrary portLibrary;
        int size = 0;
        for (int i = 0; i < csvList.size(); i++) {
            String[] split = csvList.get(i);
            if (i == 0) {
                size = split.length;
                continue;
            }
            portLibrary = new PortLibrary();
            result.add(portLibrary);

            // 1. code
            String value = CsvUtils.getValue(split, size, 0);
            portLibrary.setPortCode(value);

            // 2. name
            value = CsvUtils.getValue(split, size, 1);
            portLibrary.setPortNameEn(value);

            // 3. name_cn
            value = CsvUtils.getValue(split, size, 2);
            portLibrary.setPortName(value);

            // 4. latitude
            value = CsvUtils.getValue(split, size, 3);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setLatitude(new BigDecimal(value));
            }

            // 5. longitude
            value = CsvUtils.getValue(split, size, 4);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setLongitude(new BigDecimal(value));
            }

            // 6. country
            value = CsvUtils.getValue(split, size, 5);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setCountryEn(value);
            }

            // 7. country
            value = CsvUtils.getValue(split, size, 6);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setCountry(value);
            }

            // 7. zone
            value = CsvUtils.getValue(split, size, 7);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setRegionCodeEn(value);
            }

            // 7. zone
            value = CsvUtils.getValue(split, size, 8);
            if (StringUtils.isNotBlank(value)) {
                portLibrary.setRegionCode(value);
            }

        }
        return result;
    }

    private LambdaQueryWrapper<PortLibrary> buildLambdaQueryWrapper(String portName) {
        LambdaQueryWrapper<PortLibrary> queryWrapper = Wrappers.lambdaQuery(PortLibrary.class);
        return LambdaQueryWrapperUtil.likeIgnoreCase(queryWrapper,"port_name",portName);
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
