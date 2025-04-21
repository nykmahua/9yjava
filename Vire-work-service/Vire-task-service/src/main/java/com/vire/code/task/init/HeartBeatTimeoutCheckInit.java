package com.vire.code.task.init;

import com.vire.code.task.service.INodeService;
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
@Component
public class HeartBeatTimeoutCheckInit implements ApplicationRunner {

    public static final long TIMEOUT = 2 * 60 * 1000;

    @Autowired
    private ThreadPoolTaskScheduler taskScheduler;

    @Autowired
    private INodeService nodeService;
    @Autowired
    private ITaskService taskService;

    public static void main(String[] args) {
        System.out.println(System.currentTimeMillis());
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        taskScheduler.scheduleAtFixedRate(new CheckTaskExpire(nodeService, taskService), 30000);
    }

    /**
     * 检查节点过期类
     */
    public static class CheckTaskExpire implements Runnable {

        private INodeService nodeService;
        private ITaskService taskService;

        public CheckTaskExpire(INodeService nodeService, ITaskService taskService) {
            this.nodeService = nodeService;
            this.taskService = taskService;
        }

        @Override
        public void run() {
            long currentTimeMillis = System.currentTimeMillis();
            long previousTime = currentTimeMillis - TIMEOUT;
            nodeService.removeTimeoutNode(previousTime);
            taskService.removeHeartBeatTimeoutTask(previousTime);
        }
    }
}
