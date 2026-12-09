package com.kelompok4.finalproject.model;

public class User {
    private String idUser;
    private String username;
    private RoleUser roleUser;
    private String noHpUser;
    private String namaUser;
    private String passwordUser;
    private String emailUser;

    public User(String idUser, String username, RoleUser roleUser, String noHpUser,
                String namaUser, String passwordUser, String emailUser) {
        this.idUser = idUser;
        this.username = username;
        this.roleUser = roleUser;
        this.noHpUser = noHpUser;
        this.namaUser = namaUser;
        this.passwordUser = passwordUser;
        this.emailUser = emailUser;
    }

    public String getIdUser() { return idUser; }
    public void setIdUser(String idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public RoleUser getRoleUser() { return roleUser; }
    public void setRoleUser(RoleUser roleUser) { this.roleUser = roleUser; }

    public String getNoHpUser() { return noHpUser; }
    public void setNoHpUser(String noHpUser) { this.noHpUser = noHpUser; }

    public String getNamaUser() { return namaUser; }
    public void setNamaUser(String namaUser) { this.namaUser = namaUser; }

    public String getPasswordUser() { return passwordUser; }
    public void setPasswordUser(String passwordUser) { this.passwordUser = passwordUser; }

    public String getEmailUser() { return emailUser; }
    public void setEmailUser(String emailUser) { this.emailUser = emailUser; }

    public String getId() { return idUser; }
    public String getNama() { return namaUser; }
    public String getNoHp() { return noHpUser; }

    public String getEmail() { return emailUser; }
    public String getPassword() { return passwordUser; }

    public boolean cocok(String usernameIsian, String password) {
        return normalisasi(this.username).equalsIgnoreCase(normalisasi(usernameIsian))
            && this.passwordUser.equals(password);
    }

    public static String normalisasi(String username) {
        if (username == null) {
            return "";
        }
        String u = username.trim();
        return u.startsWith("@") ? u.substring(1) : u;
    }

    public String getPeran() {
        return roleUser == null ? "" : roleUser.getLabel();
    }

    @Override
    public String toString() {
        return getId() + " - " + getNama();
    }
}

