package model;

public class userData {
    private String email;
    private String password;

    public userData() {
        this.email = "";
        this.password = "";
    }

    public userData(String email, String password) {
        setEmail(email);
        setPassword(password);
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.trim();
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public boolean isValid() {
        return email != null && !email.trim().isEmpty() && email.contains("@") &&
               password != null && !password.trim().isEmpty() && password.length() >= 8;
    }
}
