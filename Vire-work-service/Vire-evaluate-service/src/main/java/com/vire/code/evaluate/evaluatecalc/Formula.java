package com.vire.code.evaluate.evaluatecalc;

import cn.hutool.core.io.FileUtil;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Expression;
import com.vire.code.base.utils.ExecUtil;
import com.vire.code.evaluate.config.AviatorFuncConfig;
import com.vire.code.evaluate.config.PythonConfig;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Formula {

    private static final Map<String, Double> GLOBAL_VARIABLES;

    static {
        GLOBAL_VARIABLES = new HashMap<>();
        GLOBAL_VARIABLES.put("e", Math.E);
        GLOBAL_VARIABLES.put("pi", Math.PI);
    }

    /**
     * 验证表达式正确性
     *
     * @param exp 表达式
     * @return 是否正确
     */
    public static boolean expVerify(String exp, List<String> variableNames) {
        boolean valid = true;
        try {
            List<String> expNames = AviatorEvaluator.compile("").getVariableNames();
            HashSet<String> nameSet = new HashSet<>(variableNames);
            nameSet.addAll(GLOBAL_VARIABLES.keySet());
            //公式中变量必须全部包含在variableNames中
            for (String expName : expNames) {
                boolean contains = nameSet.contains(expName);
                if (!contains) {
                    return false;
                }
            }
        } catch (Exception e) {
            //表达式预编译失败
            valid = false;
        }
        return valid;
    }

    /**
     * 计算表达式的值
     *
     * @param exp  表达式
     * @param data 数据
     * @return 结果
     */
    public static double calc(String exp, Map<String, Object> data) {
        HashMap<String, Object> map = new HashMap<>(GLOBAL_VARIABLES);
        map.putAll(data);
        Object res = AviatorEvaluator.execute(exp, map, true);
        if (res instanceof Number) {
            return ((Number) res).doubleValue();
        }
        throw new RuntimeException("计算错误");
    }

    public static double calcPython(String exp, Map<String, Object> data) {
        StringBuilder script = new StringBuilder();
        script.append(exp);
        script.append("\n");
        script.append("print(main(");
        int i = 0;
        for (String s : data.keySet()) {
            script.append(data.get(s));
            if (i != data.size() - 1) {
                script.append(",");
            }
            i++;
        }
        script.append("), end=\"\")");

        StringBuilder sb = new StringBuilder();
        String pythonBin = PythonConfig.getPythonBin();
        File file = null;
        try {
            file = FileUtil.createTempFile(".py", false);
            FileUtils.writeStringToFile(file, script.toString());

            String command = pythonBin + " " + file.getAbsolutePath();
            ExecUtil.exec(command, null, null, 60, "python", sb);

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("计算错误");
        } finally {
            if (file != null) {
                FileUtils.deleteQuietly(file);
            }
        }

        String result = sb.toString();
        String[] lines = StringUtils.split(result, "\n");
        result = lines[lines.length - 1 ];

        return Double.parseDouble(result);
    }

    /**
     * 计算表达式的值
     *
     * @param exp  表达式
     * @param data 数据
     * @return 结果
     */
    public static double calcOnePara(String exp, Object data) {
        Expression expression = AviatorEvaluator.compile(exp, true);
        List<String> names = expression.getVariableNames();
        if (names.size() == 0) {
            throw new EeServiceException("参数数量错误");
        }
        HashMap<String, Object> para = new HashMap<>(GLOBAL_VARIABLES);
        para.put(names.get(0), data);
        Object res = AviatorEvaluator.execute(exp, para, true);
        if (res instanceof Number) {
            return ((Number) res).doubleValue();
        }
        throw new RuntimeException("计算错误");
    }

    /**
     * 计算同一个表达式的多个值
     *
     * @param exp     表达式
     * @param mapList 数据
     * @return 结果列表
     */
    public static List<Double> calcList(String exp, List<Map<String, Object>> mapList) {
        Expression expression = AviatorEvaluator.compile(exp);
        return mapList.stream()
                .parallel()
                .map(m -> {
                    HashMap<String, Object> para = new HashMap<>(GLOBAL_VARIABLES);
                    para.putAll(m);
                    Object res = expression.execute(para);
                    if (res instanceof Number) {
                        return ((Number) res).doubleValue();
                    }
                    throw new RuntimeException("计算错误");
                })
                .collect(Collectors.toList());
    }

    /**
     * 提取表达式的变量值
     *
     * @param exp 表达式
     * @return 变量值
     */
    public static List<String> getVariableList(String exp) {
        if (StringUtils.isEmpty(exp)) {
            return new ArrayList<>();
        }
        Expression compile = AviatorEvaluator.compile(exp);
        return compile.getVariableFullNames().stream()
                .filter(name -> !GLOBAL_VARIABLES.containsKey(name))
                .collect(Collectors.toList());
    }

    public static void main(String[] args) {

        Map<String, Object> data = new HashMap<>();
        ArrayList<Double> list = new ArrayList<>();
        list.add(2d);
        list.add(1d);
        list.add(2.5d);
        list.add(3d);
        data.put("A", list);

        new AviatorFuncConfig().init();

        System.out.println(AviatorEvaluator.execute("3^2"));
        System.out.println(AviatorEvaluator.execute("25^0.5"));
        System.out.println(AviatorEvaluator.execute("ln(2.718)"));
        System.out.println(AviatorEvaluator.execute("sign(-3.3)"));
        System.out.println(AviatorEvaluator.execute("avg(3.3,5.5)"));
        System.out.println(AviatorEvaluator.execute("cosh(3.14)"));
        System.out.println(AviatorEvaluator.execute("sin(3.1415926)"));


        customOperator(data);

    }

    private static void customOperator(Map<String, Object> data) {
        System.out.println(Formula.calc("A[0]", data));
        System.out.println(Formula.calc("list.sum(A)", data));
        System.out.println(Formula.calc("-list.sum(A)", data));
        System.out.println(Formula.calc("reduce(A,lambda (a,b)->a*b end, 1)", data));
        System.out.println(Formula.calc("reduce(A,lambda (a,b)->a/b end, 1)", data));
        System.out.println(Formula.calc("reduce(A,lambda (a,b)->a+pow(b,2) end, 0)", data));
        System.out.println(Formula.calc("pow(reduce(A,lambda (a,b)->a+pow(b,2) end, 0),0.5)", data));
        System.out.println(Formula.calc("list.min(A)", data));
        System.out.println(Formula.calc("list.max(A)", data));
        System.out.println(Formula.calc("list.avg(A)", data));
    }


}
