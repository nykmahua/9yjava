package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import org.junit.jupiter.api.Test;

class EquivalentPlatformHelperTest {

    @Test
    void create() {
        EquivalentPlatformCreateRequest request = new EquivalentPlatformCreateRequest();
        request.setScenarioEditId(null);
        request.setLatitude(1);
        request.setLongitude(-1);
        request.setAltitude(1);
        request.setAltitudeUnit("km");
        request.setDetectRange(10);
        request.setDetectRangeUnit("km");
        request.setDetectProbability(0.5);
        String script = EquivalentPlatformHelper.createPlatformScript(request);
        System.out.println(script);
    }

}