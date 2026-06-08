package com.teloved.model;

public class Admin extends User {
    private static final long serialVersionUID = 1L;
    private String levelAdmin;
    public Admin(String id, String name, String email, String password) {
        super(id, name, email, password);
        this.levelAdmin = "MODERATOR";
    }
    @Override public String getRole() { return "ADMIN"; }
    public String getLevelAdmin()           { return levelAdmin; }
    public void setLevelAdmin(String v)     { this.levelAdmin = v; }
}
