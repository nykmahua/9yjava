package com.vire.code.scenario.scenario.utils;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class UuidUtil {

    public static Long uuid(){
        long current = System.currentTimeMillis();
        Random random = new Random();
        int id = random.nextInt(10000000);
        return current * 1000 + id;
    }

    public static void main(String[] args) {
        ArrayList<Integer> num = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            System.out.println(uuid());
            num.add(i);
        }
        System.out.println(num.size());
    }

}
