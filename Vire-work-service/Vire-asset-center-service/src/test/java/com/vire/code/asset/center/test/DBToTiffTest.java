package com.vire.code.asset.center.test;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.model.EnvironmentCnData;
import com.vire.code.asset.center.service.IEnvironmentCnDataService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(properties = {
        "spring.cloud.nacos.config.enabled=false",
        "spring.cloud.nacos.discovery.enabled=false"
})
@ActiveProfiles("local_xk")
public class DBToTiffTest {

    // 注入你的服务
    @Resource
    private IEnvironmentCnDataService environmentCnDataService;

    // 网格尺寸（固定为全球 0.25° 分辨率）
    private static final int WIDTH = 1440;
    private static final int HEIGHT = 721;

    /**
     * 🔥 核心方法：生成温度、湿度、含水量三张 TIFF
     */
    private static final int PAGE_SIZE = 5000; // 每次查5000条（安全不爆内存）

    @Test
    public void generateAllTiff() {
        try {
            // ===================== 1. 创建3张图 =====================
            BufferedImage tempImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            BufferedImage humiImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            BufferedImage waterImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);

            Graphics2D gTemp = tempImg.createGraphics();
            Graphics2D gHumi = humiImg.createGraphics();
            Graphics2D gWater = waterImg.createGraphics();

            // 透明背景
            gTemp.setColor(new Color(0, 0, 0, 0));
            gHumi.setColor(new Color(0, 0, 0, 0));
            gWater.setColor(new Color(0, 0, 0, 0));
            gTemp.fillRect(0, 0, WIDTH, HEIGHT);
            gHumi.fillRect(0, 0, WIDTH, HEIGHT);
            gWater.fillRect(0, 0, WIDTH, HEIGHT);

            // ===================== 2. 分页流式读取 =====================
            long current = 1;
            while (true) {

                IPage<EnvironmentCnData> page = environmentCnDataService.page(
                        new Page<>(current++, PAGE_SIZE),
                        new LambdaQueryWrapper<EnvironmentCnData>()
                                .select(
                                        EnvironmentCnData::getLongitude,
                                        EnvironmentCnData::getLatitude,
                                        EnvironmentCnData::getAirTemperature,
                                        EnvironmentCnData::getHumidity,
                                        EnvironmentCnData::getWaterContent
                                )
                                .orderByAsc(EnvironmentCnData::getId) // 必须排序！
                );

                List<EnvironmentCnData> list = page.getRecords();
                if (CollUtil.isEmpty(list)) break;

                // ===================== 绘制像素 =====================
                for (EnvironmentCnData data : list) {
                    double lon = data.getLongitude().doubleValue();
                    double lat = data.getLatitude().doubleValue();



                    double temp = data.getAirTemperature().doubleValue();
                    double humi = data.getHumidity().doubleValue();
                    double water = data.getWaterContent().doubleValue();

                    // 经纬度 → 图片坐标
                    int x = (int) ((lon + 180) * WIDTH / 360);
                    int y = (int) ((90 - lat) * HEIGHT / 180);

                    if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) continue;

                    // 温度
                    gTemp.setColor(getTempColor(temp));
                    gTemp.fillRect(x, y, 1, 1);

                    // 湿度
                    gHumi.setColor(getHumiColor(humi));
                    gHumi.fillRect(x, y, 1, 1);

                    // 含水量
                    gWater.setColor(getWaterColor(water));
                    gWater.fillRect(x, y, 1, 1);
                }

                System.out.println("✅ 已处理：" + page.getCurrent() * PAGE_SIZE + " 条");
            }

            // ===================== 输出 TIFF =====================
            ImageIO.write(tempImg, "TIFF", new File("D:\\file\\tif\\temp.tif"));
            ImageIO.write(humiImg, "TIFF", new File("D:\\file\\tif\\humidity.tif"));
            ImageIO.write(waterImg, "TIFF", new File("D:\\file\\tif\\water_content.tif"));

            System.out.println("🎉 全部 3 张 TIFF 生成完成！");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== 颜色映射 =====================
    private Color getTempColor(double t) {
        if (t < -20) return new Color(0, 0, 100);
        if (t < -10) return new Color(0, 0, 255);
        if (t < 0) return new Color(0, 150, 255);
        if (t < 10) return new Color(0, 255, 255);
        if (t < 20) return new Color(0, 255, 0);
        if (t < 28) return new Color(255, 255, 0);
        if (t < 35) return new Color(255, 150, 0);
        return new Color(255, 0, 0);
    }

    private Color getHumiColor(double h) {
        if (h < 20) return new Color(245, 245, 245);
        if (h < 40) return new Color(180, 220, 250);
        if (h < 60) return new Color(100, 180, 250);
        if (h < 80) return new Color(50, 120, 255);
        return new Color(0, 80, 255);
    }

    private Color getWaterColor(double w) {
        if (w < 0.01) return new Color(0, 0, 0, 0);
        if (w < 0.1) return new Color(200, 250, 255);
        if (w < 0.3) return new Color(100, 200, 255);
        if (w < 0.5) return new Color(50, 150, 255);
        return new Color(0, 100, 255);
    }
}
