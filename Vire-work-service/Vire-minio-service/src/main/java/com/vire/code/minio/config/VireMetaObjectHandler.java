package com.vire.code.minio.config;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.handler.PoMetaObjectHandler;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 设置数据库插入时的默认值
 *
 * @author vire
 * @date 2021/3/11 0011 16:38
 */
@Component
public class VireMetaObjectHandler extends PoMetaObjectHandler {

    @Override
    public String getCurrentUserName() {
        Long userId = LoginUtil.currentUserId();
        if (Objects.isNull(userId)) {
            return super.getCurrentUserName();
        }
        return userId.toString();
    }

}
