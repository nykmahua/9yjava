package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractVariadicFunction;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;

import java.util.Arrays;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/7/31 16:43
 */
public class AvgFunction extends AbstractVariadicFunction {
    @Override
    public AviatorObject variadicCall(Map<String, Object> map, AviatorObject... aviatorObjects) {
        if (aviatorObjects.length == 0) {
            throw new EeServiceException("平均数至少包含一个参数");
        }
        double res = Arrays.stream(aviatorObjects)
                .mapToDouble(o -> o.numberValue(map).doubleValue())
                .average()
                .orElseThrow(() -> new ArithmeticException("平均数计算错误"));
        return AviatorDouble.valueOf(res);
    }

    @Override
    public String getName() {
        return "math.avg";
    }
}
