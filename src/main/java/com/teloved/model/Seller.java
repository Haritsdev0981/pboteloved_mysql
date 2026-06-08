package com.teloved.model;

public class Seller extends User {
    private static final long serialVersionUID = 1L;
    private String namaToko;
    private String deskripsiToko;

    public Seller(String id, String name, String email, String password) {
        super(id, name, email, password);
        this.namaToko     = name + "'s Store";
        this.deskripsiToko = "";
    }
    @Override public String getRole() { return "SELLER"; }
    public String getNamaToko()               { return namaToko; }
    public String getDeskripsiToko()          { return deskripsiToko; }
    public void setNamaToko(String v)         { this.namaToko = v; }
    public void setDeskripsiToko(String v)    { this.deskripsiToko = v; }
}
