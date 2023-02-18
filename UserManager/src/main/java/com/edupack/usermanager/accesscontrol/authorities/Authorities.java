package com.edupack.usermanager.accesscontrol.authorities;

public enum Authorities {

    CREATE_USER("Create User"),
    UPDATE_USER("Update User"),
    DISABLE_USER("Disable User"),
    LOCK_USER("Lock User"),

    CREATE_GROUP_AUTHORITY("Can assign authority to group"),
    DELETE_GROUP_AUTHORITY("Can delete authority from group"),

    CREATE_GROUP_USER("Can assign group to a user"),

    CREATE_USER_AUTHORITY("Can assign authority to a user"),
    DELETE_USER_AUTHORITY("Can delete authority from user"),

    CREATE_GROUP("Can create a group"),
    UPDATE_GROUP("Can update group details");


    public final String description;

    Authorities(String description) {
        this.description = description;
    }
}
