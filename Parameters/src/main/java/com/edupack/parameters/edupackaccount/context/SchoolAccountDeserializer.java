package com.edupack.parameters.edupackaccount.context;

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
public class SchoolAccountDeserializer extends JsonDeserializer<SchoolAccount> {
    @Override
    public SchoolAccount deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        val id = p.readValueAs(Long.class);
        return isNull(id) ? null : BeanUtil.getBean(SchoolAccountService.class).findById(id);
    }
}
