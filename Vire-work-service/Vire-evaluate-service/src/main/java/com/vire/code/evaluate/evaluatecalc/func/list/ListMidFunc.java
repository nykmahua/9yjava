package com.vire.code.evaluate.evaluatecalc.func.list;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 计算list收尾中间值
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/24 16:03
 */
@SuppressWarnings("unchecked")
public class ListMidFunc extends AbstractFunction {
    @Override
    public String getName() {
        return "list.mid";
    }

    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        Object object = FunctionUtils.getJavaObject(arg1, env);
        if (object instanceof List) {
            List<Double> list = (List<Double>) object;
            if (list.size() == 0) {
                return AviatorDouble.valueOf(0);
            }
            if (list.size() == 1) {
                return AviatorDouble.valueOf(list.get(0));
            }
            Double start = list.get(0);
            Double end = list.get(list.size() - 1);
            return AviatorDouble.valueOf((start + end) / 2);
        }
        return super.call(env, arg1);
    }
}
