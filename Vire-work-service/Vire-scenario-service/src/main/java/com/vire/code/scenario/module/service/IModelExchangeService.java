package com.vire.code.scenario.module.service;

import java.io.IOException;
import java.io.OutputStream;

public interface IModelExchangeService {

    void exportComponents(OutputStream os, Long... filterIds) throws IOException;

    void exportPlatformTypes(OutputStream os, Long... filterIds) throws IOException;

    void exportAll(OutputStream os) throws IOException;

    void exportComponentGroups(OutputStream os, Long... filterIds) throws IOException;

}
