package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryAddForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryEditForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.vo.airport.AirportLibraryVO;
import com.vire.code.asset.center.mapper.AirportLibraryMapper;
import com.vire.code.asset.center.service.IAirportLibraryService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.CsvUtils;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.base.utils.StrUtils;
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
 * 机场库表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@Slf4j
@Service
public class AirportLibraryServiceImpl extends ServiceImpl<AirportLibraryMapper, AirportLibrary> implements IAirportLibraryService {

    @Override
    public Page<AirportLibraryVO> selectPage(Page<AirportLibrary> page, AirportLibrarySearchForm airportLibrarySearchForm) {
        LambdaQueryWrapper<AirportLibrary> queryWrapper = buildLambdaQueryWrapper(airportLibrarySearchForm.getAirportName());
        Page<AirportLibrary> airportLibraryPage = page(page, queryWrapper);
        return PageConvertUtil.convert(airportLibraryPage,AirportLibraryVO.class);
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
        List<String[]> csvList = CsvUtils.parse(file);
        List<AirportLibrary> airportLibraryList = buildAirportLibraryList(csvList);
        // 取出重复数据
        List<AirportLibrary> allDuplicated = CollUtils.findAllDuplicated(airportLibraryList,AirportLibrary::getAirportName);
        List<String> airportName = CollUtils.mapToList(airportLibraryList, AirportLibrary::getAirportName);
        validateNameExist(airportName);
        if (CollUtils.isNotEmpty(allDuplicated)) {
            throw new ServiceException("存在重复数据,请检测后再次导入");
        }
        saveBatch(airportLibraryList);
    }

    @Override
    public void deleteBatch(AirportLibraryDeleteForm airportLibraryDeleteForm) {
        List<Long> idList = airportLibraryDeleteForm.getIdList();
        if (CollUtils.isEmpty(idList)) {
            throw new ServiceException("请选择要删除的数据");
        }
        removeByIds(idList);
    }

    private void validateNameExist(List<String> airportName) {
        LambdaQueryWrapper<AirportLibrary> queryWrapper = Wrappers.lambdaQuery(AirportLibrary.class)
                .in(AirportLibrary::getAirportName, airportName);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("机场名称已存在");
        }
    }

    private List<AirportLibrary> buildAirportLibraryList(List<String[]> csvList) {
        List<AirportLibrary> airportLibraryList = new ArrayList<>();
        AirportLibrary airportLibrary;
        int size = 0;
        for (int i = 0; i < csvList.size(); i++) {
            String[] split = csvList.get(i);
            if (i == 0) {
                size = split.length;
                continue;
            }

            airportLibrary = new AirportLibrary();
            airportLibraryList.add(airportLibrary);
            // 1. ident
            String value = CsvUtils.getValue(split,size,1);
            airportLibrary.setIdent(value);

            // 2. type
            value = CsvUtils.getValue(split,size,2);
            airportLibrary.setAirportType(value);

            // 3. name_en
            value = CsvUtils.getValue(split,size,3);
            airportLibrary.setAirportNameEn(value);

            // 4. name
            value = CsvUtils.getValue(split,size,4);
            airportLibrary.setAirportName(value);

            // 5. latitude
            value = CsvUtils.getValue(split,size,5);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setLatitude(new BigDecimal(value));
            }

            // 6. longitude
            value = CsvUtils.getValue(split,size,6);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setLongitude(new BigDecimal(value));
            }

            // 7. altitude
            value = CsvUtils.getValue(split,size,7);
            if (StringUtils.isNotBlank(value)) {
                airportLibrary.setAltitude(new BigDecimal(value));
            }

            // 8. continent_en
            value = CsvUtils.getValue(split,size,8);
            airportLibrary.setContinentEn(value);

            // 9. continent
            value = CsvUtils.getValue(split,size,9);
            airportLibrary.setContinent(value);


            // 10. country_en
            value = CsvUtils.getValue(split,size,10);
            airportLibrary.setCountryEn(value);

            // 11. country
            value = CsvUtils.getValue(split,size,11);
            airportLibrary.setCountry(value);

            // 12. region
            value = CsvUtils.getValue(split,size,12);
            airportLibrary.setRegionEn(value);

            value = CsvUtils.getValue(split,size,13);
            airportLibrary.setRegion(value);

            // 13. municipality_en
            value = CsvUtils.getValue(split,size,14);
            airportLibrary.setMunicipalityEn(value);

            // 14. municipality
            value = CsvUtils.getValue(split,size,15);
            airportLibrary.setMunicipality(value);

            // 15. scheduled_service
            value = CsvUtils.getValue(split,size,16);
            airportLibrary.setScheduledService(value);

            // 16. icao_code
            value = CsvUtils.getValue(split,size,17);
            airportLibrary.setICAOCode(value);

            // 17. iata_code
            value = CsvUtils.getValue(split,size,18);
            airportLibrary.setIATACode(value);

            // 18. gps_code
            value = CsvUtils.getValue(split,size,19);
            airportLibrary.setGpsCode(value);

            // 19. local_code
            value = CsvUtils.getValue(split,size,20);
            airportLibrary.setLocalCode(value);

            // 20. home_link
            value = CsvUtils.getValue(split,size,21);
            airportLibrary.setHomeLink(value);

            // 21. wikipedia_link
            value = CsvUtils.getValue(split,size,22);
            airportLibrary.setWikipediaLink(value);

            // 22. keywords
            value = CsvUtils.getValue(split,size,23);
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
