package com.vire.code.asset.center;

import cn.hutool.core.date.DateTime;
import com.vire.code.asset.center.entity.model.EnvironmentCnData;
import com.vire.code.asset.center.service.IEnvironmentCnDataService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import ucar.ma2.Array;
import ucar.ma2.Index;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(properties = {
        "spring.cloud.nacos.config.enabled=false",
        "spring.cloud.nacos.discovery.enabled=false"
})
@ActiveProfiles("local_xk")
public class ApiTest {

    public static final Integer BATCH_SIZE = 500;

    @Resource
    private IEnvironmentCnDataService environmentCnDataService;

    @Test
    public void parseAvgTemperatureToDB() {
        String ncPath = "D:\\vire\\file\\evn\\平均温度.nc";

        try (NetcdfFile ncFile = NetcdfFile.open(ncPath)) {

            Variable latVar = ncFile.findVariable("lat");
            Variable lonVar = ncFile.findVariable("lon");
            Variable tempVar = ncFile.findVariable("t");

            Array latArray = latVar.read();
            Array lonArray = lonVar.read();
            Array tempArray = tempVar.read();

            int latSize = (int) latVar.getSize();
            int lonSize = (int) lonVar.getSize();

            List<EnvironmentCnData> result = new ArrayList<>();

            for (int latIdx = 0; latIdx < latSize; latIdx++) {
                double lat = latArray.getDouble(latIdx);

                for (int lonIdx = 0; lonIdx < lonSize; lonIdx++) {
                    double lon = lonArray.getDouble(lonIdx);
                    float temp = tempArray.getFloat(latIdx * lonSize + lonIdx);

                    // NaN 直接设为 0
                    if (Float.isNaN(temp)) {
                        temp = 0.0f;
                    }

                    // ====================== 关键修改：和 Python 完全一致 ======================
                    // 1. 保留 2 位小数（Python 输出就是 2 位）
                    // 2. 不四舍五入乱改！
                    double tempFinal = new BigDecimal(Float.toString(temp))
                            .setScale(2, RoundingMode.HALF_UP)
                            .doubleValue();

                    // ====================== 输出对比 ======================
                    System.out.printf("纬度: %.2f\t经度: %.2f\t温度: %.2f ℃\n",
                            lat, lon, tempFinal);

//                    addEnvironmentData(lon, lat, tempFinal,0, result);

                    if (result.size() >= BATCH_SIZE) {
                        environmentCnDataService.saveBatch(result);
                        result.clear();
                    }
                }
            }

            if (!result.isEmpty()) {
                environmentCnDataService.saveBatch(result);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addEnvironmentData(double lon,double lat,double temp,double waterContent,double humi,int height,List<EnvironmentCnData> result) {
        EnvironmentCnData envData = new EnvironmentCnData();
        envData.setLatitude(BigDecimal.valueOf(lat));
        envData.setLongitude(BigDecimal.valueOf(lon));
        envData.setAirTemperature(BigDecimal.valueOf(temp));
        envData.setWaterContent(BigDecimal.valueOf(waterContent));
        envData.setHumidity(BigDecimal.valueOf(humi));
        envData.setAltitude(new BigDecimal(height));
        result.add(envData);
    }

    public static final String NC_PATH = "D:\\vire\\file\\evn\\3ccb826fe8b16f6e18183959bddb98b0.nc";

    @Test
    public void parseToDatabase() {
        try (NetcdfFile nc = NetcdfFiles.open(NC_PATH)) {

            // 1. 读取基础维度
            Variable levelVar = nc.findVariable("pressure_level");
            Variable latVar = nc.findVariable("latitude");
            Variable lonVar = nc.findVariable("longitude");

            // 2. 读取气象数据
            Variable tVar = nc.findVariable("t");   // 温度
            Variable rVar = nc.findVariable("r");   // 湿度
            Variable crwcVar = nc.findVariable("crwc"); // 雨水含量

            // 3. 获取尺寸
            int nLevel = (int) levelVar.getSize();
            int nLat = (int) latVar.getSize();
            int nLon = (int) lonVar.getSize();

            // 4. 一次性读取全部数据（你的文件很小，完全安全）
            Array levelArr = levelVar.read();
            Array latArr = latVar.read();
            Array lonArr = lonVar.read();

            Array tData = tVar.read();
            Array rData = rVar.read();
            Array wcData = crwcVar.read();

            Index index = tData.getIndex();

            // 用来装结果
            List<EnvironmentCnData> result = new ArrayList<>();

            // ==============================================
            // 核心：只遍历 高度 → 纬度 → 经度（你要的三维）
            // ==============================================
            for (int lev = 0; lev < nLevel; lev++) {
                double hpa = levelArr.getDouble(lev);
                int height = hpaToMeter((int) hpa); // 高度转米

                for (int lat = 0; lat < nLat; lat++) {
                    double latitude = latArr.getDouble(lat);

                    for (int lon = 0; lon < nLon; lon++) {
                        double longitude = lonArr.getDouble(lon);

                        // ✅ 经度修正：0-360 → -180~180
                        if (longitude > 180) {
                            longitude -= 360;
                        }

                        // 取值：time固定为0
                        float tempK = tData.getFloat(index.set(0, lev, lat, lon));
                        float rh = rData.getFloat(index.set(0, lev, lat, lon));
                        float crwc = wcData.getFloat(index.set(0, lev, lat, lon));

                        // 处理数据
                        double temp = Float.isNaN(tempK) ? 0 : tempK - 273.15f;
                        double humidity = Float.isNaN(rh) ? 0 : rh;
                        double water = Float.isNaN(crwc) ? 0 : crwc;

                        // 封装你要的字段
                        addEnvironmentData(longitude,latitude,temp,water,humidity,height,result);

                        if (result.size() >= BATCH_SIZE) {
                            environmentCnDataService.saveBatch(result);
                            result.clear();
                        }
                    }
                }
            }
            if (!result.isEmpty()) {
                environmentCnDataService.saveBatch(result);
            }

            System.out.println("解析完成！总条数：" + result.size());
            System.out.println("第一条数据：" + result.get(0));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int hpaToMeter(int hpa) {
        switch (hpa) {
            case 1000: return 0;
            case 975: return 250;
            case 950: return 500;
            case 925: return 750;
            case 900: return 1000;
            case 875: return 1250;
            case 850: return 1500;
            case 825: return 1750;
            case 800: return 2000;
            case 775: return 2250;
            case 750: return 2500;
            case 700: return 3000;
            case 650: return 3500;
            case 600: return 4200;
            case 550: return 4900;
            case 500: return 5500;
            case 450: return 6000;
            case 400: return 6700;
            case 350: return 7400;
            case 300: return 9000;
            case 250: return 10400;
            case 225: return 11000;
            case 200: return 12000;
            case 175: return 13000;
            case 150: return 14000;
            case 125: return 15000;
            case 100: return 16000;
            case 70: return 18000;
            case 50: return 20600;
            case 30: return 23800;
            case 20: return 26500;
            case 10: return 31000;
            case 7: return 34000;
            case 5: return 36500;
            case 3: return 40000;
            case 2: return 43000;
            case 1: return 48000;
            default: return 0;
        }
    }

    // ====================== 时间转换工具类 ======================
    private DateTime convertHoursToDate(double hoursSince1900Or1970) {
        // ERA5 时间格式：hours since 1970-01-01 00:00:00
        long millis = (long) (hoursSince1900Or1970 * 3600 * 1000);
        return new DateTime(millis);
    }
}
