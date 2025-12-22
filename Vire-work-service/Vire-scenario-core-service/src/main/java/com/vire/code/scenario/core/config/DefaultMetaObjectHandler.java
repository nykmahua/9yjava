package com.vire.code.scenario.core.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class DefaultMetaObjectHandler implements MetaObjectHandler {


    @Override
    public void insertFill(MetaObject metaObject) {
        if (Objects.nonNull(metaObject) && metaObject.getOriginalObject() instanceof BaseEntity) {
            BaseEntity baseEntity = (BaseEntity)metaObject.getOriginalObject();

            LocalDateTime current = LocalDateTime.now();
            if (Objects.isNull(baseEntity.getCreatedTime())) {
                baseEntity.setCreatedTime(current);
            }
            if (Objects.isNull(baseEntity.getUpdatedTime())) {
                baseEntity.setUpdatedTime(current);
            }
            Long userId = LoginUtil.currentUserId();
            if (Objects.nonNull(userId) && Objects.isNull(baseEntity.getCreatedBy())) {
                baseEntity.setCreatedBy(userId.toString());
            }
            if (Objects.nonNull(userId) && Objects.isNull(baseEntity.getUpdatedBy())) {
                baseEntity.setUpdatedBy(userId.toString());
            }
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Object modifyTime = getFieldValByName("updatedTime",metaObject);
        if (Objects.isNull(modifyTime)) {
            setFieldValByName("updatedTime",LocalDateTime.now(),metaObject);
        }

        Object modifier = getFieldValByName("updatedBy",metaObject);
        Long userId = LoginUtil.currentUserId();
        if (Objects.nonNull(userId) && Objects.isNull(modifier)) {
            setFieldValByName("updatedBy",userId.toString(),metaObject);
        }
    }
}
