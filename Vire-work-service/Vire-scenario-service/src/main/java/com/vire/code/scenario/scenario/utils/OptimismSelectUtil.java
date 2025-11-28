package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.exception.ServiceException;
import javafx.geometry.Point3D;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.*;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

public class OptimismSelectUtil {
    private static final double R_EARTH = 6371008.8D;
    private static final double ANGLE = 0.2D;
    public static final double PI = 3.1415926535897932384626433832795D;
    // WGS84 -> UTM Zone 33N
    private static final CoordinateConverter converter = new CoordinateConverter("EPSG:4326", "EPSG:3857");
    private static final Map<String, ElevationInterpolator> elevationServices = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        double radarLng = 120.88590;
        double radarLat = 23.43575;
        double radarHeight = 800;
        double radarRadius = 5000;

        String data = FileUtil.readString("D:\\workspace_lhr\\tmp\\demData.txt", Charset.defaultCharset());
        DemData demData = JSON.parseObject(data, DemData.class);
        demData.setLayer("taihai_30m_dem");

        // 计算最佳摆放点
        RadarSearchResult radar1 = new RadarSearchResult();
        radar1.setRadius(radarRadius);
        radar1.setHeight(radarHeight);
        RadarSearchResult radar2 = new RadarSearchResult();
        radar2.setRadius(radarRadius);
        radar2.setHeight(radarHeight);
        search(demData, radar1, radar2);
        System.out.println("radar1:" + radar1.getLongitude() + " " + radar1.getLatitude());
        System.out.println("radar2:" + radar2.getLongitude() + " " + radar2.getLatitude());
    }

    @Data
    public static class RadarSearchResult {
        private double longitude;
        private double latitude;
        private double height;
        private double radius;
        private List<List<Double>> data;
    }

    /**
     * 寻优布局
     *
     * @param demData 高程数据，包含左上角顶点，高程数据
     * @param radar1  第一个雷达(输出)
     * @param radar2  第二个雷达(输出)
     * @throws Exception
     */
    public static void search(DemData demData, RadarSearchResult radar1, RadarSearchResult radar2) throws Exception {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("计算点位");
        Coordinate rectangleLeftPoint = new Coordinate(demData.getPositions().get(0).getLongitude(), demData.getPositions().get(0).getLatitude());

        ElevationInterpolator elevationService = OptimismSelectUtil.elevationServices.get(demData.getLayer());
        if (elevationService == null) {
            String defaultAddress = "http://localhost:8088/freexserver";
            String freexserverAddress = defaultAddress;
            try {
                freexserverAddress = ApplicationContext.getContext().getEnvironment().getProperty("freexserver.address", defaultAddress);
            } catch (Exception ignore) {
            }
            elevationService = new ElevationInterpolator(freexserverAddress, demData.getLayer());
            elevationServices.put(demData.getLayer(), elevationService);
        }
        LineOfSightAnalyzer lineOfSightAnalyzer = new LineOfSightAnalyzer(elevationService);

        searchOpt(rectangleLeftPoint, demData.getWidth(), demData.getHeight(), lineOfSightAnalyzer, radar1, radar2);
        stopWatch.stop();
        stopWatch.start("计算凹陷");
        radarPoints(demData, radar1, radar2, "D:\\workspace_lhr\\tmp\\index_html_radar.html", lineOfSightAnalyzer);
        stopWatch.stop();
        System.out.println(stopWatch.prettyPrint());
    }

    private static void radarPoints(DemData demData, RadarSearchResult radar1, RadarSearchResult radar2, String fileName, LineOfSightAnalyzer lineOfSightAnalyzer) throws Exception {
        List<List<Double>> radar1Data = OptimismSelectUtil.radarPointCollection(radar1.getLongitude(), radar1.getLatitude(), radar1.getRadius(), radar1.getHeight(), lineOfSightAnalyzer);
        radar1.data = radar1Data;
//        double[] center1Data = new double[3];
//        center1Data[0] = radar1.getX();
//        center1Data[1] = radar1.getY();
//        center1Data[2] = radarHeight;

        List<List<Double>> radar2Data = OptimismSelectUtil.radarPointCollection(radar2.getLongitude(), radar2.getLatitude(), radar2.getRadius(), radar2.getHeight(), lineOfSightAnalyzer);
        radar2.data = radar1Data;
//        double[] center2Data = new double[3];
//        center2Data[0] = radar2.getX();
//        center2Data[1] = radar2.getY();
//        center2Data[2] = radarHeight;
//        output(JSON.toJSONString(radar1Data), JSON.toJSONString(center1Data), JSON.toJSONString(radar2Data), JSON.toJSONString(center2Data), fileName);
    }

    public static void output(String radar1Data, String center1Data, String radar2Data, String center2Data, String fileName) {
        String content1 = "<!doctype html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\" />\n" +
                "    <link rel=\"icon\" type=\"image/svg+xml\" href=\"/vite.svg\" />\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n" +
                "    <title>cesium</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <script src=\"/public/data.js\"></script>\n" +
                "    <script src=\"http://192.168.20.101:8080/femap/FreeXOnline.js\"></script>\n" +
                "<div id=\"container\" style=\"width: 1000px;height:1000px\"></div>\n" +
                "<script>\n";
        String template = "    const data1 = %s\n" +
                "    const center1 = %s\n" +
                "    const data2 = %s\n" +
                "    const center2 = %s\n";
        String content2 = "/**\n" +
                " * 受扰雷达范围\n" +
                " * @class JammedRangeManager\n" +
                " */\n" +
                "class JammedRangeManager {\n" +
                "  constructor(earth3d) {\n" +
                "    this.earth3d = earth3d;\n" +
                "    this.primitivesMap = {}\n" +
                "    this.primitiveMap = []\n" +
                "    this.rotationMap = {}\n" +
                "  }\n" +
                "\n" +
                "  /**\n" +
                "   * 渲染受扰雷达\n" +
                "   * @param data\n" +
                "   * @param data.platformId 平台ID\n" +
                "   * @param data.radarId 平台ID\n" +
                "   * @param data.antennaId 天线ID\n" +
                "   * @param data.antennaData 天线数据\n" +
                "   */\n" +
                "    render(data) {\n" +
                "        data.antennaId = \"jammedRange_\" + data.antennaId;\n" +
                "        const oldPrimitives = this.getAll().filter((item) => item.id === data.antennaId);\n" +
                "        oldPrimitives.forEach((item) => this.earth3d.scene.primitives.remove(item));\n" +
                "\n" +
                "        const platform = this.earth3d.earthSituationManager.getEntityById(data.platformId);\n" +
                "        const position = Cesium.Cartesian3.fromDegrees(...platform.target.position);\n" +
                "        const rotation = [\n" +
                "            platform.target?.rotation?.[0] || 0,\n" +
                "            platform.target?.rotation?.[1] || 0,\n" +
                "            platform.target?.rotation?.[2] || 0\n" +
                "        ];\n" +
                "        const hpr = new Cesium.HeadingPitchRoll(\n" +
                "            Cesium.Math.toRadians(rotation[0] - 90),\n" +
                "            Cesium.Math.toRadians(rotation[1]),\n" +
                "            Cesium.Math.toRadians(rotation[2])\n" +
                "        );\n" +
                "        const modelMatrix = Cesium.Transforms.headingPitchRollToFixedFrame(position, hpr);\n" +
                "        const geometries = this.createBufferGeometries(data.antennaData);\n" +
                "        geometries.forEach((geometry) => {\n" +
                "            const primitive = this.earth3d.scene.primitives.add(\n" +
                "                new Cesium.Primitive({\n" +
                "                    geometryInstances: new Cesium.GeometryInstance({ geometry, modelMatrix, id: data.antennaId }),\n" +
                "                    appearance: new Cesium.PerInstanceColorAppearance({ flat: true, translucent: true }),\n" +
                "                    asynchronous: false,\n" +
                "                    allowPicking: false\n" +
                "                })\n" +
                "            );\n" +
                "            primitive.type = \"jammedRangePrimitive\";\n" +
                "            primitive.id = data.antennaId;\n" +
                "            primitive.radarId = data.radarId;\n" +
                "            primitive.platformId = data.platformId;\n" +
                "            this.primitiveMap.push(primitive);\n" +
                "        });\n" +
                "\n" +
                "        this.primitivesMap[data.platformId] = [\n" +
                "            ...new Set((this.primitivesMap[data.platformId] || []).concat(data.antennaId))\n" +
                "        ];\n" +
                "    }\n" +
                "\n" +
                "    demo(data, center) { \n" +
                "      const modelMatrix = Cesium.Transforms.eastNorthUpToFixedFrame(Cesium.Cartesian3.fromDegrees(...center))\n" +
                "      const geometries = this.createBufferGeometries(data);\n" +
                "        geometries.forEach((geometry) => {\n" +
                "            const primitive = this.earth3d.scene.primitives.add(\n" +
                "                new Cesium.Primitive({\n" +
                "                    geometryInstances: new Cesium.GeometryInstance({ geometry, modelMatrix }),\n" +
                "                    appearance: new Cesium.PerInstanceColorAppearance({ flat: true, translucent: true }),\n" +
                "                    asynchronous: false,\n" +
                "                    allowPicking: false\n" +
                "                })\n" +
                "            );\n" +
                "            // primitive.type = \"jammedRangePrimitive\";\n" +
                "            // primitive.id = data.antennaId;\n" +
                "            // primitive.radarId = data.radarId;\n" +
                "            // primitive.platformId = data.platformId;\n" +
                "            // this.primitiveMap.push(primitive);\n" +
                "        });\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 根据天线模型数据创建自定义缓冲几何体\n" +
                "   * @param data 雷达包络数据\n" +
                "   */\n" +
                "    createBufferGeometries(data) {\n" +
                "        console.log(data)\n" +
                "        const lineList = []; // 纬线数组\n" +
                "        data.forEach((item) => {\n" +
                "            item = [...item];\n" +
                "            item[0] = Math.round(Number(item[0]) * 10) / 10\n" +
                "            item[1] = Math.round(Number(item[1]) * 10) / 10\n" +
                "            item[2] = Number(item[2]);\n" +
                "            item[0] = item[0] < 0 ? 360 + item[0] : item[0];\n" +
                "            item[1] = 90 - item[1];\n" +
                "\n" +
                "            const xyzObj = this.degrees2xyz(item[0], item[1], item[2]);\n" +
                "\n" +
                "            const latIndex = lineList.findIndex((i) => i.lat === xyzObj.elevation);\n" +
                "            if (latIndex > -1) {\n" +
                "                lineList[latIndex].points.push(xyzObj);\n" +
                "            } else {\n" +
                "                lineList.push({ lat: xyzObj.elevation, points: [xyzObj] });\n" +
                "            }\n" +
                "        });\n" +
                "\n" +
                "        // 根据纬线数据绘制面\n" +
                "        const positions = []; // 面顶点集合\n" +
                "        const fColors = []; // 面顶点颜色\n" +
                "        const fIndices = []; // 三角形面顶点索引\n" +
                "        const vColors = []; // 线顶点颜色\n" +
                "        const vIndices = []; // 线顶点索引\n" +
                "        const color = \"rgba(1, 183, 9, 0.3)\"; // 边线颜色\n" +
                "        const outlineColor = \"rgba(0, 255, 0, 1)\"; // 球面颜色\n" +
                "        let fColor = Cesium.Color.fromCssColorString(color);\n" +
                "        fColor = [\n" +
                "            Cesium.Color.floatToByte(fColor.red),\n" +
                "            Cesium.Color.floatToByte(fColor.green),\n" +
                "            Cesium.Color.floatToByte(fColor.blue),\n" +
                "            Cesium.Color.floatToByte(fColor.alpha)\n" +
                "        ];\n" +
                "        let vColor = Cesium.Color.fromCssColorString(outlineColor);\n" +
                "        vColor = [\n" +
                "            Cesium.Color.floatToByte(vColor.red),\n" +
                "            Cesium.Color.floatToByte(vColor.green),\n" +
                "            Cesium.Color.floatToByte(vColor.blue),\n" +
                "            Cesium.Color.floatToByte(vColor.alpha)\n" +
                "        ];\n" +
                "        lineList.forEach((line, lineIndex) => {\n" +
                "            line.points.forEach((point, pointIndex) => {\n" +
                "                positions.push(point.x, point.y, point.z);\n" +
                "                fColors.push(...fColor);\n" +
                "                fIndices.push(line.points.length * lineIndex + pointIndex);\n" +
                "                fIndices.push(line.points.length * (lineIndex + 1) + pointIndex);\n" +
                "                fIndices.push(line.points.length * lineIndex + pointIndex + 1);\n" +
                "                fIndices.push(line.points.length * (lineIndex + 1) + pointIndex);\n" +
                "                fIndices.push(line.points.length * lineIndex + pointIndex + 1);\n" +
                "                fIndices.push(line.points.length * (lineIndex + 1) + pointIndex + 1);\n" +
                "                vColors.push(...vColor);\n" +
                "                vIndices.push(line.points.length * lineIndex + pointIndex);\n" +
                "                vIndices.push(line.points.length * (lineIndex + 1) + pointIndex);\n" +
                "                vIndices.push(line.points.length * lineIndex + pointIndex);\n" +
                "                vIndices.push(line.points.length * lineIndex + (pointIndex < line.points.length - 1 ? pointIndex + 1 : 0));\n" +
                "            });\n" +
                "        });\n" +
                "        const positionAttribute = new Cesium.GeometryAttribute({\n" +
                "            componentDatatype: Cesium.ComponentDatatype.DOUBLE,\n" +
                "            componentsPerAttribute: 3,\n" +
                "            values: new Float64Array(positions)\n" +
                "        });\n" +
                "        const boundingSphere = Cesium.BoundingSphere.fromVertices(positions);\n" +
                "\n" +
                "        const fGeometry = new Cesium.Geometry({\n" +
                "            attributes: new Cesium.GeometryAttributes({\n" +
                "                position: positionAttribute,\n" +
                "                color: new Cesium.GeometryAttribute({\n" +
                "                componentDatatype: Cesium.ComponentDatatype.UNSIGNED_BYTE,\n" +
                "                componentsPerAttribute: 4,\n" +
                "                normalize: true,\n" +
                "                values: new Uint8Array(fColors)\n" +
                "                })\n" +
                "            }),\n" +
                "            indices: fIndices,\n" +
                "            primitiveType: Cesium.PrimitiveType.TRIANGLES,\n" +
                "            boundingSphere\n" +
                "        });\n" +
                "        const vGeometry = new Cesium.Geometry({\n" +
                "            attributes: new Cesium.GeometryAttributes({\n" +
                "                position: positionAttribute,\n" +
                "                color: new Cesium.GeometryAttribute({\n" +
                "                componentDatatype: Cesium.ComponentDatatype.UNSIGNED_BYTE,\n" +
                "                componentsPerAttribute: 4,\n" +
                "                normalize: true,\n" +
                "                values: new Uint8Array(vColors)\n" +
                "                })\n" +
                "            }),\n" +
                "            indices: vIndices,\n" +
                "            primitiveType: Cesium.PrimitiveType.LINES,\n" +
                "            boundingSphere\n" +
                "        });\n" +
                "        return [fGeometry, vGeometry];\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 根据俯仰角及距离计算出xyz坐标\n" +
                "   * @param azimuth 方位角\n" +
                "   * @param elevation 俯仰角\n" +
                "   * @param distance 距离\n" +
                "   */\n" +
                "    degrees2xyz(azimuth, elevation, distance) {\n" +
                "        const azimuthDegree = (azimuth * Math.PI) / 180.0; // 方位角\n" +
                "        const elevationDegree = (elevation * Math.PI) / 180.0; // 俯仰角\n" +
                "\n" +
                "        const x = distance * Math.sin(elevationDegree) * Math.cos(azimuthDegree);\n" +
                "        const y = distance * Math.sin(elevationDegree) * Math.sin(azimuthDegree);\n" +
                "        const z = distance * Math.cos(elevationDegree);\n" +
                "\n" +
                "        return { x, y, z, azimuth, elevation, distance };\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 设置天线姿态\n" +
                "   * @param data\n" +
                "   * @param data.platformId 平台ID\n" +
                "   * @param data.radarId 传感器ID\n" +
                "   * @param data.rotation 传感器姿态\n" +
                "   */\n" +
                "    setAntennaRotation(data) {\n" +
                "        const key = data.platformId + data.radarId;\n" +
                "        this.rotationMap[key] = data.rotation;\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 设置平台所有受扰雷达的位置和姿态\n" +
                "   * @param platformId 平台ID\n" +
                "   * @param platform 平台\n" +
                "   */\n" +
                "    setPositionsByPlatform(platformId, platform) {\n" +
                "        platform = platform ?? this.earth3d.earthSituationManager.getEntityById(platformId);\n" +
                "        const all = this.getAll();\n" +
                "        if (!platform || !all.length) return;\n" +
                "        const position = Cesium.Cartesian3.fromDegrees(...platform.target.position);\n" +
                "        const rotation = [\n" +
                "            platform.target?.rotation?.[0] || 0,\n" +
                "            platform.target?.rotation?.[1] || 0,\n" +
                "            platform.target?.rotation?.[2] || 0\n" +
                "        ];\n" +
                "        for (const item of all) {\n" +
                "            if (item.platformId === platformId) {\n" +
                "                const antennaRotation = this.rotationMap[platformId + item.radarId] || [0, 0, 0];\n" +
                "                const hpr = new Cesium.HeadingPitchRoll(\n" +
                "                Cesium.Math.toRadians(rotation[0] - 90 + antennaRotation[0]),\n" +
                "                Cesium.Math.toRadians(rotation[1] + antennaRotation[1]),\n" +
                "                Cesium.Math.toRadians(rotation[2])\n" +
                "                );\n" +
                "                item.modelMatrix = Cesium.Transforms.headingPitchRollToFixedFrame(position, hpr);\n" +
                "                return;\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 获取所有受扰雷达渲染实例\n" +
                "   */\n" +
                "    getAll() {\n" +
                "        return this.primitiveMap;\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 通过天线ID删除受扰雷达\n" +
                "   * @param antennaId\n" +
                "   */\n" +
                "    removeById(antennaId) {\n" +
                "        antennaId = \"jammedRange_\" + antennaId;\n" +
                "        const primitives = this.getAll().filter((item) => item.id === antennaId);\n" +
                "        primitives.forEach((item) => this.earth3d.scene.primitives.remove(item));\n" +
                "        for (const key in this.primitivesMap) {\n" +
                "            const primitives = this.primitivesMap[key] || [];\n" +
                "            const targetIndex = primitives.findIndex((item) => item === antennaId);\n" +
                "            if (targetIndex > -1) {\n" +
                "                this.primitivesMap[key].splice(targetIndex, 1);\n" +
                "                break;\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 删除平台所有受扰雷达\n" +
                "   * @param platformId\n" +
                "   */\n" +
                "    removeByPlatform(platformId) {\n" +
                "        const primitives = this.getAll().filter((item) => item.platformId === platformId);\n" +
                "        primitives.forEach((item) => {\n" +
                "            this.earth3d.scene.primitives.remove(item);\n" +
                "        });\n" +
                "        delete this.primitivesMap[platformId];\n" +
                "    }\n" +
                "\n" +
                "  /**\n" +
                "   * 清除所有绘制的受扰雷达\n" +
                "   */\n" +
                "    removeAll() {\n" +
                "        const primitives = this.getAll();\n" +
                "        primitives.forEach((item) => {\n" +
                "            this.earth3d.scene.primitives.remove(item);\n" +
                "        });\n" +
                "        this.primitivesMap = {};\n" +
                "    }\n" +
                "}\n" +
                "\n" +
                "const freeIntegrated = new window.FreeXIntegrated.FeIntegratedManager();\n" +
                "\n" +
                "/** 初始化3d **/\n" +
                "const earth3d = freeIntegrated.createEarth('container', {\n" +
                "  layerManagerConfig: {\n" +
                "   \n" +
                "  }\n" +
                "});\n" +
                "earth3d.setDepthTest(true);\n" +
                "earth3d.terrainProvider = new Cesium.CesiumTerrainProvider({\n" +
                "    url: `http://192.168.20.101:8088/freexserver/dataserver/htc/service/tms/1.0.0/taihai_30m_dem@EPSG:4326@terrain`\n" +
                "})\n" +
                "const sea = new FreeXEarth.FeTmsLayer({\n" +
                "    url: `http://192.168.20.101:8088/freexserver/dataserver/htc/service/tms/1.0.0/satellite_world_1@EPSG%3A4326@png/`,\n" +
                "    projection: 'EPSG:4326',\n" +
                "    format: 'image/png'\n" +
                "})\n" +
                "earth3d.layerManager.addLayer(sea);\n" +
                "earth3d.imageryLayers.addImageryProvider(new Cesium.SingleTileImageryProvider({\n" +
                "    url: '/0.jpg',\n" +
                "    tileWidth: 256,\n" +
                "    tileHeight: 256\n" +
                "  }))\n" +
                "\n" +
                "\n" +
                "new JammedRangeManager(earth3d).demo(data1, center1)\n" +
                "new JammedRangeManager(earth3d).demo(data2, center2)\n" +
                "\n" +
                "const handler = new Cesium.ScreenSpaceEventHandler(earth3d.canvas)\n" +
                "  \n" +
                "  handler.setInputAction((ev) => {\n" +
                "    const position = earth3d.scene.pickPosition(ev.position)\n" +
                "    const width = 10000\n" +
                "    const height = 10000\n" +
                "    const size = 50\n" +
                "    const radian = Cesium.Cartographic.fromCartesian(position)\n" +
                "    const longitude = Cesium.Math.toDegrees(radian.longitude)\n" +
                "    const latitude = Cesium.Math.toDegrees(radian.latitude)\n" +
                "    const origin = Cesium.Cartesian3.fromDegrees(longitude, latitude)\n" +
                "    const south = Cesium.Cartesian3.fromDegrees(longitude, latitude - 1, 0)\n" +
                "    const toSouth = new Cesium.Ray(origin, Cesium.Cartesian3.subtract(south, origin, new Cesium.Cartesian3()))\n" +
                "    const arr = []\n" +
                "    let widthSize = 0, heightSize = 0\n" +
                "    for (let i = 0; i < height; i += height / size) {\n" +
                "      const point = Cesium.Ray.getPoint(toSouth, i)\n" +
                "      const radian = Cesium.Cartographic.fromCartesian(point)\n" +
                "      const longitude = Cesium.Math.toDegrees(radian.longitude)\n" +
                "      const latitude = Cesium.Math.toDegrees(radian.latitude)\n" +
                "      const east = Cesium.Cartesian3.fromDegrees(longitude + 1, latitude, 0)\n" +
                "      const toEast = new Cesium.Ray(point, Cesium.Cartesian3.subtract(east, point, new Cesium.Cartesian3()))\n" +
                "      for (let j = 0; j < width; j += width / size) {\n" +
                "        const point = Cesium.Ray.getPoint(toEast, j)\n" +
                "        const p = Cesium.Cartographic.fromCartesian(point)\n" +
                "        arr.push(p)\n" +
                "        earth3d.entities.add({\n" +
                "          position: earth3d.scene.clampToHeight(point),\n" +
                "          point: {\n" +
                "            pixelSize: 10,\n" +
                "            color: new Cesium.Color(0, 1, 0)\n" +
                "          }\n" +
                "        })\n" +
                "      }\n" +
                "    }\n" +
                "    const demo = {\n" +
                "      position: {\n" +
                "        longitude,\n" +
                "        latitude\n" +
                "      },\n" +
                "      width,\n" +
                "      height,\n" +
                "      size,\n" +
                "      positions: []\n" +
                "    }\n" +
                "    earth3d.scene.sampleHeightMostDetailed(arr).then(result => {\n" +
                "      demo.positions = result\n" +
                "      console.log(demo)\n" +
                "    })\n" +
                "  }, Cesium.ScreenSpaceEventType.LEFT_CLICK)\n" +
                "\n" +
                "</script>\n" +
                "</body>\n" +
                "</html>";
        String content = String.format(template, radar1Data, center1Data, radar2Data, center2Data);
        FileUtil.writeString(content1 + content + content2, fileName, Charset.defaultCharset());
    }

    @Data
    public static class DemData {
        private int width;
        private int height;
        private int size;
        private String layer;
        private List<InnerCoordinate> positions;
    }

    /**
     * 搜索两个雷达的位置
     *
     * @param rectangle
     * @param length
     * @param width
     * @param lineOfSightAnalyzer 通视工具类
     * @param radar1
     * @param radar2
     */
    private static void searchOpt(Coordinate rectangle, double length, double width, LineOfSightAnalyzer lineOfSightAnalyzer, RadarSearchResult radar1, RadarSearchResult radar2) throws Exception {
        double area = 0;
        radar1.longitude = rectangle.x;
        radar1.latitude = rectangle.y;
        Polygon radar1Polygon = null;

        int size = 10;
        double perLength = length / size;
        double perWidth = width / size;
        for (int i = 0; i < size + 1; i++) {
            double bWidth = perWidth * i;
            if (width > radar1.radius && bWidth < radar1.radius) {
                continue;
            }
            Point3D tmpPoint3D = EarthPositionCalculateUtil.brokenLine(180, rectangle.x, rectangle.y, bWidth);
            for (int j = 0; j < size; j++) {
                double bHeight = perLength * j;
                if (length > radar1.radius && bHeight < radar1.radius) {
                    continue;
                }
                Point3D tmpPoint3D1 = EarthPositionCalculateUtil.brokenLine(90, tmpPoint3D.getX(), tmpPoint3D.getY(), bHeight);
                Coordinate[] circleCoordinates = coverWithBlock(new Coordinate(Math.toRadians(tmpPoint3D1.getX()), Math.toRadians(tmpPoint3D1.getY())), radar1.getRadius(), -1, lineOfSightAnalyzer);
                double areaTmp = getArea(Collections.singletonList(circleCoordinates));
                if (areaTmp >= area) {
                    area = areaTmp;
                    radar1.longitude = tmpPoint3D1.getX();
                    radar1.latitude = tmpPoint3D1.getY();
                    radar1.height = lineOfSightAnalyzer.interpolator.getInterpolatedElevation(Math.toRadians(radar1.longitude), Math.toRadians(radar1.latitude));
                    radar1Polygon = new GeometryFactory().createPolygon(circleCoordinates);
                }
            }
        }

        if (radar1Polygon == null) {
            throw new ServiceException("未获取到第一个雷达位置异常");
        }
        radar2.longitude = radar1.longitude;
        radar2.latitude = radar1.latitude;
        double area2 = area;
        for (int i = 0; i < size + 1; i++) {
            double bWidth = perWidth * i;
            if (width > radar2.radius && bWidth < radar2.radius) {
                continue;
            }
            Point3D tmpPoint3D = EarthPositionCalculateUtil.brokenLine(180, rectangle.x, rectangle.y, bWidth);
            for (int j = 0; j < size; j++) {
                double bHeight = perLength * j;
                if (length > radar2.radius && bHeight < radar2.radius) {
                    continue;
                }
                Point3D tmpPoint3D1 = EarthPositionCalculateUtil.brokenLine(90, tmpPoint3D.getX(), tmpPoint3D.getY(), bHeight);
                Coordinate[] circleCoordinates = coverWithBlock(new Coordinate(Math.toRadians(tmpPoint3D1.getX()), Math.toRadians(tmpPoint3D1.getY())), radar2.getRadius(), -1, lineOfSightAnalyzer);
                Geometry union;
                try {
                    union = radar1Polygon.union(new GeometryFactory().createPolygon(circleCoordinates));
                } catch (TopologyException e) {
                    e.printStackTrace();
                    throw e;
                }
                double areaTmp = getArea(union);
                if (areaTmp >= area2) {
                    area2 = areaTmp;
                    radar2.longitude = tmpPoint3D1.getX();
                    radar2.latitude = tmpPoint3D1.getY();
                    radar2.height = lineOfSightAnalyzer.interpolator.getInterpolatedElevation(Math.toRadians(radar2.longitude), Math.toRadians(radar2.latitude));
                }
            }
        }
        System.out.println(area2);
    }

    /**
     * 计算指定经纬度、半径的圆产生的覆盖面积（带障碍）
     *
     * @param center
     * @param radius
     * @param obstacles
     * @return
     */
//    private static double coverAreaWithBlock(Coordinate center, double radius, List<Coordinate> obstacles) {
//        Coordinate[] circleCoordinates = getCircleCoordinatesClose(center, radius);
//        Coordinate[] coordinates = coverWithBlock(center, circleCoordinates, obstacles);
//        return getArea(Collections.singletonList(coordinates));
//    }

    /**
     * 获取经过通视计算后的点集
     *
     * @param center
     * @param radius
     * @param lineOfSightAnalyzer
     * @return
     */
    private static Coordinate[] coverWithBlock(Coordinate center, double radius, double radarHeight, LineOfSightAnalyzer lineOfSightAnalyzer) {
        Coordinate[] circleCoordinates = getCircleCoordinatesClose(center, radius);
        return coverWithBlock(center, circleCoordinates, radarHeight, lineOfSightAnalyzer);
    }

    /**
     * @param center
     * @param coordinates
     * @param lineOfSightAnalyzer
     * @return
     */
    private static Coordinate[] coverWithBlock(Coordinate center, Coordinate[] coordinates, double radarHeight, LineOfSightAnalyzer lineOfSightAnalyzer) {
        List<Coordinate> target = new ArrayList<>();

        List<Future<Double[]>> futures = new ArrayList<>();
        for (Coordinate tmp : coordinates) {
            // 获取当前最近可达点
            double lngRad = tmp.getX();
            double latRad = tmp.getY();

            double centerLngRad = center.x;
            double centerLatRad = center.y;

            double distance = Math.sqrt(Math.pow(lngRad - centerLngRad, 2) + Math.pow(latRad - centerLatRad, 2));
            futures.add(lineOfSightAnalyzer.isLineOfSightClearWithExecutors(centerLngRad, centerLatRad, radarHeight, lngRad, latRad, radarHeight, distance / 3, null));
        }
        Map<String, Double[]> resultMap = new HashMap<>();
        for (Future<Double[]> future : futures) {
            try {
                Double[] doubles = future.get();
                resultMap.put(doubles[0] + "$" + doubles[1], doubles);
            } catch (Exception e) {
                e.printStackTrace();
                throw new ServiceException("获取高程数据异常");
            }
        }

        for (Coordinate tmp : coordinates) {
            // 获取当前最近可达点
            double lngRad = tmp.getX();
            double latRad = tmp.getY();

            double centerLngRad = center.x;
            double centerLatRad = center.y;

            Double[] lineOfSightClear = resultMap.get(lngRad + "$" + latRad);
            Double pointTmpX = lineOfSightClear[2];
            // 运用通视计算获取离起始点最近的被遮挡的点
            if (Double.isNaN(pointTmpX)) {
                // 无法获取到指定点位的高程数据，不被遮挡
                target.add(new Coordinate(lngRad, latRad));
            } else {
                target.add(new Coordinate(lineOfSightClear[2], lineOfSightClear[3]));
            }
        }
        return target.toArray(new Coordinate[0]);
    }

    /**
     * 获取指定原点、半径的圆形多边形 点集（经纬度表示）
     *
     * @param center
     * @param radius
     * @return
     */
    private static Coordinate[] getCircleCoordinatesClose(Coordinate center, double radius) {
        Coordinate[] circleCoordinates = getCircleCoordinatesWithoutClose(center, radius, 0.0D, 6.283185307179586D);
        Coordinate[] coordinates = Arrays.copyOf(circleCoordinates, circleCoordinates.length + 1);
        coordinates[coordinates.length - 1] = coordinates[0];
        return coordinates;
    }

    private static Coordinate[] getCircleCoordinatesWithoutClose(Coordinate center, double radius, double startAngle, double endAngle) {
        double longitude = center.getX();
        double latitude = center.getY();
        double longitude1 = longitude;
        double latitude1 = latitude;
        double radians = radius / R_EARTH;
        List<Coordinate> tmps = new ArrayList<>();

        for (double angle = startAngle; angle <= endAngle; angle += ANGLE) {
            double latitude2 = Math.asin(Math.sin(latitude1) * Math.cos(radians) + Math.cos(latitude1) * Math.sin(radians) * Math.cos(angle));
            double longitude2 = longitude1 + Math.atan2(Math.sin(angle) * Math.sin(radians) * Math.cos(latitude1), Math.cos(radians) - Math.sin(latitude1) * Math.sin(latitude2));
            tmps.add(new Coordinate(longitude2, latitude2));
        }

        Coordinate[] coordinates = new Coordinate[tmps.size()];

        for (int i = 0; i < tmps.size(); ++i) {
            coordinates[i] = tmps.get(i);
        }

        return coordinates;
    }

    public static double getArea(Geometry geometry) {
        List<Coordinate[]> boundaryCoordinates = getBoundaryCoordinates(geometry);
        return getArea(boundaryCoordinates);
    }

    public static List<Coordinate[]> getBoundaryCoordinates(Geometry geometry) {
        Geometry boundary = geometry.getBoundary();
        List<Coordinate[]> result = new ArrayList<>();
        if (boundary instanceof MultiLineString) {
            MultiLineString lineString = (MultiLineString) boundary;

            for (int i = 0; i < lineString.getNumGeometries(); ++i) {
                result.add(lineString.getGeometryN(i).getCoordinates());
            }
        } else {
            result.add(boundary.getCoordinates());
        }

        return result;
    }

    /**
     * 获取指定经纬度点围成的多边形面积
     *
     * @param coordinates
     * @return
     */
    public static double getArea(List<Coordinate[]> coordinates) {
        double area = 0.0D;
        GeometryFactory geometryFactory = new GeometryFactory();

        Coordinate[] coordinateArray;
        for (Iterator<Coordinate[]> var18 = coordinates.iterator(); var18.hasNext(); area += geometryFactory.createPolygon(coordinateArray).getArea()) {
            Coordinate[] coordinateList = var18.next();
            coordinateArray = new Coordinate[coordinateList.length];

            for (int i = 0; i < coordinateList.length; ++i) {
                Coordinate coordinate = coordinateList[i];
                double lon = coordinate.x;
                double lat = coordinate.y;
                Coordinate coordinateTgt = new Coordinate();
                transfer(lon, lat, coordinateTgt);
                coordinateArray[i] = coordinateTgt;
            }
        }

        return area;
    }

    public static void transfer(double lon, double lat, Coordinate coordinate) {
        if (lat > 85.0511) {
            lat = 85.0511;
        } else if (lat < -85.0511) {
            lat = -85.0511;
        }

        double lon_rad = Math.toRadians(lon);
        double lat_rad = Math.toRadians(lat);
        coordinate.x = R_EARTH * lon_rad;
        coordinate.y = R_EARTH * Math.log(Math.tan(PI / 4 + lat_rad / 2));
    }

    /**
     * 获取雷达透视图
     *
     * @param radarLng
     * @param radarLat
     * @param radarRadius
     * @return
     */
    public static List<List<Double>> radarPointCollection(double radarLng, double radarLat, double radarRadius, double radarHeight, LineOfSightAnalyzer lineOfSightAnalyzer) {

        double angleRadians = Math.toRadians(10);
        double radarLngRad = Math.toRadians(radarLng);
        double radarLatRad = Math.toRadians(radarLat);
        List<List<Double>> points = new ArrayList<>();

        List<Future<Double[]>> futures = new ArrayList<>();
        for (double angle = -Math.PI / 2; angle < (Math.PI / 2) + angleRadians; angle += angleRadians) {
            if (angle > Math.PI / 2) {
                angle = Math.PI / 2;
//                continue;
            }
            for (double angle2 = -Math.PI; angle2 < Math.PI + angleRadians; angle2 += angleRadians) {
                if (angle2 > Math.PI) {
                    continue;
                }
                double tmpDis;
                double pointLng;
                double pointLat;
                double pointAbsHeight;
                if (angle == Math.PI / 2 || angle == -Math.PI / 2) {
                    pointLng = radarLngRad;
                    pointLat = radarLatRad;
                    tmpDis = 0;
                    double pointRelativeHeight = radarRadius;
                    pointAbsHeight = radarHeight + (angle < 0 ? -pointRelativeHeight : pointRelativeHeight);
                } else {
                    double distance = radarRadius * Math.cos(angle);
                    Point3D point3D = EarthPositionCalculateUtil.brokenLine(Math.toDegrees(angle2), radarLng, radarLat, distance);

                    pointLng = Math.toRadians(point3D.getX());
                    pointLat = Math.toRadians(point3D.getY());
                    double v = distance / 4;
                    tmpDis = Math.sqrt(Math.pow(pointLng - radarLngRad, 2) + Math.pow(pointLat - radarLatRad, 2)) * Math.max(v, 100) / distance;
                    // 目标点的高度
                    double pointRelativeHeight = Math.sqrt(Math.pow(radarRadius, 2) - Math.pow(distance, 2));
                    // 如果angle < 0, 目标点的高度在雷达高度之下，反之在上
                    pointAbsHeight = radarHeight + (angle < 0 ? -pointRelativeHeight : pointRelativeHeight);
                }

                futures.add(lineOfSightAnalyzer.isLineOfSightClearWithExecutors(radarLngRad, radarLatRad, radarHeight, pointLng, pointLat, pointAbsHeight, tmpDis, angle));
            }
        }
        Map<String, Double[]> resultMap = new HashMap<>();
        for (Future<Double[]> future : futures) {
            try {
                Double[] doubles = future.get();
                resultMap.put(doubles[5] + "$" + doubles[0] + "$" + doubles[1], doubles);
            } catch (Exception e) {
                e.printStackTrace();
                throw new ServiceException("获取高程数据异常");
            }
        }

        for (double angle = -Math.PI / 2; angle < (Math.PI / 2) + angleRadians; angle += angleRadians) {
            if (angle > Math.PI / 2) {
                angle = Math.PI / 2;
//                continue;
            }
            for (double angle2 = -Math.PI; angle2 < Math.PI + angleRadians; angle2 += angleRadians) {

                if (angle2 > Math.PI) {
                    continue;
                }

                double[] tmp = new double[3];
                tmp[0] = angle2;
                tmp[1] = angle;

                double pointLng;
                double pointLat;
                if (angle == Math.PI / 2 || angle == -Math.PI / 2) {
                    pointLng = radarLngRad;
                    pointLat = radarLatRad;
                    Double[] lineOfSightClear = resultMap.get(angle + "$" + pointLng + "$" + pointLat);
                    double pointAbsHeight = radarHeight + (angle < 0 ? -radarRadius : radarRadius);
                    if (angle < 0) {
                        if (lineOfSightClear[4] >= pointAbsHeight) {
                            // 同一点高于会被遮挡
                            tmp[2] = Math.max(0, radarHeight - lineOfSightClear[4]);
                        } else {
                            tmp[2] = radarRadius;
                        }
                    }
                    if (angle > 0) {
                        if (lineOfSightClear[4] > radarHeight) {
                            // 同一点高于会被遮挡
                            tmp[2] = 0;
                        } else {
                            tmp[2] = radarRadius;
                        }
                    }
                } else {
                    double distance = radarRadius * Math.cos(angle);
                    Point3D point3D = EarthPositionCalculateUtil.brokenLine(Math.toDegrees(angle2), radarLng, radarLat, distance);

                    pointLng = Math.toRadians(point3D.getX());
                    pointLat = Math.toRadians(point3D.getY());

                    Double[] lineOfSightClear = resultMap.get(angle + "$" + pointLng + "$" + pointLat);
                    Double pointTmpX = lineOfSightClear[2];
                    if (Double.isNaN(pointTmpX)) {
                        tmp[2] = radarRadius;
                    } else {
                        double distanceTmp = EarthPositionCalculateUtil.calculateDistance(radarLng, radarLat, Math.toDegrees(lineOfSightClear[2]), Math.toDegrees(lineOfSightClear[3]));
                        if (distanceTmp > distance || distance == 0) {
                            tmp[2] = 0;
                        } else {
                            tmp[2] = distanceTmp * radarRadius / distance;
                        }
                    }
                }

                tmp[0] = Math.toDegrees(tmp[0]);
                tmp[1] = Math.toDegrees(tmp[1]);

                points.add(DoubleStream.of(tmp).boxed().collect(Collectors.toList()));
            }
        }
        return points;
    }

    static class CoordinateConverter {
        private final CoordinateTransform transform;

        public CoordinateConverter(String sourceEPSG, String targetEPSG) {
            org.locationtech.proj4j.CoordinateReferenceSystem sourceCRS = new org.locationtech.proj4j.CRSFactory().createFromName(sourceEPSG);
            org.locationtech.proj4j.CoordinateReferenceSystem targetCRS = new org.locationtech.proj4j.CRSFactory().createFromName(targetEPSG);
            this.transform = new CoordinateTransformFactory().createTransform(sourceCRS, targetCRS);
        }

        public double[] convert(double lon, double lat) throws Exception {
            ProjCoordinate projCoord = new ProjCoordinate(lon, lat);
            ProjCoordinate transformed = new ProjCoordinate();
            transform.transform(projCoord, transformed);
            return new double[]{transformed.x, transformed.y};
        }
    }

    public static double[] convertLngLat(double lon, double lat) {
        org.locationtech.proj4j.CoordinateReferenceSystem sourceCRS = new org.locationtech.proj4j.CRSFactory().createFromName("EPSG:4326");
        org.locationtech.proj4j.CoordinateReferenceSystem targetCRS = new org.locationtech.proj4j.CRSFactory().createFromName("EPSG:3857");
        CoordinateTransform transform = new CoordinateTransformFactory().createTransform(targetCRS, sourceCRS);
        ProjCoordinate projCoord = new ProjCoordinate(lon, lat);
        ProjCoordinate transformed = new ProjCoordinate();
        transform.transform(projCoord, transformed);
        return new double[]{transformed.x, transformed.y};
    }

    static class ElevationGrid {

        private final double[][] elevationGrid;
        private final double minLngRad;
        private final double minLatRad;
        private final double maxLngRad;
        private final double maxLatRad;
        private final double cellSizeLng;
        private final double cellSizeLat;

        public ElevationGrid(List<InnerCoordinate> demData, int size) throws Exception {

            if (CollectionUtil.isEmpty(demData)) {
                this.elevationGrid = new double[0][0];
                this.minLngRad = 0;
                this.minLatRad = 0;
                this.maxLngRad = 0;
                this.maxLatRad = 0;
                this.cellSizeLng = 0;
                this.cellSizeLat = 0;
                return;
            }

            // 将坐标系转换
//            for (InnerCoordinate coordinate : demData) {
//                double[] convert = converter.convert(coordinate.getLongitude(), coordinate.getLatitude());
//                coordinate.setLongitude(convert[0]);
//                coordinate.setLatitude(convert[1]);
//            }

            List<Double> longitudes = demData.stream().map(InnerCoordinate::getLongitude).collect(Collectors.toList());
            List<Double> latitudes = demData.stream().map(InnerCoordinate::getLatitude).collect(Collectors.toList());

            this.minLngRad = Collections.min(longitudes);
            this.minLatRad = Collections.min(latitudes);
            this.maxLngRad = Collections.max(longitudes);
            this.maxLatRad = Collections.max(latitudes);
            this.cellSizeLng = (maxLngRad - this.minLngRad) / size;
            this.cellSizeLat = (maxLatRad - this.minLatRad) / size;

            this.elevationGrid = new double[size + 1][size + 1];
            for (int i = 0; i < size; i++) {
                Arrays.fill(this.elevationGrid[i], Double.NaN);
            }

            for (InnerCoordinate coordinate : demData) {
                int col = (int) ((coordinate.longitude - minLngRad) / cellSizeLng);
                int row = (int) ((coordinate.latitude - minLatRad) / cellSizeLat);
                this.elevationGrid[row][col] = coordinate.height;
            }
        }

        public Double getElevation(double lngRad, double latRad) {
            if (elevationGrid.length == 0) {
                return Double.NaN;
            }
            int col = (int) ((lngRad - minLngRad) / cellSizeLng);
            int row = (int) ((latRad - minLatRad) / cellSizeLat);
            col = Math.max(col, 0);
            col = Math.min(elevationGrid[0].length - 1, col);

            row = Math.max(row, 0);
            row = Math.min(elevationGrid.length - 1, row);

            if (row < elevationGrid.length && col < elevationGrid[0].length) {
                return elevationGrid[row][col];
            }

            throw new ServiceException("未在高程网格里获取到数据");
        }
    }

    /**
     *
     */
    static class ElevationInterpolator {
        private final String freexserverAddress;
        private final String layerName;
        private final Map<LatLon, Double> cache = new ConcurrentHashMap<>();

        public ElevationInterpolator(String freexserverAddress, String layerName) {
            this.freexserverAddress = freexserverAddress;
            this.layerName = layerName;
        }

        /**
         * 获取指定点位的高程数据
         *
         * @param lngRad
         * @param latRad
         * @return
         */
//        public Double getInterpolatedElevation(double lngRad, double latRad) {
//            int col = (int) ((lngRad - grid.minLngRad) / grid.cellSizeLng);
//            int row = (int) ((latRad - grid.minLatRad) / grid.cellSizeLat);
//
//            // 计算当前点位临近的左下角点位和左上角点位
//            double x1LngRad = grid.minLngRad + col * grid.cellSizeLng;
//            double y1LatRad = grid.minLatRad + row * grid.cellSizeLat;
//            double x2LngRad = x1LngRad + grid.cellSizeLng;
//            double y2LatRad = y1LatRad + grid.cellSizeLat;
//
//            Double q11 = grid.getElevation(x1LngRad, y1LatRad);
//            Double q12 = grid.getElevation(x1LngRad, y2LatRad);
//            Double q21 = grid.getElevation(x2LngRad, y1LatRad);
//            Double q22 = grid.getElevation(x2LngRad, y2LatRad);
//
//            // 未获取到高程数据，默认为0
//            if (Double.isNaN(q11) || Double.isNaN(q12) || Double.isNaN(q21) || Double.isNaN(q22)) {
//                return Double.NaN;
//            }
//
//            double dx = (lngRad - x1LngRad) / grid.cellSizeLng;
//            double dy = (latRad - y1LatRad) / grid.cellSizeLat;
//
//            double q1 = q11 * (1 - dx) + q21 * dx;
//            double q2 = q12 * (1 - dx) + q22 * dx;
//
//            return q1 * (1 - dy) + q2 * dy;
//        }

        /**
         * 从freeXserver服务获取指定点位高程
         *
         * @param lngRad 经度（弧度制）
         * @param latRad 纬度（弧度值）
         * @return
         */
        public Double getInterpolatedElevation(double lngRad, double latRad) {
            if (StringUtils.isEmpty(layerName)) {
                return 0d;
            }
            Double height = cache.get(new LatLon(lngRad, latRad));
            if (height != null) {
                return height;
            }

            String urlTemplate = freexserverAddress + "/dataserver/analysis/dem/position?layer=%s&lon=%s&lat=%s&format=application/json";
            String realUrl = String.format(urlTemplate, layerName, Math.toDegrees(lngRad), Math.toDegrees(latRad));
            HttpRequest request = HttpUtil.createGet(realUrl);
            try (HttpResponse response = request.execute()) {
                if (!response.isOk()) {
                    throw new ServiceException("请求FreeXServer服务获取高程数据失败, 状态码非200");
                }
                String body = response.body();
                JSONObject bodyJson = JSON.parseObject(body);
                if (bodyJson.getInteger("statusCode") != 200) {
                    throw new ServiceException("请求FreeXServer服务获取高程数据失败, 返回statusCode非200");
                }
                try {
                    JSONArray jsonArray = bodyJson.getJSONObject("items").getJSONArray("demArray");
                    height = Double.parseDouble(jsonArray.get(0).toString());
                    cache.put(new LatLon(lngRad, latRad), height);
                    return height;
                } catch (Exception e) {
                    throw new ServiceException("请求FreeXServer服务获取高程数据失败, 高程数据格式异常");
                }
            }
        }
    }

    @Data
    static class InnerCoordinate {
        private double latitude;
        private double longitude;
        private double height;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @EqualsAndHashCode
    static class LatLon {
        private double lat;
        private double lon;
    }

    static class LineOfSightAnalyzer {
        private static final ExecutorService executors = Executors.newFixedThreadPool(100);
        private final ElevationInterpolator interpolator;

        public LineOfSightAnalyzer(ElevationInterpolator interpolator) {
            this.interpolator = interpolator;
        }

        /**
         * 通视计算
         *
         * @param lngRad1    坐标系上的点
         * @param latRad1    坐标系上的点
         * @param elevation1
         * @param lngRad2
         * @param latRad2
         * @param elevation2
         * @param stepSize
         * @return
         */
        public Double[] isLineOfSightClear(double lngRad1, double latRad1, double elevation1,
                                           double lngRad2, double latRad2, double elevation2,
                                           double stepSize) {
            double d1 = Math.toDegrees(lngRad1);
            double d2 = Math.toDegrees(latRad1);
            double d3 = Math.toDegrees(lngRad2);
            double d4 = Math.toDegrees(latRad2);

            if (elevation2 == -1) {
                // 获取
                elevation2 = interpolator.getInterpolatedElevation(lngRad2, latRad2);
            }
            if (elevation1 == -1) {
                elevation1 = interpolator.getInterpolatedElevation(lngRad1, latRad1);
            }

            double distance = Math.sqrt(Math.pow(lngRad2 - lngRad1, 2) + Math.pow(latRad2 - latRad1, 2));

            int numberSteps = (int) (distance / stepSize) + 1;
            for (int i = 0; i <= numberSteps; i++) {
                double t = (double) i / numberSteps;

                // TODO 通过比例获取A->B点中间的点, 不一定正确
                double lngRad = lngRad1 + t * (lngRad2 - lngRad1);
                double latRad = latRad1 + t * (latRad2 - latRad1);
                double d5 = Math.toDegrees(lngRad);
                double d6 = Math.toDegrees(latRad);

                // 指定点的高程数据
                double demElevation = interpolator.getInterpolatedElevation(lngRad, latRad);
                // 按比例计算(lngRad, latRad)点最高遮挡高度
                double losElevation = elevation1 * (1 - t) + elevation2 * t;

                if (demElevation > losElevation) {
                    // 范围遮挡的点位和该点位的高程
                    return new Double[]{lngRad, latRad, demElevation};
                }
            }

            return new Double[]{Double.NaN};
        }

        public Future<Double[]> isLineOfSightClearWithExecutors(double lngRad1, double latRad1, double elevation1Tmp,
                                                                double lngRad2, double latRad2, double elevation2Tmp,
                                                                double stepSize, Double angle) {
            return executors.submit(() -> {
                double d1 = Math.toDegrees(lngRad1);
                double d2 = Math.toDegrees(latRad1);
                double d3 = Math.toDegrees(lngRad2);
                double d4 = Math.toDegrees(latRad2);
                double elevation2 = elevation2Tmp;
                double elevation1 = elevation1Tmp;

                if (elevation2 == -1) {
                    // 获取
                    elevation2 = interpolator.getInterpolatedElevation(lngRad2, latRad2);
                }
                if (elevation1 == -1) {
                    elevation1 = interpolator.getInterpolatedElevation(lngRad1, latRad1);
                }

                double distance = Math.sqrt(Math.pow(lngRad2 - lngRad1, 2) + Math.pow(latRad2 - latRad1, 2));

                if (stepSize == 0) {
                    // 直接返回
                    return new Double[]{lngRad2, latRad2, lngRad1, latRad1, interpolator.getInterpolatedElevation(lngRad2, latRad2), angle};
                } else {
                    int numberSteps = (int) (distance / stepSize) + 1;
                    for (int i = 0; i <= numberSteps; i++) {
                        double t = (double) i / numberSteps;

                        // TODO 通过比例获取A->B点中间的点, 不一定正确
                        double lngRad = lngRad1 + t * (lngRad2 - lngRad1);
                        double latRad = latRad1 + t * (latRad2 - latRad1);
                        double d5 = Math.toDegrees(lngRad);
                        double d6 = Math.toDegrees(latRad);

                        // 指定点的高程数据
                        double demElevation = interpolator.getInterpolatedElevation(lngRad, latRad);
                        // 按比例计算(lngRad, latRad)点最高遮挡高度
                        double losElevation = elevation1 * (1 - t) + elevation2 * t;

                        if (demElevation > losElevation) {
                            // 范围遮挡的点位和该点位的高程
                            return new Double[]{lngRad2, latRad2, lngRad, latRad, demElevation, angle};
                        }
                    }
                    return new Double[]{lngRad2, latRad2, Double.NaN, Double.NaN, Double.NaN, angle};
                }
            });
        }
    }

}
