package com.edupack.notifications.email.dto;

import lombok.Data;

@Data
public final class Subject {

    private String value;

    public Subject() {
    }

    public Subject(String value) {
        this.value = value;
    }
}
