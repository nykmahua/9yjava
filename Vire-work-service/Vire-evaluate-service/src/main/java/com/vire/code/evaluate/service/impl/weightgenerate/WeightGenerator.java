package com.vire.code.evaluate.service.impl.weightgenerate;

import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.DoubleStream;

/**
 * <p>
 * 权重生成类
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/16 17:09
 */
public class WeightGenerator {
//    public static void main(String[] args) {
////        double[][] matrix = new double[][]{
////                {1, 1, 1},
////                {1, 1, 1},
////                {1, 1, 1},
////        };
////        double[][] matrix = new double[][]{
////                {1, 2, 2},
////                {1 / 2.0, 1, 1},
////                {1 / 2.0, 1, 1},
////        };
//        double[][] matrix = new double[][]{
//                {1, 6, 9},
//                {1 / 6.0, 1, 1},
//                {1 / 9.0, 1, 1},
//        };
//        double[] ahp = useAHP(matrix);
//        System.out.println(Arrays.toString(ahp));
//
//        double[] a = {0.5, 0.8};
//        double[] c = {0.7, 0.3};
//        double[][] d = new double[][]{
//                {1, 0.8},
//                {0.31, 1}
//        };
//        double[] adc = useADC(a, c, d);
//        System.out.println(Arrays.toString(adc));
//
//    }

    private static final double ZERO = 0.0000001;

    /**
     * AHP权重计算
     */
    public static double[] useAHP(double[][] matrix) {

        int n = matrix.length;

        Array2DRowRealMatrix realMatrix = new Array2DRowRealMatrix(matrix);
        double[] weights = getPseudoEigenVectors(realMatrix);

        //计算特征值分解
        EigenDecomposition ed = new EigenDecomposition(realMatrix);
        double[] eigenvalues = ed.getRealEigenvalues();
        //找出最大特征值
        double maxEigen = Arrays.stream(eigenvalues)
                .max()
                .orElseThrow(() -> new EeServiceException("计算最大特征值错误"));

        if (n < 3) {
            return weights;
        }

        //一致性检验
        double CI = (maxEigen - n) / (n - 1);
        double RI = getConsistencyValue(n);    //此值查表获取
        double CR = CI / RI;
        if (Math.abs(CI) < ZERO || CR < 0.1) {
            //有效矩阵，vecEigenVector向量值依次为权重配比
            return weights;
        } else {
            throw new EeServiceException("无效矩阵，一致性检验失败！");
        }
    }

    private static double[] getPseudoEigenVectors(Array2DRowRealMatrix matrix) {
        double[] vecEigenVectorTmp = new double[matrix.getColumnDimension()];
        double[] vecEigenVector = new double[matrix.getColumnDimension()];

        if (matrix.getRowDimension() == matrix.getColumnDimension()) {
            //计算特征值分解
            EigenDecomposition ed = new EigenDecomposition(matrix);

            RealMatrix v = ed.getV();
            RealMatrix d = ed.getD();
            //求最大特征根所在列
            int col;
            double[] vecEigenValue = new double[matrix.getColumnDimension()];
            for (int i = 0; i < matrix.getColumnDimension(); ++i) {
                vecEigenValue[i] = d.getEntry(i, i);
            }
            col = getColumnMaxVector(vecEigenValue);
            //特征向量
            for (int i = 0; i < matrix.getColumnDimension(); ++i) {
                vecEigenVectorTmp[i] = v.getEntry(i, col);
            }
        }
        //特征向量和为1处理
        double sumTmp = 0, sum_1 = 0;
        for (double v : vecEigenVectorTmp) {
            sumTmp += v;
        }
        for (int i = 0; i < vecEigenVectorTmp.length - 1; ++i) {
            double weight = vecEigenVectorTmp[i] / sumTmp;
            weight = (int) (weight * 100 + 0.5) / 100.0;
            sum_1 += weight;
            vecEigenVector[i] = weight;
        }
        vecEigenVector[vecEigenVectorTmp.length - 1] = 1 - sum_1;

        return vecEigenVector;
    }


    private static int getColumnMaxVector(double[] vec) {
        int col = 0;
        double max = vec[0];
        for (int i = 0; i < vec.length; ++i) {
            if (vec[i] > max) {
                max = vec[i];
                col = i;
            }
        }
        return col;
    }

    private static double getConsistencyValue(int n) {
        double RI;
        if (1 == n || 2 == n)
            RI = 0;
        else if (3 == n)
            RI = 0.58;
        else if (4 == n)
            RI = 0.90;
        else if (5 == n)
            RI = 1.12;
        else if (6 == n)
            RI = 1.24;
        else if (7 == n)
            RI = 1.32;
        else if (8 == n)
            RI = 1.41;
        else if (9 == n)
            RI = 1.45;
        else if (10 == n)
            RI = 1.49;
        else
            RI = 1.51;
        return RI;
    }


    /**
     * ADC权重计算
     */
    public static double[] useADC(double[] vecA, double[] vecC, double[][] vecVecD) {
        assert vecA.length == vecC.length;
        assert vecVecD.length == vecVecD[0].length;

        int num = vecA.length;

        for (int i = 0; i < num; i++) {
            double tmp = 0.0;
            for (int j = 0; j < num; j++) {
                tmp += vecVecD[i][j] * vecC[j];
            }
            vecC[i] = tmp;
        }

        for (int i = 0; i < num; i++) {
            vecA[i] = vecA[i] * vecC[i];
        }

        //和为1处理，保留小数点后4位
//        double sum = sumOfAbs(vecA);
        double sum = DoubleStream.of(vecA)
                .map(Math::abs)
                .sum();
        double sumTmp = 0.0;
        for (int i = 0; i < num - 1; i++) {
            double value = vecA[i] / sum;
            value = ((int) (value * 100)) / 100.0;
            sumTmp += value;
            vecA[i] = value;
        }
        vecA[num - 1] = 1 - sumTmp;
        return vecA;
    }

    /**
     * 按节点数平均分配权重
     *
     * @param num    节点数
     * @param remain 预留可分配权重
     */
    public static List<BigDecimal> useAvg(int num, BigDecimal remain) {
        if (num <= 0) {
            return new ArrayList<>();
        }
        //保留两位小数
        int scale = 2;
        BigDecimal minStep = BigDecimal.ONE.movePointLeft(scale);
        BigDecimal decimal = remain.setScale(scale, RoundingMode.HALF_UP);

        BigDecimal weight = decimal.divide(BigDecimal.valueOf(num), RoundingMode.DOWN);
        BigDecimal remainder = remain.subtract(weight.multiply(BigDecimal.valueOf(num)));
        int steps = remainder.divideToIntegralValue(minStep).intValue();

        List<BigDecimal> list = new java.util.ArrayList<>(num);
        list.addAll(Collections.nCopies(steps, weight.add(minStep)));
        list.addAll(Collections.nCopies(num - steps, weight));
        return list;
    }

    /**
     * 按节点数平均分配权重
     *
     * @param num 节点数
     */
    public static List<BigDecimal> useAvg(int num) {
        return useAvg(num, BigDecimal.ONE);
    }
}
