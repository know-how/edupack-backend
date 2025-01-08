package com.edupack.commons.validations;

import lombok.Data;
import lombok.val;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.io.Serializable;
import java.util.Set;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.commons.validations
 * @Date 7/11/2022
 */
@Data
@Embeddable
public class RequiredField implements Serializable {

    @Column
    @Enumerated(EnumType.STRING)
    private FieldType fieldType;

    @Column
    private String name;

    @Column
    private String displayName;

    @Column
    private boolean optional;

    @Column
    private String hint;

    public boolean isOptional() {
        return optional;
    }

    public Boolean getOptional() {
        return optional;
    }

    public static void validateRequiredFields(Set<RequiredFieldValue> targetFields, Set<RequiredField> requiredFields) {

        if (isNull(requiredFields) || requiredFields.isEmpty()) {
            return;
        }

        val nonOptionalRequireFieldsPresent = requiredFields.stream().anyMatch(field-> !field.optional);

        if (nonOptionalRequireFieldsPresent && (isNull(targetFields) || targetFields.isEmpty())) {
            throw new IllegalStateException("Required fields must be provided");
        }

        requiredFields.forEach(requiredField -> {

            if (!(requiredField.optional)) {
                val hasBeenSupplied = nonNull(
                        targetFields.stream()
                                .filter(requiredFieldValue -> requiredFieldValue.getName()
                                        .equalsIgnoreCase(requiredField.getName()))
                                .findFirst().orElse(null)
                );
                if (!(hasBeenSupplied))
                    throw new IllegalStateException(String.format("%s field should be supplied", requiredField.getName()));
            }

        });


    }


}
 