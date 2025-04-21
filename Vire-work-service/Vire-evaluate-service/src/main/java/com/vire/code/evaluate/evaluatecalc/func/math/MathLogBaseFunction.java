package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Map;

/**
 * 以任意数为底的对数
 *
 * @author limeijin@vire.cn
 * @since 2024/7/31 16:35
 */
public class MathLogBaseFunction extends AbstractFunction {
    @Override
    public String getName() {
        return "math.log";
    }

    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1, AviatorObject arg2) {
        Number base = FunctionUtils.getNumberValue(arg1, env);
        Number num = FunctionUtils.getNumberValue(arg2, env);
        return new AviatorDouble(Math.log(num.doubleValue()) / Math.log(base.doubleValue()));
    }
}
