package com.vire.code.task.init;

import com.vire.code.task.service.ITaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 13:39
 */
//@Component
public class TaskProcessTimeoutCheckInit implements ApplicationRunner {
    /**
     * 任务执行1小时超时
     */
    public static final long TIMEOUT = 60 * 60 * 1000;
    @Autowired
    private ThreadPoolTaskScheduler taskScheduler;

    @Autowired
    private ITaskService taskService;

    public static void main(String[] args) {
        System.out.println(System.currentTimeMillis());
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        taskScheduler.scheduleAtFixedRate(new CheckTaskExpire(taskService), 20 * 60 * 1000);
    }

    /**
     * 检查节点过期类
     */
    public static class CheckTaskExpire implements Runnable {

        private ITaskService taskService;

        public CheckTaskExpire(ITaskService taskService) {
            this.taskService = taskService;
        }

        @Override
        public void run() {
            long currentTimeMillis = System.currentTimeMillis();
            long previousTime = currentTimeMillis - TIMEOUT;
            taskService.removeProcessTimeoutTask(previousTime);
        }
    }
}
