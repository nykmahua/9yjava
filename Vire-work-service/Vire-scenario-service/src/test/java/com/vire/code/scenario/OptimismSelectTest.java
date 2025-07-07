package com.vire.code.scenario;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.utils.EarthPositionCalculateUtil;
import javafx.geometry.Point3D;
import lombok.Data;
import org.locationtech.jts.geom.*;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;

import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

public class OptimismSelectTest {
    private static final double R_EARTH = 6371008.8D;
    private static final double ANGLE = 0.1D;
    public static final double PI = 3.1415926535897932384626433832795D;
    // WGS84 -> UTM Zone 33N
    private static final CoordinateConverter coverter = new CoordinateConverter("EPSG:4326", "EPSG:3857");

    // 夹角相差是否为指定值
    private static final double PRECISE = ANGLE * 2 / 5;

    static class Rectangle {
        double xMin, yMin, xMax, yMax;

        public Rectangle(double xMin, double yMin, double xMax, double yMax) {
            this.xMin = xMin;
            this.yMin = yMin;
            this.xMax = xMax;
            this.yMax = yMax;
        }
    }

    static class Obstacle {
        double x, y;

        public Obstacle(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {

        Coordinate center = new Coordinate(0, 0);
//        List<Coordinate> obstacles = Arrays.asList(new Coordinate(0, 0.5), new Coordinate(0.1, 0.6));
//        List<Coordinate> obstacles = Arrays.asList(new Coordinate(0.7070462291502508, -3.80), new Coordinate(20, 0.6));
//        List<Coordinate> obstacles = Arrays.asList(new Coordinate(20, -6.45), new Coordinate(20, 0.6));
//        List<Coordinate> obstacles = Arrays.asList(new Coordinate(0, 0.9), new Coordinate(0.1, 0.6));

//        Coordinate radar1 = new Coordinate();
//        Coordinate radar2 = new Coordinate();
//
//        searchOpt(new Coordinate(-2, -2), 300 * 1000, 300 * 1000, 200 * 1000, obstacles, radar1, radar2);
//        System.out.println("radar1:" + radar1.getX() + " " + radar1.getY());
//        System.out.println("radar2:" + radar2.getX() + " " + radar2.getY());


        double radarLng = 120.88590;
        double radarLat = 23.43575;
        double radarHeight = 800;
        double radarRadius = 10000;

        String data = FileUtil.readString("D:\\workspace_lhr\\tmp\\demData.txt", Charset.defaultCharset());
        Temp temp = JSON.parseObject(data, Temp.class);

        // 计算最佳摆放点
        Coordinate radar1 = new Coordinate();
        Coordinate radar2 = new Coordinate();
        Coordinate rectangleLeftPoint = new Coordinate(120.86725701272576, 23.73721301206093);

        // 将高程数据中高于radarHeight的坐标点当作障碍点
        LineOfSightAnalyzer lineOfSightAnalyzer = new LineOfSightAnalyzer(new ElevationGrid(temp.getPositions(), temp.getSize()));
        searchOpt(rectangleLeftPoint, temp.getWidth(), temp.getHeight(), radarRadius, radarHeight, lineOfSightAnalyzer, radar1, radar2);
        System.out.println("radar1:" + radar1.getX() + " " + radar1.getY());
        System.out.println("radar2:" + radar2.getX() + " " + radar2.getY());

        radarPoints(radarHeight, radarRadius, temp, radar1, "D:\\workspace_lhr\\tmp\\index_html_radar1.html");
        radarPoints(radarHeight, radarRadius, temp, radar2, "D:\\workspace_lhr\\tmp\\index_html_radar2.html");

//        double[] radar = coverter.convert(Math.toRadians(radarLng), Math.toRadians(radarLat));
//        double lng = radar[0];
//        double lat = radar[1];

//        System.out.println(Math.toDegrees(convertLngLat(lng - 1000, lat)[0]));
//        System.out.println(Math.toDegrees(convertLngLat(lng - 1000, lat)[1]));
//
//        System.out.println();
//        Point3D point3D = EarthPositionCalculateUtil.brokenLine(-180, radarLng, radarLat, 1000);
//        double[] convert1 = coverter.convert(Math.toRadians(point3D.getX()), Math.toRadians(point3D.getY()));
//        System.out.println(point3D.getX() + "-----" + point3D.getY());
//        System.out.println(convert1[0] + "-----" + convert1[1]);

//        System.out.println(EarthPositionCalculateUtil.calculateDistance(radarLng, radarLat, point3D.getX(), point3D.getY()));
    }

    private static void radarPoints(double radarHeight, double radarRadius, Temp temp, Coordinate radar1, String fileName) throws Exception {
        List<List<Double>> doubles = OptimismSelectTest.radarPointCollection(radar1.getX(), radar1.getY(), radarRadius, radarHeight, temp.getSize(), temp.getPositions());
        double[] centerData = new double[3];
        centerData[0] = radar1.getX();
        centerData[1] = radar1.getY();
        centerData[2] = radarHeight;
        output(JSON.toJSONString(doubles), JSON.toJSONString(centerData), fileName);
    }

    public static void output(String radarData, String centerData, String fileName) {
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
        String template = "    const data = %s\n" +
                "    const center = %s\n";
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
                "    demo(data) { \n" +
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
                "new JammedRangeManager(earth3d).demo(data)\n" +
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
        String content = String.format(template, radarData, centerData);
        FileUtil.writeString(content1 + content + content2, fileName, Charset.defaultCharset());
    }

    @Data
    static class Temp {
        int width;
        private int height;
        private int size;
        private List<InnerCoordinate> positions;
    }

    /**
     * 搜索两个雷达的位置
     *
     * @param rectangle
     * @param length
     * @param width
     * @param radarRadius
     * @param lineOfSightAnalyzer 通视工具类
     * @param radar1
     * @param radar2
     */
    private static void searchOpt(Coordinate rectangle, double length, double width, double radarRadius, double radarHeight, LineOfSightAnalyzer lineOfSightAnalyzer, Coordinate radar1, Coordinate radar2) throws Exception {
        double area = 0;
        radar1.x = rectangle.x;
        radar1.y = rectangle.y;
        Polygon radar1Polygon = null;

        int size = 10;
        double perLength = length / size;
        double perWidth = width / size;
        for (int i = 0; i < size + 1; i++) {
            Point3D tmpPoint3D = EarthPositionCalculateUtil.brokenLine(180, rectangle.x, rectangle.y, i * perWidth);
            for (int j = 0; j < size; j++) {
                Point3D tmpPoint3D1 = EarthPositionCalculateUtil.brokenLine(90, tmpPoint3D.getX(), tmpPoint3D.getY(), j * perLength);
                Coordinate[] circleCoordinates = coverWithBlock(new Coordinate(Math.toRadians(tmpPoint3D1.getX()), Math.toRadians(tmpPoint3D1.getY())), radarRadius, radarHeight, lineOfSightAnalyzer);
                double areaTmp = getArea(Collections.singletonList(circleCoordinates));
                if (areaTmp > area) {
                    area = areaTmp;
                    radar1.x = tmpPoint3D1.getX();
                    radar1.y = tmpPoint3D1.getY();
                    radar1Polygon = new GeometryFactory().createPolygon(circleCoordinates);
                }
            }
        }

        if (radar1Polygon == null) {
            throw new ServiceException("未获取到第一个雷达位置异常");
        }
        radar2.x = radar1.x;
        radar2.y = radar1.y;
        double area2 = area;
        for (int i = 0; i < size + 1; i++) {
            Point3D tmpPoint3D = EarthPositionCalculateUtil.brokenLine(180, rectangle.x, rectangle.y, i * perWidth);
            for (int j = 0; j < size; j++) {
                Point3D tmpPoint3D1 = EarthPositionCalculateUtil.brokenLine(90, tmpPoint3D.getX(), tmpPoint3D.getY(), j * perLength);
                Coordinate[] circleCoordinates = coverWithBlock(new Coordinate(Math.toRadians(tmpPoint3D1.getX()), Math.toRadians(tmpPoint3D1.getY())), radarRadius, radarHeight, lineOfSightAnalyzer);
                Geometry union;
                try {
                    union = radar1Polygon.union(new GeometryFactory().createPolygon(circleCoordinates));
                } catch (TopologyException e) {
                    e.printStackTrace();
                    throw e;
                }
                double areaTmp = getArea(union);
                if (areaTmp > area2) {
                    area2 = areaTmp;
                    radar2.x = tmpPoint3D1.getX();
                    radar2.y = tmpPoint3D1.getY();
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

        for (Coordinate tmp : coordinates) {
            // 获取当前最近可达点
            double lngRad = tmp.getX();
            double latRad = tmp.getY();

            double centerLngRad = center.x;
            double centerLatRad = center.y;

            double distance = Math.sqrt(Math.pow(lngRad - centerLngRad, 2) + Math.pow(latRad - centerLatRad, 2));
            // 运用通视计算获取离起始点最近的被遮挡的点
            Double[] lineOfSightClear = lineOfSightAnalyzer.isLineOfSightClear(centerLngRad, centerLatRad, radarHeight, lngRad, latRad, radarHeight, distance / 3);
            Double pointTmpX = lineOfSightClear[0];
            if (Double.isNaN(pointTmpX)) {
                // 无法获取到指定点位的高程数据，不被遮挡
                target.add(new Coordinate(lngRad, latRad));
            } else {
                target.add(new Coordinate(lineOfSightClear[0], lineOfSightClear[1]));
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
     * @param width
     * @param height
     * @param size
     * @param demData
     * @return
     * @throws Exception
     */
    public static List<List<Double>> radarPointCollection(double radarLng, double radarLat, double radarRadius, double radarHeight, int size, List<InnerCoordinate> demData) throws Exception {
        LineOfSightAnalyzer lineOfSightAnalyzer = new LineOfSightAnalyzer(new ElevationGrid(demData, size));

        double angleRadians = Math.toRadians(4);
        double radarLngRad = Math.toRadians(radarLng);
        double radarLatRad = Math.toRadians(radarLat);
//        double[] convert = coverter.convert(radarX, radarLatRad);
//        radarX = convert[0];
//        radarLatRad = convert[1];

        List<List<Double>> points = new ArrayList<>();

        for (double angle = -Math.PI / 2; angle < (Math.PI / 2) + angleRadians; angle += angleRadians) {
            if (angle > Math.PI / 2) {
                continue;
//                angle = Math.PI / 2;
            }

            for (double angle2 = -Math.PI; angle2 < Math.PI + angleRadians; angle2 += angleRadians) {

                if (angle2 > Math.PI) {
                    continue;
//                    angle2 = Math.PI;
                }

                double distance = radarRadius * Math.cos(angle);
                Point3D point3D = EarthPositionCalculateUtil.brokenLine(Math.toDegrees(angle2), radarLng, radarLat, distance);
//                double[] convert1 = coverter.convert(Math.toRadians(point3D.getX()), Math.toRadians(point3D.getY()));
//                double pointX = convert1[0];
//                double pointY = convert1[1];

                double pointLng = Math.toRadians(point3D.getX());
                double pointLat = Math.toRadians(point3D.getY());

                double tmpDis = Math.sqrt(Math.pow(pointLng - radarLngRad, 2) + Math.pow(pointLat - radarLatRad, 2));

                // 目标点的高度
                double pointRelativeHeight = Math.sqrt(Math.pow(radarRadius, 2) - Math.pow(distance, 2));
                // 如果angle < 0, 目标点的高度在雷达高度之下，反之在上
                double pointAbsHeight = radarHeight + (angle < 0 ? -pointRelativeHeight : pointRelativeHeight);

                double[] tmp = new double[3];
                tmp[0] = angle2;
                tmp[1] = angle;

                Double[] lineOfSightClear = lineOfSightAnalyzer.isLineOfSightClear(radarLngRad, radarLatRad, radarHeight, pointLng, pointLat, pointAbsHeight, tmpDis / 3);
                Double pointTmpX = lineOfSightClear[0];
                if (Double.isNaN(pointTmpX)) {
                    tmp[2] = radarRadius;
                } else {
                    double distanceTmp = EarthPositionCalculateUtil.calculateDistance(radarLng, radarLat, Math.toDegrees(lineOfSightClear[0]), Math.toDegrees(lineOfSightClear[1]));
                    if (distanceTmp > distance || distance == 0) {
                        tmp[2] = 0;
                    } else {
                        tmp[2] = distanceTmp * radarRadius / distance;
                    }
                }

                tmp[0] = Math.toDegrees(tmp[0]);
                tmp[1] = Math.toDegrees(tmp[1]);

//                tmp[2] = radarRadius;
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
        private final ElevationGrid grid;

        public ElevationInterpolator(ElevationGrid grid) {
            this.grid = grid;
        }

        /**
         * 获取指定点位的高程数据
         *
         * @param lngRad
         * @param latRad
         * @return
         */
        public Double getInterpolatedElevation(double lngRad, double latRad) {
            int col = (int) ((lngRad - grid.minLngRad) / grid.cellSizeLng);
            int row = (int) ((latRad - grid.minLatRad) / grid.cellSizeLat);

            // 计算当前点位临近的左下角点位和左上角点位
            double x1LngRad = grid.minLngRad + col * grid.cellSizeLng;
            double y1LatRad = grid.minLatRad + row * grid.cellSizeLat;
            double x2LngRad = x1LngRad + grid.cellSizeLng;
            double y2LatRad = y1LatRad + grid.cellSizeLat;

            Double q11 = grid.getElevation(x1LngRad, y1LatRad);
            Double q12 = grid.getElevation(x1LngRad, y2LatRad);
            Double q21 = grid.getElevation(x2LngRad, y1LatRad);
            Double q22 = grid.getElevation(x2LngRad, y2LatRad);

            // 未获取到高程数据，默认为0
            if (Double.isNaN(q11) || Double.isNaN(q12) || Double.isNaN(q21) || Double.isNaN(q22)) {
                return Double.NaN;
            }

            double dx = (lngRad - x1LngRad) / grid.cellSizeLng;
            double dy = (latRad - y1LatRad) / grid.cellSizeLat;

            double q1 = q11 * (1 - dx) + q21 * dx;
            double q2 = q12 * (1 - dx) + q22 * dx;

            return q1 * (1 - dy) + q2 * dy;
        }
    }

    @Data
    static class InnerCoordinate {
        private double latitude;
        private double longitude;
        private double height;
    }

    static class LineOfSightAnalyzer {
        private final ElevationInterpolator interpolator;

        public LineOfSightAnalyzer(ElevationGrid elevationGrid) {
            this.interpolator = new ElevationInterpolator(elevationGrid);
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
                double lngRad = lngRad1 + t * (lngRad2 - lngRad1);
                double latRad = latRad1 + t * (latRad2 - latRad1);
                double d5 = Math.toDegrees(lngRad);
                double d6 = Math.toDegrees(latRad);
                // 指定点的高程数据
                double demElevation = interpolator.getInterpolatedElevation(lngRad, latRad);
                double losElevation = elevation1 * (1 - t) + elevation2 * t;

                if (demElevation > losElevation) {
                    // 范围遮挡的点位和该点位的高程
                    return new Double[]{lngRad, latRad, demElevation};
                }
            }

            return new Double[]{Double.NaN};
        }
    }

}
