package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.module.entity.model.ModelOperationLog;
import com.vire.code.scenario.module.mapper.ModelOperationLogMapper;
import com.vire.code.scenario.module.service.IModelOperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-03-28 10:47:18
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ModelOperationLogServiceImpl extends ServiceImpl<ModelOperationLogMapper, ModelOperationLog> implements IModelOperationLogService {

}
