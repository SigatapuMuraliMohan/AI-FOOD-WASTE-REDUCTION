package com.foodwaste.dto;

public class AuthDTOs {

    // ── Register Request ──
    public static class RegisterRequest {
        private String fullName;
        private String email;
        private String password;
        private String restaurantName;
        private String restaurantAddress;
        private String phone;

        public String getFullName()          { return fullName; }
        public String getEmail()             { return email; }
        public String getPassword()          { return password; }
        public String getRestaurantName()    { return restaurantName; }
        public String getRestaurantAddress() { return restaurantAddress; }
        public String getPhone()             { return phone; }

        public void setFullName(String v)          { this.fullName = v; }
        public void setEmail(String v)             { this.email = v; }
        public void setPassword(String v)          { this.password = v; }
        public void setRestaurantName(String v)    { this.restaurantName = v; }
        public void setRestaurantAddress(String v) { this.restaurantAddress = v; }
        public void setPhone(String v)             { this.phone = v; }
    }

    // ── Login Request ──
    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail()    { return email; }
        public String getPassword() { return password; }
        public void setEmail(String v)    { this.email = v; }
        public void setPassword(String v) { this.password = v; }
    }

    // ── Auth Response ──
    public static class AuthResponse {
        private String token;
        private String email;
        private String fullName;
        private String restaurantName;
        private String role;

        public AuthResponse() {}

        public AuthResponse(String token, String email, String fullName,
                            String restaurantName, String role) {
            this.token          = token;
            this.email          = email;
            this.fullName       = fullName;
            this.restaurantName = restaurantName;
            this.role           = role;
        }

        public String getToken()          { return token; }
        public String getEmail()          { return email; }
        public String getFullName()       { return fullName; }
        public String getRestaurantName() { return restaurantName; }
        public String getRole()           { return role; }

        public void setToken(String v)          { this.token = v; }
        public void setEmail(String v)          { this.email = v; }
        public void setFullName(String v)       { this.fullName = v; }
        public void setRestaurantName(String v) { this.restaurantName = v; }
        public void setRole(String v)           { this.role = v; }
    }
}