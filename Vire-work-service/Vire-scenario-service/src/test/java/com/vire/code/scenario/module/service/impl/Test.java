package com.vire.code.scenario.module.service.impl;

import java.util.concurrent.Semaphore;

/**
 * 测试AQS共享锁的队列机制
 */
public class Test {

    public static void main(String[] args) throws Exception {
        Semaphore semaphore = new Semaphore(5);

        semaphore.acquire(2);
        semaphore.acquire(2);

        new Thread(() -> {
            try {
                semaphore.acquire(1);
                Thread.sleep(2000);
                System.out.println("1 run");
                semaphore.release(1);
            } catch (Exception e) {

            }
        }, "Thread1").start();

        Thread.sleep(500);
        new Thread(() -> {
            try {
                semaphore.acquire(2);
                Thread.sleep(2000);
                System.out.println("2 run");
                semaphore.release(2);
            } catch (Exception e) {

            }
        }, "Thread2").start();

        Thread.sleep(100);
        new Thread(() -> {
            try {
                semaphore.acquire(1);
                Thread.sleep(2000);
                System.out.println("3 run");
                semaphore.release(1);
            } catch (Exception e) {

            }
        }, "Thread3").start();
    }
}
