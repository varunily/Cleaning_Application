package com.cleaning.app;

public class Housemate {
    private final long id;
    private String name;
    private String phone;
    private final String avatarColor;

    public Housemate(long id, String name, String phone, String avatarColor) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.avatarColor = avatarColor;
    }

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String phone() {
        return phone;
    }

    public String avatarColor() {
        return avatarColor;
    }

    public void update(String name, String phone) {
        this.name = name.trim();
        this.phone = phone.trim();
    }
}
