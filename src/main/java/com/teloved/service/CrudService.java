package com.teloved.service;

import java.util.List;
import java.util.Optional;

/** Interface generik CRUD - implementasi Interface OOP */
public interface CrudService<T, ID> {
    T create(T entity);
    List<T> findAll();
    Optional<T> findById(ID id);
    T update(T entity);
    boolean delete(ID id);
}
