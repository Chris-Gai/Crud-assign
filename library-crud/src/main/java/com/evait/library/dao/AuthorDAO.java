package com.evait.library.dao;

import com.evait.library.model.Author;

import java.util.List;
import java.util.Optional;

/*
 * AuthorDAO — defines persistence operations for the Author entity.
 * Keeping this as an interface lets the Service layer depend on an
 * abstraction (not a concrete MySQL class), satisfying the D in SOLID.
 */
public interface AuthorDAO {
    void save(Author author);
    Optional<Author> findById(int id);
    List<Author> findAll();
    List<Author> search(String nameFragment);
    void update(Author author);
    void deleteById(int id);
}
