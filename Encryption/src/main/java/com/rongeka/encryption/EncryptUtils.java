package com.edupack.encryption;

import lombok.val;
import org.hibernate.persister.entity.EntityPersister;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

import static java.util.Objects.nonNull;

class EncryptUtils {

    private EncryptUtils() {
    }


    static void encrypt(Object[] state, EntityPersister persister, Object entity, TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {

        val propertyNames = persister.getPropertyNames();

        final ReflectionUtils.FieldFilter fieldFilter =
                (Field field) -> nonNull(AnnotationUtils.findAnnotation(field, Encrypted.class));

        final ReflectionUtils.FieldCallback fieldCallback = (Field field) -> {

            int propertyIndex = findPropertyIndex(propertyNames, field.getName());

            Object currentValue = state[propertyIndex];

            if (nonNull(currentValue)) {
                if (!(currentValue instanceof String)) {
                    throw new IllegalStateException("Encrypted annotation was used on a non-String field");
                }
                state[propertyIndex] = textEncrypterAndDecrypterAttributeConverter.convertToDatabaseColumn(currentValue.toString());
            }
        };

        ReflectionUtils.doWithFields(entity.getClass(), fieldCallback, fieldFilter);
    }

    static void decrypt(Object[] state, EntityPersister persister, Object entity, TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {

        val propertyNames = persister.getPropertyNames();

        final ReflectionUtils.FieldFilter fieldFilter =
                (Field field) -> nonNull(AnnotationUtils.findAnnotation(field, Encrypted.class));

        final ReflectionUtils.FieldCallback fieldCallback = (Field field) -> {

            int propertyIndex = findPropertyIndex(propertyNames, field.getName());

            Object currentValue = state[propertyIndex];

            if (nonNull(currentValue)) {
                if (!(currentValue instanceof String)) {
                    throw new IllegalStateException("Encrypted annotation was used on a non-String field");
                }
                state[propertyIndex] = textEncrypterAndDecrypterAttributeConverter.convertToEntityAttribute(currentValue.toString());
            }

        };

        ReflectionUtils.doWithFields(entity.getClass(), fieldCallback, fieldFilter);

    }

    static int findPropertyIndex(String[] propertyNames, String name) {
        for (int i = 0; i < propertyNames.length; i++) {
            if (name.equals(propertyNames[i])) {
                return i;
            }
        }
        throw new IllegalArgumentException("No property was found for name " + name);
    }

}
