package com.edupack.encryption;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
@Slf4j
public class Config {

    @PostConstruct
    public void init() {
        log.info("### Encryption beans created successfully");
    }


    @Bean
    public EncryptionBeanPostProcessor encryptionBeanPostProcessor(EntityPreLoadEventLister entityPreLoadEventLister,
                                                                                              EntityPreInsertEncryptionListener entityPreInsertEncryptionListener,
                                                                                              EntityPreUpdateEventListener entityPreUpdateEventListener) {
        return new EncryptionBeanPostProcessor(entityPreLoadEventLister, entityPreInsertEncryptionListener,
                entityPreUpdateEventListener);
    }

    @Bean
    public EntityPreLoadEventLister entityPreLoadEventLister(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        return new EntityPreLoadEventLister(textEncrypterAndDecrypterAttributeConverter);
    }

    @Bean
    public EntityPreInsertEncryptionListener entityPreInsertEncryptionListener(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        return new EntityPreInsertEncryptionListener(textEncrypterAndDecrypterAttributeConverter);
    }

    @Bean
    public EntityPreUpdateEventListener entityPreUpdateEventListener(TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter) {
        return new EntityPreUpdateEventListener(textEncrypterAndDecrypterAttributeConverter);
    }

    @Bean
    public TextEncrypterAndDecrypterAttributeConverter textEncrypterAndDecrypterAttributeConverter() {
        return new TextEncrypterAndDecrypterAttributeConverter();
    }

}
