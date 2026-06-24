package com.example.cryptowatch;

public class userModel {
    private int id;
    private String username;
    private String password;
    private String forename;
    private String lastname;

    //constructors


    public userModel(int id, String username, String password, String forename, String lastname) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.forename = forename;
        this.lastname = lastname;
    }

    public userModel() {
    }


    //toString is for printing the contents of a class object


    @Override
    public String toString() {
        return "userModel{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }

    //getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getForename() { return forename; }

    public void setForename(String forename) { this.forename = forename; }

    public String getLastname() { return lastname; }

    public void setLastname(String lastname) { this.lastname = lastname; }
}