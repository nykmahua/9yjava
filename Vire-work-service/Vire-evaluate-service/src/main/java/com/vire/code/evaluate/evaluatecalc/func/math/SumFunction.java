package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractVariadicFunction;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Arrays;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/7/31 16:43
 */
public class SumFunction extends AbstractVariadicFunction {
    @Override
    public AviatorObject variadicCall(Map<String, Object> map, AviatorObject... aviatorObjects) {
        double res = Arrays.stream(aviatorObjects)
                .mapToDouble(o -> o.numberValue(map).doubleValue())
                .sum();
        return AviatorDouble.valueOf(res);
    }

    @Override
    public String getName() {
        return "math.sum";
    }
}
