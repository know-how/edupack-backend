package com.edupack.parameters.bank.context;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.edupack.commons.beans.BeanUtil;
import lombok.val;

import java.io.IOException;

import static java.util.Objects.isNull;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public class BankDeserializer extends JsonDeserializer<Bank> {
    @Override
    public Bank deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        val id = p.readValueAs(Long.class);
        return isNull(id) ? null : BeanUtil.getBean(BankService.class).findById(id);
    }
}
