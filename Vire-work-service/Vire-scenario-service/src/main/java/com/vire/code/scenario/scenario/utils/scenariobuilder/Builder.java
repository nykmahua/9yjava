package com.vire.code.scenario.scenario.utils.scenariobuilder;


import java.util.List;

public class Builder {

    public static String build(Scenario scenario) {
        StringBuilder sb = new StringBuilder();

        writeEventPipe(sb);
        sb.append("\n");
        writeScenario(scenario, sb);
        sb.append("\n");
        writePlatformType(sb);
        sb.append("\n");
        writeRoutes(scenario, sb);
        sb.append("\n");
        writePlatforms(scenario, sb);
        sb.append("\n");

        return sb.toString();
    }

    private static void writeEventPipe(StringBuilder sb) {
        sb.append("event_pipe\n");
        sb.append("   file output/review.aer\n");
        sb.append("   use_preset full\n");
        sb.append("end_event_pipe\n");
    }

    private static void writeScenario(Scenario scenario, StringBuilder sb) {
        sb.append("end_time ").append(scenario.getDuration()).append("\n");
    }


    private static void writeRoutes(Scenario scenario, StringBuilder sb) {
        List<Route> routes = scenario.getRoutes();
        if (routes == null || routes.isEmpty()) {
            return;
        }

        for (Route route : routes) {
            sb.append("route ").append(route.getName()).append("\n");
            List<Route.Waypoint> waypoints = route.getWaypoints();
            if (waypoints == null || waypoints.isEmpty()) {
                continue;
            }
            for (Route.Waypoint waypoint : waypoints) {
                sb.append("  position ").
                        append(waypoint.getLatitude()).append(" ").
                        append(waypoint.getLongitude()).
                        append(" altitude ").append(waypoint.getAltitude()).append(" msl ").
                        append(" speed ").
                        append(waypoint.getSpeed()).append("\n");
            }
            sb.append("end_route\n");
        }
    }


    private static void writePlatforms(Scenario scenario, StringBuilder sb) {
        List<Platform> platforms = scenario.getPlatforms();
        if (platforms == null || platforms.isEmpty()) {
            return;
        }

        List<Route> routes = scenario.getRoutes();

        for (Platform platform : platforms) {
            String side = platform.getSide();
            switch (side) {
                case "蓝方":
                    platform.setSide("blue");
                    break;
                case "红方":
                    platform.setSide("red");
                    break;
            }

            String routeName = "";
            for (Route route : routes) {
                List<String> aPlatforms = route.getPlatforms();
                if (aPlatforms == null || aPlatforms.isEmpty()) {
                    continue;
                }
                if (aPlatforms.contains(platform.getName())) {
                    routeName = route.getName();
                }
            }

            sb.append("platform ").append(platform.getName()).append(" F-35C\n").
                    append("   side ").append(platform.getSide()).append("\n").
                    append("   use_route ").append(routeName).append("\n").
                    append("   heading ").append(platform.getHeading()).append("\n").
                    append("   position ").append(platform.getLatitude()).append(" ").append(platform.getLongitude()).
                    append("   altitude ").append(platform.getAltitude()).append("\n").
                    append("end_platform\n").append("\n");
        }
    }

    private static void writePlatformType(StringBuilder sb) {
        sb.append("platform_type F-35C WSF_PLATFORM\n");
        sb.append("   icon f-35\n");
        sb.append("   mover WSF_AIR_MOVER\n");
        sb.append("   end_mover\n");
        sb.append("end_platform_type\n");
    }

}
