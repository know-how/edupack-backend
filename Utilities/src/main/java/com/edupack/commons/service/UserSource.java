package com.edupack.commons.service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.usermanager.user.service
 * @DATE : 06/16/2025
 */
public interface UserSource {

    // Returns the unique ID of the source entity.
    Long getId();

    // Returns the email address to be used for the user account.
    String getEmailForUserAccount();

    // Returns the full name for display purposes.
    String getFullNameForUserAccount();

    // Returns a unique identifier for the type of source (e.g., "STUDENT", "EMPLOYEE")
    String getUserSourceType();
}