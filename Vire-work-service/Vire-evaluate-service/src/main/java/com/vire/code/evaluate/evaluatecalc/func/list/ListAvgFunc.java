package com.vire.code.evaluate.evaluatecalc.func.list;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Collection;
import java.util.Map;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/23 8:45
 */
@SuppressWarnings("unchecked")
public class ListAvgFunc extends AbstractFunction {
    @Override
    public String getName() {
        return "list.avg";
    }

    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        Object object = FunctionUtils.getJavaObject(arg1, env);
        double avg = 0;
        if (object instanceof Collection) {
            double sum = 0;
            Collection<Object> collection = (Collection<Object>) object;
            for (Object o : collection) {
                if (o instanceof Double) {
                    sum += ((Double) o);
                } else {
                    return AviatorDouble.valueOf(0);
                }
            }
            avg = sum / collection.size();
        }
        return AviatorDouble.valueOf(avg);
    }

}
