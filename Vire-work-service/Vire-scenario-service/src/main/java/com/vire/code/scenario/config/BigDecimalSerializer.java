package com.vire.code.scenario.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdScalarSerializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/5 11:32
 */
public class BigDecimalSerializer extends StdScalarSerializer<BigDecimal> {

    public BigDecimalSerializer() {
        super(BigDecimal.class, false);
    }

    @Override
    public void serialize(BigDecimal bigDecimal, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (Objects.nonNull(bigDecimal)) {
            jsonGenerator.writeString(bigDecimal.stripTrailingZeros().toPlainString());
        } else {
            jsonGenerator.writeNull();
        }
    }
}
