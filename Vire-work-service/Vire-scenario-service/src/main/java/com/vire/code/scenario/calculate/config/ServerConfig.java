package com.vire.code.scenario.calculate.config;

import java.util.logging.Logger;

/**
 * grpc服务端配置类
 *
 * @author vire
 * @date 2021/6/27 11:45
 */
public class ServerConfig {
    private static final Logger logger = Logger.getLogger(ServerConfig.class.getName());

//    private static Server server;
//
//    /**
//     * 端口号
//     */
//    private Integer port;
//
//    @Value("${grpc.server.port}")
//    public void setPort(Integer port) {
//        this.port = port;
//    }
//
//    /**
//     * @description: GRPC服务启动入口
//     * @author: vire
//     * @time: 2020/8/30 15:10
//     */
//    public void start() {
//        try {
//            server = ServerBuilder.forPort(port)
//                    .addService(new ServerService())
//                    .build()
//                    .start();
//        } catch (IOException e) {
//            e.printStackTrace(System.err);
//        }
//        logger.info("服务端已启动, 正在监听 " + port + "端口");
//        /**
//         * 这个方法的意思就是在jvm中增加一个关闭的钩子
//         * 当jvm关闭的时候会执行系统中已经设置的所有通过方法addShutdownHook添加的钩子
//         * 当系统执行完这些钩子后，jvm才会关闭
//         * 所以这些钩子可以在jvm关闭的时候进行内存清理、对象销毁等操作
//         */
//        Runtime.getRuntime().addShutdownHook(new Thread() {
//            @Override
//            public void run() {
//                System.err.println("*** 正在关闭GRPC服务端");
//                ServerConfig.this.stop();
//                System.err.println("*** GRPC服务端已关闭");
//            }
//        });
//        ServerConfig.this.blockUntilShutdown();
//    }
//
//    /**
//     * @description: 获取服务端服务
//     * @author: vire
//     * @time: 2021/6/27 15:10
//     */
//    public static Server getServer() {
//        return server;
//    }
//
//    /**
//     * @description: [GRPC服务停止]
//     * @return: com.effsim.main.service.GrpcStart
//     * @author: qinghuShi
//     * @time: 2020/8/30 15:10
//     */
//    private void stop() {
//        if (server != null) {
//            try {
//                server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
//            } catch (InterruptedException e) {
//                e.printStackTrace(System.err);
//            }
//        }
//    }
//
//    private void blockUntilShutdown() {
//        if (server != null) {
//            try {
//                server.awaitTermination();
//            } catch (InterruptedException e) {
//                e.printStackTrace(System.err);
//            }
//        }
//    }
//
//    class ServerService extends TestGreetingGrpc.TestGreetingImplBase {
//
//        @Override
//        public void getData(Request request, StreamObserver<Reply> response) {
//            Reply reply = Reply.newBuilder()
//                    .setMessage("请求服务成功")
//                    .setCode("0")
//                    .build();
//            response.onNext(reply);
//            response.onCompleted();
//        }
//    }
}
