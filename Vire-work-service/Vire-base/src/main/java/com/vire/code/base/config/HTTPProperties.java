package com.vire.code.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "http")
public class HTTPProperties {

    private String host_dify = "http://localhost";

    private String api_key_dify = "";

    private String hg_poi_address = "http://127.0.0.1:8088/freexserver/dataserver/poi/query/place";


}
