package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class CreateSelectionCriteriaCommand {

    @JsonIgnore
    private Long id;

    private String name;

    private String formula;

    private String description;
}
