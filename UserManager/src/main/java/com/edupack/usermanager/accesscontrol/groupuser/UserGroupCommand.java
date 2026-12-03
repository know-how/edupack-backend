package com.edupack.usermanager.accesscontrol.groupuser;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class UserGroupCommand {

    private long userId;

    private List<Long> groupIds = new ArrayList<>();

}
