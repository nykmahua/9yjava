package com.vire.code.evaluate.config;

import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.AviatorEvaluatorInstance;
import com.googlecode.aviator.lexer.token.OperatorType;
import com.googlecode.aviator.runtime.function.math.*;
import com.googlecode.aviator.runtime.function.seq.SeqMaxFunction;
import com.googlecode.aviator.runtime.function.seq.SeqMinFunction;
import com.googlecode.aviator.runtime.function.seq.SeqReduceFunction;
import com.googlecode.aviator.runtime.function.system.MaxFunction;
import com.googlecode.aviator.runtime.function.system.MinFunction;
import com.vire.code.evaluate.evaluatecalc.func.list.ListAvgFunc;
import com.vire.code.evaluate.evaluatecalc.func.list.ListMidFunc;
import com.vire.code.evaluate.evaluatecalc.func.list.ListSumFunc;
import com.vire.code.evaluate.evaluatecalc.func.math.*;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/19 14:07
 */
@Configuration
public class AviatorFuncConfig {

    @PostConstruct
    public void init() {
        AviatorEvaluatorInstance instance = AviatorEvaluator.getInstance();

        instance.getFuncMap().clear();

        //列表函数
        instance.addFunction(new ListSumFunc());
        instance.addFunction(new ListAvgFunc());
        instance.addFunction(new ListMidFunc());
        instance.addFunction("list.max", new SeqMaxFunction());
        instance.addFunction("list.min", new SeqMinFunction());
        instance.addFunction(new SeqReduceFunction());

        //添加普通函数
        instance.addFunction("sin", new MathSinFunction());
        instance.addFunction("cos", new MathCosFunction());
        instance.addFunction("tan", new MathTanFunction());
        instance.addFunction("asin", new AsinFunction());
        instance.addFunction("acos", new AcosFunction());
        instance.addFunction("atan", new AtanFunction());
        instance.addFunction("sinh", new SinhFunction());
        instance.addFunction("cosh", new CoshFunction());
        instance.addFunction("tanh", new TanhFunction());
        instance.addFunction("asinh", new AsinhFunction());
        instance.addFunction("acosh", new AcoshFunction());
        instance.addFunction("atanh", new AtanhFunction());
        instance.addFunction("log2", new MathLog2Function());
        instance.addFunction("log10", new MathLog10Function());
        instance.addFunction("log", new MathLogBaseFunction());
        instance.addFunction("ln", new MathLogFunction());
        instance.addFunction("exp", new ExpFunction());
        instance.addFunction("sqrt", new MathSqrtFunction());
        instance.addFunction("sign", new SignFunction());
        instance.addFunction("rint", new MathRoundFunction());
        instance.addFunction("abs", new MathAbsFunction());
        instance.addFunction("min", new MinFunction());
        instance.addFunction("max", new MaxFunction());
        instance.addFunction("sum", new SumFunction());
        instance.addFunction("avg", new AvgFunction());
        instance.addFunction("pow", new MathPowFunction());

        //重载^为幂运算
        instance.addOpFunction(OperatorType.BIT_XOR, new MathPowFunction());
    }

}
