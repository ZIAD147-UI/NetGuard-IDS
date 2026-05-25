/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.netguard.db;

import java.util.List;

/**
 * Generic CRUD interface — Generics requirement.
 */
public interface Repository<T> {
    void   insert(T entity);
    T      findById(int id);
    List<T> findAll();
    void   update(T entity);
    void   delete(int id);
}