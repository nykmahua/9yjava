package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.evaluate.entity.convert.IOriginDataInfoConvert;
import com.vire.code.evaluate.entity.form.OriginDataInfoCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataInfoModifyRequest;
import com.vire.code.evaluate.entity.form.OriginDataQueryRequest;
import com.vire.code.evaluate.entity.model.OriginDataInfo;
import com.vire.code.evaluate.entity.vo.OriginDataInfoVo;
import com.vire.code.evaluate.mapper.OriginDataInfoMapper;
import com.vire.code.evaluate.service.IOriginDataInfoService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 原始数据项信息服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Service
public class OriginDataInfoServiceImpl extends ServiceImpl<OriginDataInfoMapper, OriginDataInfo> implements IOriginDataInfoService {

    @Autowired
    private IOriginDataInfoConvert originDataInfoConvert;

    @Override
    public List<OriginDataInfoVo> getList(Long dataSetId) {
        LambdaQueryWrapper<OriginDataInfo> query = Wrappers.<OriginDataInfo>lambdaQuery().
                eq(OriginDataInfo::getDataSetId, dataSetId);

        List<OriginDataInfo> originDataInfoList = baseMapper.selectList(query);
        List<OriginDataInfoVo> originDataInfoVoList = originDataInfoList.stream()
                .map(e -> originDataInfoConvert.toVo(e))
                .collect(Collectors.toList());

        return originDataInfoVoList;
    }

    @Override
    public OriginDataInfoVo getById(Long id) {
        OriginDataInfo originDataInfo = baseMapper.selectById(id);
        if (originDataInfo == null) {
            throw new ServiceException("原始数据项信息不存在");
        }

        OriginDataInfoVo originDataInfoVo = originDataInfoConvert.toVo(originDataInfo);
        return originDataInfoVo;
    }

    @Override
    public Long create(OriginDataInfoCreateRequest request) {
        OriginDataInfo originDataInfo = originDataInfoConvert.toEntity(request);
        baseMapper.insert(originDataInfo);
        return originDataInfo.getId();
    }

    @Override
    public void modify(Long id, OriginDataInfoModifyRequest request) {
        requireExists(id);
        OriginDataInfo originDataInfo = originDataInfoConvert.toEntity(request);
        originDataInfo.setId(id);
        baseMapper.updateById(originDataInfo);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<OriginDataInfo> query = Wrappers.<OriginDataInfo>lambdaQuery()
                .eq(OriginDataInfo::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("原始数据项信息不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
