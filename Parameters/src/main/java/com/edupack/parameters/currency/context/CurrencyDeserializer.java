package com.edupack.parameters.currency.context;

import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.services.CurrencyService;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.edupack.commons.beans.BeanUtil;
import lombok.val;

import java.io.IOException;

import static java.util.Objects.isNull;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class CurrencyDeserializer extends StdDeserializer<SystemCurrency> {

    protected CurrencyDeserializer() {
        super(SystemCurrency.class);
    }

    @Override
    public SystemCurrency deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {

        val code = p.readValueAs(String.class);

        if(isNull(code)){
            return null;
        }

        return BeanUtil.getBean(CurrencyService.class).findByCode(code);
    }
}
