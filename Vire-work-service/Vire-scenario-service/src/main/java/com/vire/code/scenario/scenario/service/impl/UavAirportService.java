package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.UavAirportForm;
import com.vire.code.scenario.scenario.entity.form.UavAirportPointsForm;
import com.vire.code.scenario.scenario.entity.model.UavAirport;
import com.vire.code.scenario.scenario.entity.model.UavAirportPoint;
import com.vire.code.scenario.scenario.entity.vo.UavAirportVO;
import com.vire.code.scenario.scenario.mapper.UavAirportMapper;
import com.vire.code.scenario.scenario.mapper.UavAirportPointMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UavAirportService {
    private final UavAirportMapper airportMapper;
    private final UavAirportPointMapper pointMapper;

    public UavAirportService(UavAirportMapper airportMapper, UavAirportPointMapper pointMapper) {
        this.airportMapper = airportMapper;
        this.pointMapper = pointMapper;
    }

    @Transactional(readOnly = true)
    public List<UavAirportVO> list() {
        List<UavAirport> airports = airportMapper.selectList(new QueryWrapper<UavAirport>().orderByAsc("ID"));
        if (airports.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> ids = airports.stream().map(UavAirport::getId).collect(Collectors.toList());
        Map<String, List<UavAirportPoint>> points = pointMapper.selectList(new QueryWrapper<UavAirportPoint>()
                        .in("AIRPORT_ID", ids).orderByAsc("POINT_NO"))
                .stream().collect(Collectors.groupingBy(UavAirportPoint::getAirportId));
        return airports.stream().map(airport -> toVO(airport,
                points.getOrDefault(airport.getId(), Collections.emptyList()))).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UavAirportVO get(String id) {
        UavAirport airport = requireAirport(airportMapper.selectById(id));
        return toVO(airport, selectPoints(id));
    }

    @Transactional(rollbackFor = Exception.class)
    public UavAirportVO create(UavAirportForm form) {
        if (form == null) {
            throw invalid("机场信息不能为空");
        }
        UavAirport airport = new UavAirport();
        airport.setId(UUID.randomUUID().toString());
        airport.setName(requiredText(form.getName(), 200, "机场中文名"));
        airport.setNameEn(requiredText(form.getNameEn(), 200, "机场英文名"));
        airport.setImage(storedImage(requiredText(form.getImage(), 2000, "机场图片")));
        airport.setIataCode(optionalText(form.getIataCode(), 20, "IATA代码"));
        airport.setTerrainDirectory(optionalText(form.getTerrainDirectory(), 200, "地形目录"));
        // 在入库前验证上传路径能够转换成浏览器URL，失败时不留下半条机场数据。
        UavAirportVO result = toVO(airport, Collections.emptyList());
        airportMapper.insert(airport);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        // 与点位保存使用同一把数据库行锁，避免删除期间又插入点位。
        if (airportMapper.selectForUpdate(id) == null) {
            return;
        }
        pointMapper.delete(new QueryWrapper<UavAirportPoint>().eq("AIRPORT_ID", id));
        if (airportMapper.deleteById(id) != 1) {
            throw new ServiceException("删除机场失败");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public UavAirportVO savePoints(String id, UavAirportPointsForm form) {
        if (form == null || form.getPoints() == null) {
            throw invalid("points必须提供，清空点位请传空数组");
        }
        UavAirport airport = requireAirport(airportMapper.selectForUpdate(id));
        Set<String> ownedIds = selectPoints(id).stream().map(UavAirportPoint::getId).collect(Collectors.toSet());
        Set<String> submittedIds = new HashSet<>();
        Set<Integer> numbers = new HashSet<>();
        List<UavAirportPoint> records = new ArrayList<>();
        for (UavAirportVO.Point point : form.getPoints()) {
            validatePoint(point, form.getPoints().size());
            if (!numbers.add(point.getPointNo())) {
                throw invalid("点位序号不能重复，必须从1开始连续编号");
            }
            if (point.getId() != null) {
                if (!ownedIds.contains(point.getId())) {
                    throw invalid("点位ID不存在或不属于当前机场");
                }
                if (!submittedIds.add(point.getId())) {
                    throw invalid("点位ID不能重复");
                }
            }
            records.add(toRecord(id, point));
        }
        records.sort(Comparator.comparing(UavAirportPoint::getPointNo));
        // 保留已提交点位的ID；事务内替换允许安全交换序号，也会删除遗漏的旧点位。
        // 删除条件始终限定机场，所有校验先完成；任何插入失败都会回滚整组。
        pointMapper.delete(new QueryWrapper<UavAirportPoint>().eq("AIRPORT_ID", id));
        for (UavAirportPoint record : records) {
            pointMapper.insert(record);
        }
        return toVO(airport, records);
    }

    private List<UavAirportPoint> selectPoints(String airportId) {
        return pointMapper.selectList(new QueryWrapper<UavAirportPoint>()
                .eq("AIRPORT_ID", airportId).orderByAsc("POINT_NO"));
    }

    private UavAirport requireAirport(UavAirport airport) {
        if (airport == null) {
            throw invalid("机场不存在");
        }
        return airport;
    }

    private void validatePoint(UavAirportVO.Point point, int size) {
        if (point == null) {
            throw invalid("点位不能为空");
        }
        requiredText(point.getName(), 200, "点位名称");
        if (point.getPointNo() == null || point.getPointNo() < 1 || point.getPointNo() > size) {
            throw invalid("点位序号必须从1开始连续编号");
        }
        validatePosition(point, "无人机");
        if (point.getImagePosition() == null) {
            throw invalid("图片位置不能为空");
        }
        range(point.getImagePosition().getX(), 0, 100, "图片X百分比");
        range(point.getImagePosition().getY(), 0, 100, "图片Y百分比");
        if (point.getGroundStation() != null) {
            validatePosition(point.getGroundStation(), "地面站");
        }
    }

    private void validatePosition(UavAirportVO.PlatformPosition position, String label) {
        range(position.getLongitude(), -180, 180, label + "经度");
        range(position.getLatitude(), -90, 90, label + "纬度");
        finite(position.getAltitude(), label + "高度");
        finite(position.getHeading(), label + "航向");
        if (position.getHeading() < 0 || position.getHeading() >= 360) {
            throw invalid(label + "航向必须大于等于0且小于360");
        }
        if (!"agl".equals(position.getAltitudeReference()) && !"msl".equals(position.getAltitudeReference())) {
            throw invalid(label + "高度参考必须是agl或msl");
        }
    }

    private void range(Double value, double min, double max, String label) {
        finite(value, label);
        if (value < min || value > max) {
            throw invalid(label + "超出范围[" + min + ", " + max + "]");
        }
    }

    private void finite(Double value, String label) {
        if (value == null || !Double.isFinite(value)) {
            throw invalid(label + "必须是有限数值");
        }
    }

    private String requiredText(String value, int maxLength, String label) {
        String result = optionalText(value, maxLength, label);
        if (result == null) {
            throw invalid(label + "不能为空");
        }
        return result;
    }

    private String optionalText(String value, int maxLength, String label) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String result = value.trim();
        if (result.length() > maxLength) {
            throw invalid(label + "不能超过" + maxLength + "个字符");
        }
        return result;
    }

    private UavAirportPoint toRecord(String airportId, UavAirportVO.Point point) {
        UavAirportPoint record = new UavAirportPoint();
        BeanUtils.copyProperties(point, record);
        record.setId(point.getId() == null ? UUID.randomUUID().toString() : point.getId());
        record.setAirportId(airportId);
        record.setName(point.getName().trim());
        record.setImageX(point.getImagePosition().getX());
        record.setImageY(point.getImagePosition().getY());
        // 地面站完全由用户提供，缺省时五个字段均保持NULL，绝不复制无人机坐标。
        UavAirportVO.PlatformPosition ground = point.getGroundStation();
        if (ground != null) {
            record.setGroundLongitude(ground.getLongitude());
            record.setGroundLatitude(ground.getLatitude());
            record.setGroundAltitude(ground.getAltitude());
            record.setGroundAltitudeReference(ground.getAltitudeReference());
            record.setGroundHeading(ground.getHeading());
        }
        return record;
    }

    private UavAirportVO toVO(UavAirport airport, List<UavAirportPoint> records) {
        UavAirportVO result = new UavAirportVO();
        BeanUtils.copyProperties(airport, result);
        result.setImage(imageUrl(airport.getImage()));
        result.setPoints(records.stream().map(record -> {
            UavAirportVO.Point point = new UavAirportVO.Point();
            BeanUtils.copyProperties(record, point);
            UavAirportVO.ImagePosition imagePosition = new UavAirportVO.ImagePosition();
            imagePosition.setX(record.getImageX());
            imagePosition.setY(record.getImageY());
            point.setImagePosition(imagePosition);
            if (record.getGroundLongitude() != null) {
                UavAirportVO.PlatformPosition ground = new UavAirportVO.PlatformPosition();
                ground.setLongitude(record.getGroundLongitude());
                ground.setLatitude(record.getGroundLatitude());
                ground.setAltitude(record.getGroundAltitude());
                ground.setAltitudeReference(record.getGroundAltitudeReference());
                ground.setHeading(record.getGroundHeading());
                point.setGroundStation(ground);
            }
            return point;
        }).collect(Collectors.toList()));
        return result;
    }

    private String imageUrl(String image) {
        String stored = storedImage(image);
        if (stored.startsWith("scenario-image/")) {
            return "/minioFile/" + stored;
        }
        return stored;
    }

    private String storedImage(String image) {
        if (image == null || image.contains("..") || image.contains("\\")
                || image.contains("\r") || image.contains("\n")) {
            throw invalid("机场图片路径不合法");
        }
        String objectPath = image;
        if (objectPath.startsWith("/minioFile/")) {
            objectPath = objectPath.substring("/minioFile/".length());
        } else if (objectPath.startsWith("/scenario-image/")) {
            objectPath = objectPath.substring(1);
        }
        if (objectPath.startsWith("scenario-image/") && objectPath.length() > "scenario-image/".length()
                && !objectPath.contains("?") && !objectPath.contains("#")) {
            return objectPath;
        }
        // 兼容已保存的其他MinIO桶代理图片，不改变用户自定义图片地址。
        if (image.startsWith("/minioFile/") && objectPath.contains("/")
                && !objectPath.endsWith("/") && !image.contains("?") && !image.contains("#")) {
            return image;
        }
        try {
            URI uri = URI.create(image);
            if (("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null) {
                String query = uri.getRawQuery();
                if (query != null && (query.toLowerCase(Locale.ROOT).contains("x-amz-")
                        || query.toLowerCase(Locale.ROOT).contains("signature="))) {
                    throw invalid("机场图片不能保存临时签名URL，请使用上传接口返回的永久对象路径");
                }
                return image;
            }
        } catch (IllegalArgumentException e) {
            throw invalid("机场图片URL格式错误");
        }
        throw invalid("机场图片必须是永久HTTP(S)地址或scenario-image对象路径；旧机场请先执行图片迁移工具");
    }

    private ServiceException invalid(String message) {
        return new ServiceException(SystemErrorType.ARGUMENT_NOT_VALID, message);
    }
}
