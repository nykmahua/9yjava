package com.vire.code.base.components;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * <p>
 *  应用上下文
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 15:20
 */
@Component
public class ApplicationContext implements ApplicationContextAware {
    private static org.springframework.context.ApplicationContext context;

    @Override
    public void setApplicationContext(org.springframework.context.ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }
    public static <T> T getBean(Class<T> beanType){
        return context.getBean(beanType);
    }
    public static org.springframework.context.ApplicationContext getContext(){
        return context;
    }

}
