package com.vire.code.scenario.module.init;

import com.vire.code.scenario.module.utils.LocalCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/25 10:38
 */
@Component
@Slf4j
public class ModelLibraryCacheRemoveRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.debug("清除所有平台的临时目录");
        // 程序启动时, 清除所有模型相关临时目录，不清楚模型库缓存目录
        LocalCacheUtil.clearLocalPlatformCache();
        LocalCacheUtil.clearCommonCache();
    }
}
