package com.evait.library.service;

import com.evait.library.dao.AuthorDAO;
import com.evait.library.exception.ValidationException;
import com.evait.library.model.Author;

import java.util.List;

/*
 * AuthorService — business logic layer for authors.
 * The DAO is injected via constructor (Dependency Injection).
 * The UI never talks to the DAO directly; it calls this service.
 * This class contains zero SQL and zero Scanner code.
 */
public class AuthorService {

    private final AuthorDAO authorDAO;

    public AuthorService(AuthorDAO authorDAO) {
        this.authorDAO = authorDAO;
    }

    public Author add(Author author) {
        validate(author);
        authorDAO.save(author);
        return author;
    }

    public List<Author> listAll() {
        return authorDAO.findAll();
    }

    public Author getById(int id) {
        return authorDAO.findById(id)
            .orElseThrow(() -> new ValidationException("No author found with id " + id));
    }

    public List<Author> search(String nameFragment) {
        if (nameFragment == null || nameFragment.isBlank())
            throw new ValidationException("Search term cannot be empty");
        return authorDAO.search(nameFragment.trim());
    }

    public Author update(int id, String name, String nationality) {
        Author existing = getById(id);
        existing.setName(name.trim());
        existing.setNationality(nationality.isBlank() ? null : nationality.trim());
        validate(existing);
        authorDAO.update(existing);
        return existing;
    }

    public void delete(int id) {
        getById(id); // validates existence before delete
        authorDAO.deleteById(id);
    }

    // ── PRIVATE VALIDATION ────────────────────────────────────────────────────

    private void validate(Author author) {
        if (author.getName() == null || author.getName().isBlank())
            throw new ValidationException("Author name is required");
        if (author.getName().length() > 100)
            throw new ValidationException("Author name must be 100 characters or fewer");
    }
}
