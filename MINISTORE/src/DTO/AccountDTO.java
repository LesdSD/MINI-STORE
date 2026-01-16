/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

import java.util.Objects;

/**
 *
 * @author tranl
 */
public class AccountDTO {
    // Attributes
    private String fullName, userName, passWord, role, email;
    private int status;
    public AccountDTO() {
        super();
        }
    
    // Constructors
    public AccountDTO(String fullName, String userName, String passWord, String role, int status, String email) {
        super();
        this.fullName = fullName;
        this.userName = userName;
        this.passWord = passWord;
        this.role = role;
        this.status = status;
        this.email = email;
    }
    // Getters, setters
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassWord() {
        return passWord;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    // Method
    @Override
    public int hashCode() {
        return Objects.hash(fullName, userName, passWord, role, status, email);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        AccountDTO other = (AccountDTO) obj;
        return status == other.status &&
                Objects.equals(fullName, other.fullName) &&
                Objects.equals(userName, other.userName) &&
                Objects.equals(passWord, other.passWord) &&
                Objects.equals(role, other.role) &&
                Objects.equals(email, other.email);
    }
    @Override
    public String toString() {
        return "AccountDTO{" + "fullName=" + fullName + ", userName=" + userName + ", passWord=" + passWord + ", role=" + role + ", status=" + status + ", email=" + email + '}';
    }

}

