package com.vire.code.behavior.utils;

public class StrUtil {


    public static Integer ChineseToNumber(String chinese){

        int sum = 0;
        for (char c : chinese.toCharArray()) {
            sum += Character.getNumericValue(c);

        }
        return sum;
    }



}
