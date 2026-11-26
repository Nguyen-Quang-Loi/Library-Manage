package model;

import java.time.LocalDate;

public class Readers extends Users {
    private LocalDate date;
    private String citizenId;

    public Readers() {
    }

    public Readers(String user_id, int role_id, String username, LocalDate date, String email, String passwords) {
        super(user_id, username, passwords, null, email, null,
                new Role(String.valueOf(role_id), null, null), true, null);
        this.date = date;
    }

    public String getUser_id() {
        return getUserId();
    }

    public void setUser_id(String user_id) {
        setUserId(user_id);
    }

    public int getRole_id() {
        return getRole() == null ? 0 : Integer.parseInt(getRole().getRoleId());
    }

    public void setRole_id(int role_id) {
        setRole(new Role(String.valueOf(role_id), null, null));
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(String citizenId) {
        this.citizenId = citizenId;
    }

    public String getPasswords() {
        return getPasswordHash();
    }

    public void setPasswords(String passwords) {
        setPasswordHash(passwords);
    }

}