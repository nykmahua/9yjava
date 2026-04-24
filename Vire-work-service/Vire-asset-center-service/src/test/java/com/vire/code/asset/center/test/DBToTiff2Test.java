package com.vire.code.asset.center.test;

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
import java.io.IOException;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(properties = {
        "spring.cloud.nacos.config.enabled=false",
        "spring.cloud.nacos.discovery.enabled=false"
})
@ActiveProfiles("local_xk")
public class DBToTiff2Test {

    @Resource
    private IEnvironmentCnDataService environmentCnDataService;

    // 全球标准网格
    private static final int WIDTH = 1440;
    private static final int HEIGHT = 721;
    // 测试分页大小
    private static final int PAGE_SIZE = 2000;

    /**
     * 测试专用：只生成中国区域，快速验证瓦片+叠加可行性
     */
    @Test
    public void testGenerateTiff() {
        try {
            // 1. 创建3张透明底图画布
            BufferedImage tempImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            BufferedImage humiImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            BufferedImage waterImg = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);

            Graphics2D gTemp = tempImg.createGraphics();
            Graphics2D gHumi = humiImg.createGraphics();
            Graphics2D gWater = waterImg.createGraphics();

            // 初始化全透明
            gTemp.setBackground(new Color(0,0,0,0));
            gHumi.setBackground(new Color(0,0,0,0));
            gWater.setBackground(new Color(0,0,0,0));
            gTemp.clearRect(0, 0, WIDTH, HEIGHT);
            gHumi.clearRect(0, 0, WIDTH, HEIGHT);
            gWater.clearRect(0, 0, WIDTH, HEIGHT);

            // 2. 只查询【中国范围】 快速测试
            LambdaQueryWrapper<EnvironmentCnData> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(
                    EnvironmentCnData::getLongitude,
                    EnvironmentCnData::getLatitude,
                    EnvironmentCnData::getAirTemperature,
                    EnvironmentCnData::getHumidity,
                    EnvironmentCnData::getWaterContent
            );
            // 中国经纬度范围
            wrapper.ge(EnvironmentCnData::getLongitude, 73.0);
            wrapper.le(EnvironmentCnData::getLongitude, 135.0);
            wrapper.ge(EnvironmentCnData::getLatitude, 18.0);
            wrapper.le(EnvironmentCnData::getLatitude, 54.0);
            wrapper.orderByAsc(EnvironmentCnData::getId);

            long pageNum = 1;
            while (true) {
                IPage<EnvironmentCnData> page = environmentCnDataService.page(new Page<>(pageNum, PAGE_SIZE), wrapper);
                if (page.getRecords().isEmpty()) {
                    break;
                }

                // 遍历画图
                for (EnvironmentCnData data : page.getRecords()) {
                    double lon = data.getLongitude().doubleValue();
                    double lat = data.getLatitude().doubleValue();

                    // 经纬度转画布像素坐标（核心公式 完全标准）
                    int x = (int) ((lon + 180) * 1440.0 / 360.0);
                    int y = (int) ((90.0 - lat) * 721.0 / 180.0);

                    if(x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT){
                        continue;
                    }

                    // 温度
                    double temp = data.getAirTemperature().doubleValue();
                    gTemp.setColor(getTempColor(temp));
                    gTemp.fillRect(x, y, 1, 1);

                    // 湿度
                    double humi = data.getHumidity().doubleValue();
                    gHumi.setColor(getHumiColor(humi));
                    gHumi.fillRect(x, y, 1, 1);

                    // 含水量
                    double water = data.getWaterContent().doubleValue();
                    gWater.setColor(getWaterColor(water));
                    gWater.fillRect(x, y, 1, 1);
                }
                System.out.println("已处理测试分页：" + pageNum);
                pageNum++;
            }

            // 3. 输出测试tif
            File outDir = new File("D:/weather_test/");
            if(!outDir.exists()){
                outDir.mkdirs();
            }
            ImageIO.write(tempImg, "png", new File("D:/weather_test/test_temp.tif"));
            ImageIO.write(humiImg, "png", new File("D:/weather_test/test_humi.tif"));
            ImageIO.write(waterImg, "png", new File("D:/weather_test/test_water.tif"));

            System.out.println("✅ 测试TIF生成完成，路径：D:/weather_test/");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 温度色标
    private Color getTempColor(double t){
        if(t < -10) return new Color(0, 50, 255);
        if(t < 0)   return new Color(0, 180, 255);
        if(t < 15)  return new Color(0, 255, 180);
        if(t < 25)  return new Color(255, 255, 0);
        if(t < 35)  return new Color(255, 120, 0);
        return new Color(255, 0, 0);
    }

    // 湿度色标
    private Color getHumiColor(double h){
        if(h < 30) return new Color(230,230,230,0);
        if(h < 60) return new Color(100, 160, 255, 180);
        return new Color(0, 80, 200, 200);
    }

    // 含水量 透明优先
    private Color getWaterColor(double w){
        if(w < 0.02) return new Color(0,0,0,0);
        return new Color(0, 200, 255, 150);
    }


    @Test
    /**
     * 从数据库查询【北京区域】数据 → 生成 TIFF
     */
    public void generateBeijingTiff() {
        try {
            // ====================== 固定：图片格式必须用 INT_ARGB 透明底 ======================
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();

            // 强制背景透明
            g.setComposite(AlphaComposite.Src);
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            // ====================== 查询北京数据 ======================
            LambdaQueryWrapper<EnvironmentCnData> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(
                    EnvironmentCnData::getLongitude,
                    EnvironmentCnData::getLatitude,
                    EnvironmentCnData::getAirTemperature
            );
            wrapper.ge(EnvironmentCnData::getLongitude, 115.5);
            wrapper.le(EnvironmentCnData::getLongitude, 117.5);
            wrapper.ge(EnvironmentCnData::getLatitude, 39.5);
            wrapper.le(EnvironmentCnData::getLatitude, 41.5);

            long page = 1;
            while (true) {
                IPage<EnvironmentCnData> iPage = environmentCnDataService.page(new Page<>(page++, PAGE_SIZE), wrapper);
                if (iPage.getRecords().isEmpty()) break;

                for (EnvironmentCnData data : iPage.getRecords()) {
                    double lon = data.getLongitude().doubleValue();
                    double lat = data.getLatitude().doubleValue();
                    double temp = data.getAirTemperature().doubleValue();

                    int x = (int) ((lon + 180) * WIDTH / 360.0);
                    int y = (int) ((90 - lat) * HEIGHT / 180.0);

                    // ====================== 修复：画 4x4 大圆点！颜色完全不透明！======================
                    g.setColor(getTempColor0(temp));
                    g.fillRect(x - 1, y - 1, 3, 3); // 画大点，看得见！
                }
            }
            g.dispose();

            // 输出 TIFF
            File dir = new File("D:/weather_test/");
            dir.mkdirs();
            File tiffFile = new File(dir, "beijing_fix.tif");
            ImageIO.write(image, "TIFF", tiffFile);

            System.out.println("✅ 修复版 TIFF 生成成功：" + tiffFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====================== 修复：完全不透明颜色！======================
    private Color getTempColor0(double t) {
        if (t < -10) return Color.BLUE;
        if (t < 0) return Color.CYAN;
        if (t < 15) return Color.GREEN;
        if (t < 25) return Color.YELLOW;
        if (t < 35) return Color.ORANGE;
        return Color.RED;
    }
}
