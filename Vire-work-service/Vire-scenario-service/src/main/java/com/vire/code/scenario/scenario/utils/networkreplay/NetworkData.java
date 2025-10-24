package com.vire.code.scenario.scenario.utils.networkreplay;

import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
public class NetworkData implements Comparable<NetworkData> {
    private double time;
    private String type;
    private String net;
    private String srcPlat;
    private double srcPlatLat;
    private double srcPlatLon;
    private String srcComm;
    private String tgtPlat;
    private double tgtPlatLat;
    private double tgtPlatLon;
    private String tgtComm;

    @Override
    public int compareTo(@NotNull NetworkData o) {
        double t2 = o.getTime();
        if (time > t2) {
            return 1;
        } else if (time < t2) {
            return -1;
        }
        return 0;
    }
}
