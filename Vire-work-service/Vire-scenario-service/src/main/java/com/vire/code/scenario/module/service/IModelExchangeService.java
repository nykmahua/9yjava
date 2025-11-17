package com.vire.code.scenario.module.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface IModelExchangeService {

    void exportAll(OutputStream os) throws IOException;

    void exportComponents(OutputStream os, Long... filterIds) throws IOException;

    void exportPlatformCategories(OutputStream os, Long... filterIds) throws IOException;

    void exportPlatformTypes(OutputStream os, Long... filterIds) throws IOException;

    void exportComponentGroups(OutputStream os, Long... filterIds) throws IOException;

    void importAll(InputStream is) throws IOException;

}
