package com.edupack.eventmanagement.service;

import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

public interface EventManagementService {

    List<Map<String, Object>> all();

    List<Map<String, Object>> upcoming(int limit);

    List<Map<String, Object>> list(String status, String type, String search);

    Map<String, Object> get(Long id);

    Map<String, Object> create(Map<String, Object> body);

    Map<String, Object> update(Long id, Map<String, Object> body);

    Map<String, Object> updateStatus(Long id, Map<String, Object> body);

    Map<String, Object> delete(Long id);

    Map<String, Object> categories();

    List<Map<String, Object>> registrations(Long eventId, String status, String search);

    Map<String, Object> createRegistration(Map<String, Object> body);

    Map<String, Object> updateRegistrationStatus(Long id, Map<String, Object> body);

    Map<String, Object> deleteRegistration(Long id);

    Map<String, Object> summary();

    Map<String, Object> calendar(String start, String end, Authentication authentication);
}
