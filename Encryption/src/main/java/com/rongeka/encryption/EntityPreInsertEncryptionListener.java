package com.edupack.encryption;

import org.hibernate.event.spi.PreInsertEvent;
import org.hibernate.event.spi.PreInsertEventListener;

public class EntityPreInsertEncryptionListener implements PreInsertEventListener {

    private final TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter;

    public EntityPreInsertEncryptionListener(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        this.textEncrypterAndDecrypterAttributeConverter = textEncrypterAndDecrypterAttributeConverter;
    }

    @Override
    public boolean onPreInsert(PreInsertEvent event) {

        EncryptUtils.encrypt(event.getState(), event.getPersister(), event.getEntity(), textEncrypterAndDecrypterAttributeConverter);
        return false;
    }


}
