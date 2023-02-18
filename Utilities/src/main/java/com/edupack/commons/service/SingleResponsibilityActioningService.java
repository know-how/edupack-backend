package com.edupack.commons.service;

@FunctionalInterface
public interface SingleResponsibilityActioningService<O, I> {

    O execute(I i);

}
