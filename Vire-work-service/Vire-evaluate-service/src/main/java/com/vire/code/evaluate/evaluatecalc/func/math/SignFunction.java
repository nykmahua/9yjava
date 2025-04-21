package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;

import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/7/31 16:43
 */
public class SignFunction extends AbstractFunction {

    public SignFunction() {
    }

    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        double num = FunctionUtils.getNumberValue(arg1, env).doubleValue();
        double res = 0;
        if (num > 0) {
            res = 1;
        } else if (num < 0) {
            res = -1;
        }
        return new AviatorDouble(res);
    }

    public String getName() {
        return "math.sign";
    }
}
