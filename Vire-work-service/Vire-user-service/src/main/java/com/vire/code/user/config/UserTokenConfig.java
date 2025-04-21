package com.vire.code.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/28 10:53
 */
@Component
@ConfigurationProperties(prefix = "user.token")
public class UserTokenConfig {

    private long expireTime = 5;

    /**
     * 返回毫秒数 * 60 * 1000
     * @return
     */
    public long getExpireTime() {
        return expireTime * 60 * 1000;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public Date getOneExpiredTime() {
        Date oldDate = new Date(System.currentTimeMillis() - getExpireTime());
        return oldDate;
    }

}
