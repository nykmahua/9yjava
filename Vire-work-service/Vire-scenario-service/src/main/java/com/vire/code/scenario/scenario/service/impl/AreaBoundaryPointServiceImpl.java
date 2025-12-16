package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.AreaBoundaryPointCreateRequest;
import com.vire.code.scenario.scenario.entity.form.AreaBoundaryPointModifyRequest;
import com.vire.code.scenario.scenario.entity.model.AreaBoundaryPoint;
import com.vire.code.scenario.scenario.entity.vo.AreaBoundaryPointVo;
import com.vire.code.scenario.scenario.mapper.AreaBoundaryPointMapper;
import com.vire.code.scenario.scenario.service.IAreaBoundaryPointService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 区域边界点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:05
 */
@Service
public class AreaBoundaryPointServiceImpl extends ServiceImpl<AreaBoundaryPointMapper, AreaBoundaryPoint> implements IAreaBoundaryPointService {


}
