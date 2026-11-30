package hei.school.ticketsmanageapi.model;

import com.fasterxml.jackson.annotation.JsonAlias;

public class LoginRequest {
    /** Accepte aussi "username" : c'est le nom de champ envoyé par React Admin. */
    @JsonAlias("username")
    private String email;
    private String password;

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
