package com.edupack.usermanager.group.Models;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.edupack.commons.beans.BeanUtil;
import com.edupack.usermanager.group.service.GroupService;
import lombok.val;

import java.io.IOException;

import static java.util.Objects.isNull;

public class GroupDeserializer extends StdDeserializer<UserGroup> {

    public GroupDeserializer() {
        super(UserGroup.class);
    }

    @Override
    public UserGroup deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {

        val groupId = jsonParser.readValueAs(Long.class);

        if (isNull(groupId)) {
            return null;
        }

        val groupService = BeanUtil.getBean(GroupService.class);

        return groupService.findById(groupId);
    }
}
