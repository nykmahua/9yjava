package com.vire.code.evaluate.evaluatecalc.func.list;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Collection;
import java.util.Map;

/**
 * <p>
 * 集合数据中的求和
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/19 13:54
 */
public class ListSumFunc extends AbstractFunction {

    public ListSumFunc() {
    }

    @Override
    public String getName() {
        return "list.sum";
    }

    @SuppressWarnings("unchecked")
    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        Object object = FunctionUtils.getJavaObject(arg1, env);
        double sum = 0;
        if (object instanceof Collection) {
            for (Object o : ((Collection<Object>) object)) {
                if (o instanceof Double) {
                    sum += ((Double) o);
                } else {
                    return AviatorDouble.valueOf(0);
                }
            }
        }
        return AviatorDouble.valueOf(sum);
    }

}
