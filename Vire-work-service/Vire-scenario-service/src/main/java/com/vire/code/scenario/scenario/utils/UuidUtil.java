package com.vire.code.scenario.scenario.utils;

import java.util.Random;

public class UuidUtil {

    public static Long uuid(){
        long current = System.currentTimeMillis();
        Random random = new Random();
        int id = random.nextInt(10000);
        return current + id;
    }
}
