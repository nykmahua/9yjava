package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.common.ResultPage;
import com.vire.code.evaluate.entity.convert.IOriginDataConvert;
import com.vire.code.evaluate.entity.form.OriginDataCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataModifyRequest;
import com.vire.code.evaluate.entity.form.OriginDataQueryRequest;
import com.vire.code.evaluate.entity.model.OriginData;
import com.vire.code.evaluate.entity.vo.OriginDataVo;
import com.vire.code.evaluate.mapper.OriginDataMapper;
import com.vire.code.evaluate.service.IOriginDataService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 原始数据服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Service
public class OriginDataServiceImpl extends ServiceImpl<OriginDataMapper, OriginData> implements IOriginDataService {

    @Autowired
    private IOriginDataConvert originDataConvert;

    @Override
    public ResultPage<OriginDataVo> getList(Long dataSetId, Long dataInfoId, OriginDataQueryRequest request) {
        LambdaQueryWrapper<OriginData> query = Wrappers.<OriginData>lambdaQuery()
                .eq(OriginData::getDataSetId, dataSetId)
                .eq(OriginData::getDataInfoId, dataInfoId)
                .orderByAsc(OriginData::getId);
        Page<OriginData> originDataList = baseMapper.selectPage(request.page(), query);
        return ResultPage.fromPage(originDataList, originData -> originDataConvert.toVo(originData));
    }

    @Override
    public OriginDataVo getById(Long id) {
        OriginData originData = baseMapper.selectById(id);
        if (originData == null) {
            throw new ServiceException("原始数据不存在");
        }

        OriginDataVo originDataVo = originDataConvert.toVo(originData);
        return originDataVo;
    }

    @Override
    public Long create(OriginDataCreateRequest request) {
        OriginData originData = originDataConvert.toEntity(request);
        baseMapper.insert(originData);
        return originData.getId();
    }

    @Override
    public void modify(Long id, OriginDataModifyRequest request) {
        requireExists(id);
        OriginData originData = originDataConvert.toEntity(request);
        originData.setId(id);
        baseMapper.updateById(originData);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<OriginData> query = Wrappers.<OriginData>lambdaQuery()
                .eq(OriginData::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("原始数据不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
