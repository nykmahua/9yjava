//package com.vire.code.behavior.config;
//
//import cn.hutool.core.date.DateUtil;
//import com.baomidou.mybatisplus.annotation.FieldFill;
//import com.baomidou.mybatisplus.annotation.TableField;
//import com.vire.code.base.utils.LoginUtil;
//import com.vire.code.handler.PoMetaObjectHandler;
//import org.apache.ibatis.reflection.MetaObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Component;
//
//import java.lang.reflect.Field;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.Date;
//import java.util.List;
//import java.util.Objects;
//
///**
// * 设置数据库插入时的默认值
// *
// * @author vire
// * @date 2021/3/11 0011 16:38
// */
//@Component
//public class VireMetaObjectHandler extends PoMetaObjectHandler {
//    private static final Logger log = LoggerFactory.getLogger(VireMetaObjectHandler.class);
//
//    public static final List<String> fillFields = Arrays.asList("createdBy", "updatedBy");
//    public static final List<String> dateFillFields = Arrays.asList("createdTime", "updatedTime");
//
//
//    @Override
//    public void insertFill(MetaObject metaObject) {
//        Object originalObject = metaObject.getOriginalObject();
//        Field[] fields = originalObject.getClass().getDeclaredFields();
//        for (Field field : fields) {
//            field.setAccessible(true);
//            TableField annotation = field.getAnnotation(TableField.class);
//            if (Objects.isNull(annotation)) {
//                continue;
//            }
//            FieldFill fill = annotation.fill();
//            String insertFieldName = field.getName();
//            if (fill != FieldFill.INSERT && fill != FieldFill.INSERT_UPDATE) {
//                continue;
//            }
//            Object object = this.getFieldValByName(insertFieldName, metaObject);
//            if (Objects.nonNull(object)) {
//                // 已存在值, 不赋值
//                continue;
//            }
//            if (metaObject.getSetterType(insertFieldName).equals(LocalDateTime.class)) {
//                this.setFieldValByName(insertFieldName, LocalDateTime.now(), metaObject);
//            } else if (metaObject.getSetterType(insertFieldName).equals(LocalDate.class)) {
//                this.setFieldValByName(insertFieldName, LocalDate.now(), metaObject);
//            } else if (metaObject.getSetterType(insertFieldName).equals(Date.class)) {
//                this.setFieldValByName(insertFieldName, new Date(System.currentTimeMillis()), metaObject);
//            } else if (metaObject.getSetterType(insertFieldName).equals(Long.class)) {
//                // 给userId赋值, 暂时不处理
//                if (fillFields.contains(insertFieldName)) {
//                    this.setFieldValByName(insertFieldName, LoginUtil.currentUserId(), metaObject);
//                }
//            } else if (metaObject.getSetterType(insertFieldName).equals(String.class)) {
//                // 给userId赋值, 暂时不处理
//                if (fillFields.contains(insertFieldName)) {
//                    this.setFieldValByName(insertFieldName, LoginUtil.currentUserId() + "", metaObject);
//                }
//                if (dateFillFields.contains(insertFieldName)) {
//                    this.setFieldValByName(insertFieldName, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"), metaObject);
//                }
//            }
//        }
//    }
//
//    @Override
//    public void updateFill(MetaObject metaObject) {
//        Object originalObject = metaObject.getOriginalObject();
//        Field[] fields = originalObject.getClass().getDeclaredFields();
//        for (Field field : fields) {
//            field.setAccessible(true);
//            TableField annotation = field.getAnnotation(TableField.class);
//            if (Objects.isNull(annotation)) {
//                continue;
//            }
//            FieldFill fill = annotation.fill();
//            String updateFieldName = field.getName();
//            if (fill != FieldFill.UPDATE && fill != FieldFill.INSERT_UPDATE) {
//                continue;
//            }
//            Object object = this.getFieldValByName(updateFieldName, metaObject);
//            if (Objects.nonNull(object)) {
//                // 已存在值, 不赋值
//                continue;
//            }
//            if (metaObject.getSetterType(updateFieldName).equals(LocalDateTime.class)) {
//                this.setFieldValByName(updateFieldName, LocalDateTime.now(), metaObject);
//            } else if (metaObject.getSetterType(updateFieldName).equals(LocalDate.class)) {
//                this.setFieldValByName(updateFieldName, LocalDate.now(), metaObject);
//            } else if (metaObject.getSetterType(updateFieldName).equals(Date.class)) {
//                this.setFieldValByName(updateFieldName, new Date(System.currentTimeMillis()), metaObject);
//            } else if (metaObject.getSetterType(updateFieldName).equals(Long.class)) {
//                // 给userId赋值, 暂时不处理
//                if (fillFields.contains(updateFieldName)) {
//                    this.setFieldValByName(updateFieldName, LoginUtil.currentUserId(), metaObject);
//                }
//            } else if (metaObject.getSetterType(updateFieldName).equals(String.class)) {
//                // 给userId赋值, 暂时不处理
//                if (fillFields.contains(updateFieldName)) {
//                    this.setFieldValByName(updateFieldName, LoginUtil.currentUserId() + "", metaObject);
//                }
//                if (dateFillFields.contains(updateFieldName)) {
//                    this.setFieldValByName(updateFieldName, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"), metaObject);
//                }
//            }
//        }
//    }
//}
