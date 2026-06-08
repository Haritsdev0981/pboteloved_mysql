package com.teloved.model;

import java.io.Serializable;

/** Abstract superclass - Encapsulation + Inheritance */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String name;
    private String email;
    private String password;
    private String noTelp;
    private String alamat;
    private String statusAkun; // ACTIVE, SUSPENDED, DELETED

    public User(String userId, String name, String email, String password) {
        this.userId     = userId;
        this.name       = name;
        this.email      = email;
        this.password   = password;
        this.statusAkun = "ACTIVE";
        this.noTelp     = "";
        this.alamat     = "";
    }

    public abstract String getRole(); // Polymorphism

    public String getUserId()    { return userId; }
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getPassword()  { return password; }
    public String getNoTelp()    { return noTelp != null ? noTelp : ""; }
    public String getAlamat()    { return alamat != null ? alamat : ""; }
    public String getStatusAkun(){ return statusAkun; }

    public void setName(String v)      { this.name = v; }
    public void setEmail(String v)     { this.email = v; }
    public void setPassword(String v)  { this.password = v; }
    public void setNoTelp(String v)    { this.noTelp = v; }
    public void setAlamat(String v)    { this.alamat = v; }
    public void setStatusAkun(String v){ this.statusAkun = v; }

    @Override public String toString() {
        return "[" + getRole() + "] " + name + " (" + email + ")";
    }
}
