package com.vire.code.scenario.scenario.service;

import java.io.IOException;
import java.io.InputStream;

public interface IScenarioCreateService {

    Long createFromExcel(InputStream inputStream) throws IOException;

}
