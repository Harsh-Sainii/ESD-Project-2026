package com.iiitb.erp.security;

/** The two roles required by the project. Spring authorities are "ROLE_ADMIN" / "ROLE_USER". */
public enum AppRole {
    ADMIN,  // employee of the Admin department
    USER;   // normal user = a student

    public String authority() {
        return "ROLE_" + name();
    }
}
