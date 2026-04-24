package com.vire.code.asset.center.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSearchRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSaveRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataEditRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataDeleteRequest;
import com.vire.code.asset.center.entity.model.EnvironmentCnData;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataVO;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataInfoVO;
import com.vire.code.asset.center.mapper.EnvironmentCnDataMapper;
import com.vire.code.asset.center.service.IEnvironmentCnDataService;
import com.vire.code.asset.center.utils.GridLocatorUtil;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;
import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 环境数据服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-22 13:48:47
 */
@Service
public class EnvironmentCnDataServiceImpl extends ServiceImpl<EnvironmentCnDataMapper, EnvironmentCnData> implements IEnvironmentCnDataService {

    @Override
    public Page<EnvironmentCnDataVO> selectPage(Page<EnvironmentCnData> page,EnvironmentCnDataSearchRequest searchRequest) {
        LambdaQueryWrapper<EnvironmentCnData> queryWrapper = Wrappers.<EnvironmentCnData>lambdaQuery();
        Page<EnvironmentCnData> environmentCnDataPage = page(page,queryWrapper);
        return PageConvertUtil.convert(environmentCnDataPage,EnvironmentCnDataVO.class);
    }

    @Override
    public List<EnvironmentCnDataVO> list(EnvironmentCnDataSearchRequest searchRequest) {
        LambdaQueryWrapper<EnvironmentCnData> queryWrapper = buildLambdaQueryWrapper(searchRequest.getLongitude(),searchRequest.getLatitude(),searchRequest.getAltitude());
        List<EnvironmentCnData> environmentCnDataList = list(queryWrapper);
        return BeanUtil.copyToList(environmentCnDataList,EnvironmentCnDataVO.class);
    }

    private LambdaQueryWrapper<EnvironmentCnData> buildLambdaQueryWrapper(BigDecimal longitude, BigDecimal latitude,BigDecimal altitude) {
        BigDecimal[] nearestGrid = GridLocatorUtil.findNearestGrid(longitude, latitude);
        BigDecimal nearestHeight = GridLocatorUtil.findNearestHeight(altitude);
        return Wrappers.lambdaQuery(EnvironmentCnData.class)
                .eq(EnvironmentCnData::getLongitude, nearestGrid[0])
                .eq(EnvironmentCnData::getLatitude, nearestGrid[1])
                .eq(EnvironmentCnData::getAltitude,nearestHeight);
    }

    @Override
    public EnvironmentCnDataInfoVO getInfo(Long id) {
        EnvironmentCnData environmentCnData = validateExist(id);
        return BeanUtil.toBean(environmentCnData,EnvironmentCnDataInfoVO.class);
    }

    @Override
    public Long create(EnvironmentCnDataSaveRequest request) {
        EnvironmentCnData environmentCnData = BeanUtil.toBean(request,EnvironmentCnData.class);
        save(environmentCnData);
        return environmentCnData.getId();
    }

    @Override
    public void update(EnvironmentCnDataEditRequest request) {
        validateExist(request.getId());
        EnvironmentCnData environmentCnData = BeanUtil.toBean(request,EnvironmentCnData.class);
        updateById(environmentCnData);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<EnvironmentCnData> queryWrapper = Wrappers.lambdaQuery(EnvironmentCnData.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("环境数据名称已存在");
        }
    }

    private EnvironmentCnData validateExist(Long id) {
        EnvironmentCnData environmentCnData = getById(id);
        if (ObjectUtil.isNull(environmentCnData)) {
            throw new ServiceException("环境数据不存在");
        }
        return environmentCnData;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(EnvironmentCnDataDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

}
