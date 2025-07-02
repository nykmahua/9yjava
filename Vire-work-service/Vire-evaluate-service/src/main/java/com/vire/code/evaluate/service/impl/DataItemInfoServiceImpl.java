package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.mapper.DataItemInfoMapper;
import com.vire.code.evaluate.service.IDataItemInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 评估数据项信息 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class DataItemInfoServiceImpl extends ServiceImpl<DataItemInfoMapper, DataItemInfo> implements IDataItemInfoService {

    @Resource
    private DataItemInfoMapper infoMapper;

    @Autowired
    private IDataItemInfoService dataItemInfoService;


    @Override
    public Result<String> addDataItemInfo(DataItemInfo info) {
        if (ObjectUtils.isEmpty(info)) {
            return Result.fail("请检查参数");
        }


        try {
            infoMapper.insert(info);
            return Result.success();
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }

    }

    @Override
    public Result<String> updataItemInfo(DataItemInfo info) {
        if (ObjectUtils.isEmpty(info)) {
            return Result.fail("请检查参数");
        }
        try {
            LambdaQueryWrapper<DataItemInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DataItemInfo::getId, info.getId());
            DataItemInfo one = getOne(wrapper);
            if (ObjectUtils.isEmpty(one)) {
                return Result.fail("没有参数");
            }
            infoMapper.updateById(info);
            return Result.success();
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<String> deleteDataItemById(String id) {
        LambdaQueryWrapper<DataItemInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DataItemInfo::getId, id);
        /*DataItemInfo one = getOne(wrapper);
        if (ObjectUtils.isEmpty(one)) {
            return Result.fail("没有该数据");
        }*/
        try {
            infoMapper.deleteById(id);
//            dataItemInfoService.removeById(id);
//            remove(wrapper);
            return Result.success();
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

}
