package com.vire.code.scenario.scenario.service.provider;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.model.TroopFormationPlatformInfo;
import com.vire.code.scenario.scenario.mapper.TroopFormationPlatformInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:44
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class TroopFormationPlatformInfoProvider
        extends ServiceImpl<TroopFormationPlatformInfoMapper, TroopFormationPlatformInfo> {

}
