package com.example.cryptowatch;

public class person {
    private String username;
    private String forename;
    private String surname;
    private String picture;
    private String relationship;

    public person(String username, String forename, String surname, String picture, String relationship) {
        this.username = username;
        this.forename = forename;
        this.surname = surname;
        this.picture = picture;
        this.relationship = relationship;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getForename() {
        return forename;
    }

    public void setForename(String forename) {
        this.forename = forename;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getRelationship() { return relationship; }

    public void setRelationship(String relationship) { this.relationship = relationship; }
}
