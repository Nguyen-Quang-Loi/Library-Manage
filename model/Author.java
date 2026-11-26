package model;

public class Author extends Users {
    private String biography; // tiểu sử

    public Author() {
    }

    public Author(String authorId, String name, String biography) {
        setUserId(authorId);
        setFullName(name);
        setActive(true);
        this.biography = biography;
    }

    public String getAuthorId() {
        return getUserId();
    }

    public void setAuthorId(String authorId) {
        setUserId(authorId);
    }

    public String getName() {
        return getFullName();
    }

    public void setName(String name) {
        setFullName(name);
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }
}
