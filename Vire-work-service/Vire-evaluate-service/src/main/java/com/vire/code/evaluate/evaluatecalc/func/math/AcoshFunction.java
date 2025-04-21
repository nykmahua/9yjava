package com.vire.code.evaluate.evaluatecalc.func.math;

import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorDouble;
import com.googlecode.aviator.runtime.type.AviatorObject;
import org.apache.commons.math3.util.FastMath;

import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/7/31 16:43
 */
public class AcoshFunction extends AbstractFunction {

    public AcoshFunction() {
    }

    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        Number num = FunctionUtils.getNumberValue(arg1, env);
        return new AviatorDouble(FastMath.acosh(num.doubleValue()));
    }

    public String getName() {
        return "math.acosh";
    }
}
