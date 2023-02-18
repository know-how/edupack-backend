package com.edupack.encryption;

import org.hibernate.event.spi.PreLoadEvent;
import org.hibernate.event.spi.PreLoadEventListener;

import static com.edupack.encryption.EncryptUtils.decrypt;


public class EntityPreLoadEventLister implements PreLoadEventListener {

    private final TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter;

    public EntityPreLoadEventLister(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        this.textEncrypterAndDecrypterAttributeConverter = textEncrypterAndDecrypterAttributeConverter;
    }

    @Override
    public void onPreLoad(PreLoadEvent event) {
        decrypt(event.getState(), event.getPersister(), event.getEntity(), textEncrypterAndDecrypterAttributeConverter);
    }

}
