package com.app.playerservicejava.model;

public class PlayerAge {
    String id;
    int age;

    public PlayerAge( String id, int age ){
        this.id = id;
        this.age =age;
    }

    public String getId() {
        return id;
    }

    public int getAge() {
        return age;
    }
}
