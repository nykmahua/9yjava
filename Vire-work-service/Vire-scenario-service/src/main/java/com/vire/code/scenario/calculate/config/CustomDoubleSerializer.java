package com.vire.code.scenario.calculate.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Objects;

/**
 * @author vire
 * @date 2022/10/24 14:31
 */
public class CustomDoubleSerializer extends JsonSerializer<Double> {

    final  String pattern = ".######";
    final DecimalFormat decimalFormat = new DecimalFormat(pattern);


    /**
     * @param value
     * @param gen
     * @param serializers
     * @throws IOException
     */
    @Override
    public void serialize(Double value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (Objects.isNull(value)){
            gen.writeNull();
        }else {
            String formatValue = decimalFormat.format(value);
            gen.writeNumber(formatValue);
        }
    }
}
