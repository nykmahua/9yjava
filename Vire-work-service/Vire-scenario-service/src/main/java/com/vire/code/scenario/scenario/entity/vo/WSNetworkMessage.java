package com.vire.code.scenario.scenario.entity.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
@AllArgsConstructor
public class WSNetworkMessage<T> implements Comparable<WSNetworkMessage<?>> {
    private String type;
    private long time;
    private T data;

    @Override
    public int compareTo(@NotNull WSNetworkMessage<?> o) {
        long t2 = o.getTime();
        if (time > t2) {
            return 1;
        } else if (time < t2) {
            return -1;
        }
        return 0;
    }
}
