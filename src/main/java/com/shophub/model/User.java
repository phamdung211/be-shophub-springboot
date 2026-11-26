package com.shophub.model;

/**
 * Thực thể Người dùng của ShopHub (ánh xạ từ user.model.ts và kế thừa BaseEntity).
 */
public class User extends BaseEntity {

    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String image;
    private String phone;
    private String gender;
    private Role role;

    public User() {
        super();
        this.role = Role.CUSTOMER;
    }

    public User(Long id, String firstName, String lastName, String email, String username, Role role) {
        this(id, firstName, lastName, email, username, "", "", "", role);
    }

    public User(Long id, String firstName, String lastName, String email, String username,
                String image, String phone, String gender, Role role) {
        super(id);
        this.firstName = firstName != null ? firstName.trim() : "";
        this.lastName = lastName != null ? lastName.trim() : "";
        setEmail(email);
        setUsername(username);
        this.image = image;
        this.phone = phone;
        this.gender = gender;
        setRole(role);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName != null ? firstName.trim() : "";
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName != null ? lastName.trim() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email không hợp lệ: " + email);
        }
        this.email = email.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username không được để trống.");
        }
        this.username = username.trim();
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role != null ? role : Role.CUSTOMER;
    }

    public String getFullName() {
        String full = (firstName + " " + lastName).trim();
        return full.isEmpty() ? username : full;
    }

    @Override
    public String getSummary() {
        return String.format("[User #%d] %s (@%s) | %s | Vai trò: %s",
                getId(), getFullName(), username, email, role.getDisplayName());
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", fullName='" + getFullName() + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }
}
