package com.edupack.encryption;

import org.hibernate.event.spi.PreUpdateEvent;
import org.hibernate.event.spi.PreUpdateEventListener;

import static com.edupack.encryption.EncryptUtils.encrypt;

public class EntityPreUpdateEventListener implements PreUpdateEventListener {

    private final TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter;

    public EntityPreUpdateEventListener(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        this.textEncrypterAndDecrypterAttributeConverter = textEncrypterAndDecrypterAttributeConverter;
    }

    @Override
    public boolean onPreUpdate(PreUpdateEvent event) {

        encrypt(event.getState(), event.getPersister(), event.getEntity(), textEncrypterAndDecrypterAttributeConverter);
        return false;
    }


}
