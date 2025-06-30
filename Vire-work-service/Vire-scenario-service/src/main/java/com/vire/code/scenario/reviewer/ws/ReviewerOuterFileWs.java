package com.vire.code.scenario.reviewer.ws;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.reviewer.entity.model.ReviewerOuterFile;
import com.vire.code.scenario.reviewer.excel.AirTrackRadar;
import com.vire.code.scenario.reviewer.excel.ExcelFactory;
import com.vire.code.scenario.reviewer.excel.ExcelListener;
import com.vire.code.scenario.reviewer.service.ReviewerOuterFileService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/2 17:57
 */
@Slf4j
@ExtensionMethod(WsUtil.class)
@ServerEndpoint("/ws/reviewerOuterData/")
@Component
public class ReviewerOuterFileWs {

    private static MinioFeignClient minioFeignClient;
    private static ReviewerOuterFileService reviewerOuterFileService;

    private static final int basicSpeed = 100;
    private static final String pageIdKey = "randomPageId";
    private static final Map<String, SessionRunInfo> sessionRunInfoMap = new HashMap<>();

    @PostConstruct
    public void init() {
        log.info("-----------------------回放WS初始化---------------------");
        minioFeignClient = SpringUtil.getBean(MinioFeignClient.class);
        reviewerOuterFileService = SpringUtil.getBean(ReviewerOuterFileService.class);
    }

    //----------------------连接内变量--------------------------
    private String cachePath;
    // 状态 初始化 -1, 开始 0, 暂停 1, 重播 2, 继续 3, 结束 4
    // INIT -> START
    // START -> PAUSE   START -> STOP   START -> REPLAY
    // PAUSE -> RESUME  PAUSE -> STOP
    // REPLAY -> START
    // RESUME -> PAUSE  RESUME -> STOP
    // STOP -> INIT
    private String state = "INIT";

    /**
     * 状态
     */
    private final String STATE_INIT = "INIT";
    private final String STATE_START = "START";
    private final String STATE_PAUSE = "PAUSE";
    private final String STATE_REPLAY = "REPLAY";
    private final String STATE_RESUME = "RESUME";
    private final String STATE_STOP = "STOP";


    @OnOpen
    public void onOpen(Session session) {
        Long reviewerOutDataId = session.getLongQueryParam("id", true);
        String pageId = session.getStringQueryParam(pageIdKey, false);
        if (StringUtils.isNotBlank(pageId)) {
            sessionRunInfoMap.put(pageId, new SessionRunInfo());
        }

        log.info("外场数据回放WS连接已建立,sessionId:{}, reviewerOutDataId:{}, pageId:{}", session.getId(), reviewerOutDataId, StringUtils.isBlank(pageId) ? "" : pageId);
        cachePath = LocalCacheUtil.genModelCommonCacheRandomPath("reviewer-replay");

        // 默认开始播放
        state = "START";
        new Thread(() -> {
            while (true) {
                if (!session.isOpen()) {
                    log.info("连接关闭, 线程退出, {}", Thread.currentThread().getName());
                    break;
                }
                if ("INIT".equals(state) || "PAUSE".equals(state)) {
                    continue;
                }
                try {
                    replay(session, reviewerOutDataId);
                } catch (Exception e) {
                    // state == 2, 进行重播
                    if (!"REPLAY".equals(state) && !"STOP".equals(state)) {
                        if (session.isOpen()) { // 未知异常，通知前端错误
                            ReviewerMessageData reviewerMessageData = new ReviewerMessageData();
                            reviewerMessageData.setType("REVIEWER_FAILED");
                            reviewerMessageData.setMsg(e.getMessage());
                            session.getAsyncRemote().sendText(JSON.toJSONString(reviewerMessageData));
                            state = "INIT"; // 初始化状态
                        }
                    }
                }
                if ("STOP".equals(state)) {
                    state = "INIT";
                }
                if ("REPLAY".equals(state)) {
                    state = "START";
                }
            }
        }, "replay-outer-file-" + session.getId()).start();
    }

    private void replay(Session session, Long reviewerOutDataId) {
        // 进行数据推进
        ReviewerOuterFile reviewerOuterFile = reviewerOuterFileService.getById(reviewerOutDataId);
        if (Objects.isNull(reviewerOuterFile)) {
            throw new ServiceException("数据不存在");
        }
        InputStream inputStream = minioFeignClient.downloadFile(reviewerOuterFile.getFileId());
        Path filePath = Paths.get(cachePath, UUID.fastUUID().toString(true));
        FileUtil.writeFromStream(inputStream, filePath.toFile());

        ExcelFactory.AirTrackRadarData airTrackRadarData = JSON.parseObject(reviewerOuterFile.getData(), ExcelFactory.AirTrackRadarData.class);
        double firstTime = airTrackRadarData.getFirstTime();
        double endTime = airTrackRadarData.getEndTime();
        int numberInGroup = airTrackRadarData.getNumberInGroup();

        List<AirTrackRadar> filterData = new ArrayList<>();
        Set<String> addedPlat = new HashSet<>();
        ExcelListener excelListener = new ExcelListener((dataList) -> {
            while ("PAUSE".equals(state)) {
                // 进行暂停状态, 持续空转
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    log.error("线程休眠失败", e);
                }
            }
            if ("REPLAY".equals(state)) {
                throw new ServiceException("进行重播");
            }
            if ("STOP".equals(state)) {
                throw new ServiceException("终止");
            }
            filterData.clear();
            addedPlat.clear();
            for (AirTrackRadar airTrackRadar : dataList) {
                if (!addedPlat.contains(airTrackRadar.getTrackId())) {
                    filterData.add(airTrackRadar);
                    addedPlat.add(airTrackRadar.getTrackId());
                }
            }
            if (session.isOpen()) {
                ReviewerMessageData reviewerMessageData = new ReviewerMessageData();
                reviewerMessageData.setEnd_time(endTime - firstTime);
                reviewerMessageData.setNow_time(filterData.get(0).time() - firstTime);
                reviewerMessageData.setMsg(filterData.stream().map(data -> new PlatformInfo(data.getTrackId(), data.getLatitude(), data.getLongitude(), data.getAltitude())).collect(Collectors.toList()));
                session.getAsyncRemote().sendText(JSON.toJSONString(reviewerMessageData));
            }
            try {
                Thread.sleep(getSleepTime(session));
            } catch (InterruptedException e) {
                log.error("线程休眠失败", e);
                throw new ServiceException("线程休眠异常");
            }
        }, numberInGroup);
        EasyExcel.read(filePath.toAbsolutePath().toString(), AirTrackRadar.class, excelListener).sheet(0).doRead();

        if (session.isOpen()) {
            ReviewerMessageData reviewerMessageData = new ReviewerMessageData();
            reviewerMessageData.setType("REVIEWER_COMPLETED");
            session.getAsyncRemote().sendText(JSON.toJSONString(reviewerMessageData));
        }

        state = "STOP";
        try {
            // 正常关闭
            session.close();
        } catch (IOException ignore) {
        }
    }

    private int getSleepTime(Session session) {
        SessionRunInfo sessionRunInfo = sessionRunInfoMap.get(session.getStringQueryParam(pageIdKey, false));
        if (Objects.nonNull(sessionRunInfo)) {
            return sessionRunInfo.sleepTime;
        }
        return basicSpeed;
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        log.info("收到消息, {}", message);
        JSONObject data = JSON.parseObject(message);
        Integer controlState = data.getInteger("type");
        if (Objects.nonNull(controlState)) {
            if (controlState == 0) { // 停止指令
                state = "PAUSE";
            } else if (controlState == 1) { // 恢复指令
                state = "RESUME";
            } else if (controlState == 2) { // 重播指令
                state = "REPLAY";
            }
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("外场数据回放WS连接已关闭，sessionId: {}, reason:{}", session.getId(), closeReason);

        // 清除缓存目录
        try {
            String pageId = session.getStringQueryParam(pageIdKey, false);
            if (StringUtils.isNotBlank(pageId)) {
                sessionRunInfoMap.remove(pageId);
            }

            ScenarioCacheUtil.safeCleanCache(cachePath);
        } catch (Exception e) {
            log.warn("清除外场数据回放缓存目录失败", e);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("外场数据回放WS连接出现错误，session: {}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * rate 0.2 0.5 1 2 5
     *
     * @param randomPageId
     * @param rate
     */
    public static void setRate(String randomPageId, double rate) {
        SessionRunInfo sessionRunInfo = sessionRunInfoMap.get(randomPageId);
        if (Objects.nonNull(sessionRunInfo)) {
            sessionRunInfo.sleepTime = (int) (basicSpeed / rate);
        }
    }

    @Data
    private static class ReviewerMessageData {
        private double end_time;
        private double now_time;
        private Object msg;
        private String type = "PLATFORMS_INFO";
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    private static class PlatformInfo {
        private String name;
        private String lat;
        private String lon;
        private String alt;
        private int domain = 2;
        private int state = 1;

        public PlatformInfo(String name, String lat, String lon, String alt) {
            this.name = name;
            this.lat = lat;
            this.lon = lon;
            this.alt = alt;
        }
    }

    @Data
    private static class SessionRunInfo {
        private int sleepTime = basicSpeed;
    }
}
