package com.edupack.encryption;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.internal.SessionFactoryImpl;
import org.hibernate.jpa.HibernateEntityManagerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

import jakarta.persistence.EntityManagerFactory;

@Slf4j
public class EncryptionBeanPostProcessor implements BeanPostProcessor {

    private final EntityPreLoadEventLister entityPreLoadEventLister;

    private final EntityPreInsertEncryptionListener entityPreInsertEncryptionListener;

    private final EntityPreUpdateEventListener entityPreUpdateEventListener;

    public EncryptionBeanPostProcessor(EntityPreLoadEventLister entityPreLoadEventLister,
                                       EntityPreInsertEncryptionListener entityPreInsertEncryptionListener,
                                       EntityPreUpdateEventListener entityPreUpdateEventListener) {
        this.entityPreLoadEventLister = entityPreLoadEventLister;
        this.entityPreInsertEncryptionListener = entityPreInsertEncryptionListener;
        this.entityPreUpdateEventListener = entityPreUpdateEventListener;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof EntityManagerFactory) {
            HibernateEntityManagerFactory hibernateEntityManagerFactory = (HibernateEntityManagerFactory) bean;
            SessionFactoryImpl sessionFactoryImpl = (SessionFactoryImpl) hibernateEntityManagerFactory.getSessionFactory();
            EventListenerRegistry registry = sessionFactoryImpl.getServiceRegistry().getService(EventListenerRegistry.class);
            registry.appendListeners(EventType.PRE_LOAD, entityPreLoadEventLister);
            registry.appendListeners(EventType.PRE_INSERT, entityPreInsertEncryptionListener);
            registry.appendListeners(EventType.PRE_UPDATE, entityPreUpdateEventListener);
            log.info("### Encryption and Decryption settings has been successfully set up");
        }
        return bean;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }
}
