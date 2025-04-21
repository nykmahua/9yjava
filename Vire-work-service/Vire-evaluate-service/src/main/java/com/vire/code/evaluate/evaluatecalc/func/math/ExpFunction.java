package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Map;

/**
 * e的x次方
 * @author limeijin@vire.cn
 * @since 2024/7/31 15:26
 */
public class ExpFunction extends AbstractFunction {

    public ExpFunction() {
    }

    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        Number num = FunctionUtils.getNumberValue(arg1, env);
        return new AviatorDouble(Math.exp(num.doubleValue()));
    }

    public String getName() {
        return "math.exp";
    }
}
