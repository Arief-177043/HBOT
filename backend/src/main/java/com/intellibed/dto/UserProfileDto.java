package com.intellibed.dto;

import com.intellibed.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private UUID id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private String phone;
    private String department;
    private String specialty;
}
