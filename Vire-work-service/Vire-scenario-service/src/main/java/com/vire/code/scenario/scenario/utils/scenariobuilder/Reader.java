package com.vire.code.scenario.scenario.utils.scenariobuilder;

import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class Reader {

    private final Workbook workbook;

    public Reader(InputStream is) {
        try {
            this.workbook = new XSSFWorkbook(is);
        } catch (IOException e) {
            throw new ServiceException("Excel 解析失败");
        }
    }

    public Scenario readScenario() {
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null) {
            return null;
        }

        Scenario scenario = new Scenario();

        Row nameRow = sheet.getRow(0);
        if (nameRow != null) {
            Cell nameCell = nameRow.getCell(1);
            if (nameCell != null) {
                scenario.setName(nameCell.getStringCellValue());
            }
        }

        Row startTimeRow = sheet.getRow(1);
        if (startTimeRow != null) {
            Cell startTimeCell = startTimeRow.getCell(1);
            if (startTimeCell != null) {
                scenario.setStartTime(startTimeCell.getStringCellValue());
            }
        }

        Row durationRow = sheet.getRow(2);
        if (durationRow != null) {
            Cell durationCell = durationRow.getCell(1);
            if (durationCell != null) {
                scenario.setDuration(durationCell.getStringCellValue());
            }
        }

        scenario.setPlatforms(readPlatforms());
        scenario.setRoutes(readRoutes());

        return scenario;
    }

    private List<Platform> readPlatforms() {
        Sheet sheet = workbook.getSheetAt(1);
        if (sheet == null) {
            return null;
        }

        List<Platform> platforms = new ArrayList<>();

        int lastRowNum = sheet.getPhysicalNumberOfRows();
        for (int i = 1; i <= lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Platform platform = new Platform();

            Cell nameCell = row.getCell(0);
            if (nameCell != null) {
                platform.setName(nameCell.getStringCellValue());
            }

            if (StringUtils.isEmpty(platform.getName())) {
                continue;
            }

            Cell sideCell = row.getCell(1);
            if (sideCell != null) {
                platform.setSide(sideCell.getStringCellValue());
            }
            Cell typeCell = row.getCell(2);
            if (typeCell != null) {
                platform.setType(typeCell.getStringCellValue());
            }
            Cell latCell = row.getCell(3);
            if (latCell != null) {
                platform.setLatitude(latCell.getStringCellValue());
            }
            Cell lonCell = row.getCell(4);
            if (lonCell != null) {
                platform.setLongitude(lonCell.getStringCellValue());
            }
            Cell altCell = row.getCell(5);
            if (altCell != null) {
                platform.setAltitude(altCell.getStringCellValue());
            }
            Cell headingCell = row.getCell(6);
            if (headingCell != null) {
                platform.setHeading(headingCell.getStringCellValue());
            }

            platforms.add(platform);
        }

        return platforms;
    }

    private List<Route> readRoutes() {
        Sheet sheet = workbook.getSheetAt(2);
        if (sheet == null) {
            return null;
        }

        int lastRowNum = sheet.getPhysicalNumberOfRows();

        List<Route> routes = new ArrayList<>();
        String lastName = null;
        Map<String, List<Route.Waypoint>> waypointsMap = new HashMap<>();
        for (int i = 1; i <= lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }

            Cell nameCell = row.getCell(0);
            if (nameCell != null) {
                String name = nameCell.getStringCellValue();
                if (StringUtils.isNotBlank(name)) {
                    lastName = name;

                    Route route = new Route();
                    route.setName(name);
                    Cell platformsCell = row.getCell(1);
                    if (platformsCell != null) {
                        String[] platforms = StringUtils.split(platformsCell.getStringCellValue(), ",");
                        route.setPlatforms(Arrays.asList(platforms));
                    }
                    routes.add(route);
                }
            }

            Route.Waypoint waypoint = new Route.Waypoint();
            Cell latCell = row.getCell(2);
            if (latCell != null) {
                waypoint.setLatitude(latCell.getStringCellValue());
            }
            Cell lonCell = row.getCell(3);
            if (lonCell != null) {
                waypoint.setLongitude(lonCell.getStringCellValue());
            }
            Cell altCell = row.getCell(4);
            if (altCell != null) {
                waypoint.setAltitude(altCell.getStringCellValue());
            }
            Cell speedCell = row.getCell(5);
            if (speedCell != null) {
                waypoint.setSpeed(speedCell.getStringCellValue());
            }

            if (lastName != null) {
                waypointsMap.computeIfAbsent(lastName, k -> new ArrayList<>()).add(waypoint);
            }
        }

        for (Route route : routes) {
            route.setWaypoints(waypointsMap.get(route.getName()));
        }

        return routes;
    }

}
