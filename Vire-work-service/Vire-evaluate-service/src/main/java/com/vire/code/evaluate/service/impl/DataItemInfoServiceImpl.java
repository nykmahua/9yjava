package com.vire.code.evaluate.service.impl;

import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.mapper.DataItemInfoMapper;
import com.vire.code.evaluate.service.IDataItemInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

}
