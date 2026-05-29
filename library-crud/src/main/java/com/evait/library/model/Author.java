package com.evait.library.model;

/*
 * Author — master data entity.
 * An Author exists independently of any books in the catalog.
 * Pure POJO: no SQL, no business logic.
 */
public class Author {

    private int id;
    private String name;
    private String nationality;

    public Author() {}

    public Author(String name, String nationality) {
        this.name = name;
        this.nationality = nationality;
    }

    // Getters
    public int getId()            { return id; }
    public String getName()       { return name; }
    public String getNationality(){ return nationality; }

    // Setters
    public void setId(int id)                    { this.id = id; }
    public void setName(String name)             { this.name = name; }
    public void setNationality(String nationality){ this.nationality = nationality; }

    @Override
    public String toString() {
        return String.format("Author[id=%-3d  name=%-30s  nationality=%s]",
                id, name, nationality != null ? nationality : "N/A");
    }
}
