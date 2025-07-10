package com.vire.code.scenario.scenario.utils;

import com.aspose.words.License;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.InputStream;


@Component
public class WordsUtil {

    @PostConstruct
    public void setLicense() throws Exception {
        InputStream is = WordsUtil.class.getClassLoader().getResourceAsStream("aspose/license.xml");
        License license = new License();
        license.setLicense(is);
    }

}
