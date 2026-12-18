package com.example.studybudy.util;

/**
 * Immutable representation of the signed-in student's profile details.
 */
public class UserProfile {
    private final String name;
    private final String email;
    private final String phone;

    public UserProfile(String name, String email, String phone) {
        this.name = name != null ? name : "";
        this.email = email != null ? email : "";
        this.phone = phone != null ? phone : "";
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getFirstName() {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return name;
        }
        String[] parts = trimmed.split("\\s+");
        return parts.length > 0 && !parts[0].isEmpty() ? parts[0] : name;
    }

    public String getInitials() {
        return computeInitials(name);
    }

    public static String computeInitials(String name) {
        if (name == null) {
            return "?";
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        String[] parts = trimmed.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)));
                if (sb.length() == 2) {
                    break;
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "?";
    }
}
