package com.vire.code.scenario.calculate.config;//package com.vire.code.scenario.calculate.config;
//
//import com.google.common.util.concurrent.ThreadFactoryBuilder;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import io.grpc.ConnectivityState;
//import io.grpc.ManagedChannel;
//import io.grpc.ManagedChannelBuilder;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.scheduling.annotation.Scheduled;
//
//import java.util.concurrent.*;
//import java.util.logging.Logger;
//
///**
// * grpc客户端配置类
// *
// * @author vire
// * @date 2021/6/27 11:45
// */
////@Configuration
//public class ClientConfig {
//
//    private static final Logger logger = Logger.getLogger(ClientConfig.class.getName());
//
//    private static ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("heartbeats-task-run-poll_%d").build();
//
//    private static ExecutorService pool = new ThreadPoolExecutor(1, 10, 0L,
//            TimeUnit.MILLISECONDS, new LinkedBlockingDeque<Runnable>(1024), namedThreadFactory, new ThreadPoolExecutor.AbortPolicy());
//
//    /**
//     * ip地址
//     */
//    private static String host;
//
//    /**
//     * 端口号
//     */
//    private static Integer port;
//
//
//    @Value("${grpc.client.host}")
//    public void setHost(String host) {
//        ClientConfig.host = host;
//    }
//
//    @Value("${grpc.client.port}")
//    public void setPort(Integer port) {
//        ClientConfig.port = port;
//    }
//
//    private ManagedChannel channel;
//
//    /**
//     * 开启客户端     *
//     *
//     * @author vire
//     * @date 2021/6/27 11:45
//     */
//    @Bean
//    public ManagedChannel getManagedChannel() {
//        channel = ManagedChannelBuilder.forAddress(host, port)
//                .usePlaintext()
//                .build();
//        logger.info("GRPC客户端服务已启动, 正在监听 " + port + "端口");
////        SimulationResultEnum.writeToFile(DateUtil.getNowTime() + " : " + "系统启动!");
//        /**
//         * 这个方法的意思就是在jvm中增加一个关闭的钩子
//         * 当jvm关闭的时候会执行系统中已经设置的所有通过方法addShutdownHook添加的钩子
//         * 当系统执行完这些钩子后，jvm才会关闭
//         * 所以这些钩子可以在jvm关闭的时候进行内存清理、对象销毁等操作
//         */
//        Runtime.getRuntime().addShutdownHook(new Thread() {
//            @Override
//            public void run() {
//                System.err.println("*** 正在关闭GRPC客户端");
//                ClientConfig.this.stop();
//                System.err.println("*** GRPC客户端已关闭");
//            }
//        });
//        return channel;
//    }
//
//    /**
//     * getGson
//     * @return
//     */
//    @Bean
//    public Gson getGson() {
//        Gson gson = new GsonBuilder()
//                .serializeSpecialFloatingPointValues()
//                .disableHtmlEscaping()
//                .enableComplexMapKeySerialization()
//                .setLenient()
//                .setPrettyPrinting()
//                .create();
//        return gson;
//    }
//
//    /**
//     * 关闭客户端
//     *
//     * @author vire
//     * @date 2021/6/27 11:45
//     */
//    public void stop() {
//        try {
//            this.getManagedChannel().shutdown().awaitTermination(30, TimeUnit.SECONDS);
//        } catch (InterruptedException e) {
//            e.printStackTrace(System.err);
//        }
//    }
//
//    @Scheduled(cron = "0/5 * * * * ?")
//    public void execute() {
//        pool.execute(new HeartbeatsTaskServiceImpl());
//    }
//
//
//    /**
//     * 心跳检查
//     *
//     * @author vire
//     * @date 2021/11/3 23:05
//     */
//    class HeartbeatsTaskServiceImpl implements Runnable {
//
//        @Override
//        public void run() {
//            ConnectivityState state = channel.getState(Boolean.TRUE);
//            if (channel.isShutdown() || channel.isTerminated() || state == ConnectivityState.SHUTDOWN) {
//                logger.info("服务已断开, 服务状态 " + state.name() + ", 服务地址" + host + ", 监听 " + port + "端口");
//            } else if (state == ConnectivityState.TRANSIENT_FAILURE) {
//                logger.info("服务链接故障, 服务地址" + host + ", 监听 " + port + "端口");
//            } else if (state == ConnectivityState.CONNECTING) {
//                logger.info("正在重链。。。。, 服务地址" + host + ", 正在监听 " + port + "端口");
//            }else if (state == ConnectivityState.READY) {
//                logger.info("链接正常。。。。, 服务地址" + host + ", 正在监听 " + port + "端口");
//            }
//        }
//    }
//}
