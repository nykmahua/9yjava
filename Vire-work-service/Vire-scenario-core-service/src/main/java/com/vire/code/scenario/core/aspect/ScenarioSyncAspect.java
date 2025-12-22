//package com.vire.code.scenario.core.aspect;
//
//import cn.hutool.core.util.ObjectUtil;
//import com.vire.code.exception.ServiceException;
//import com.vire.code.scenario.core.constans.CommConstants;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.reflect.MethodSignature;
//import org.springframework.context.expression.MethodBasedEvaluationContext;
//import org.springframework.core.DefaultParameterNameDiscoverer;
//import org.springframework.expression.EvaluationContext;
//import org.springframework.expression.ExpressionParser;
//import org.springframework.expression.spel.standard.SpelExpressionParser;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.beans.PropertyDescriptor;
//import java.lang.reflect.Method;
//
//
//@Aspect
//@Component
//public class ScenarioSyncAspect {
//
//    @Resource
//    private IScenarioSyncMinioService scenarioSyncMinioService;
//
//    private final ExpressionParser parser = new SpelExpressionParser();
//
//    @Around("@annotation(sync)")
//    public Object around(ProceedingJoinPoint pjp,ScenarioSync sync) throws Throwable {
//        Long scenarioId = getScenarioId(pjp,sync);
//        scenarioSyncMinioService.editSync(scenarioId, CommConstants.NO_SYNC);
//        return pjp.proceed();
//    }
//
//    private Long getScenarioId(ProceedingJoinPoint pjp,ScenarioSync sync) {
//        Object value = resolveValue(pjp, sync.value());
//        if (ObjectUtil.isNull(value)) {
//            throw new ServiceException("获取想定编辑ID失败");
//        }
//        return Long.valueOf(value.toString());
//    }
//
//    private Object resolveValue(ProceedingJoinPoint pjp,String expr) {
//        Object[] args = pjp.getArgs();
//
//        if (expr.startsWith("#arg")) {
//            int index = Integer.parseInt(expr.substring(4));
//            return args[index];
//        }
//
//        if (args.length == 1) {
//            Object arg = args[0];
//            if (isSimpleType(arg)) {
//                return arg;
//            }
//            return readProperty(arg,expr);
//        }
//
//        return parseBySpell(pjp,expr);
//    }
//
//    private Object parseBySpell(ProceedingJoinPoint pjp, String expr) {
//        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
//        EvaluationContext context = new MethodBasedEvaluationContext(null,method,pjp.getArgs(),new DefaultParameterNameDiscoverer());
//        return parser.parseExpression(expr).getValue(context);
//    }
//
//    private Object readProperty(Object target,String field) {
//        try {
//            PropertyDescriptor pd = new PropertyDescriptor(field,target.getClass());
//            return pd.getReadMethod().invoke(target);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    private boolean isSimpleType(Object obj) {
//        return obj instanceof String
//                || obj instanceof Number
//                || obj instanceof Boolean;
//    }
//}
