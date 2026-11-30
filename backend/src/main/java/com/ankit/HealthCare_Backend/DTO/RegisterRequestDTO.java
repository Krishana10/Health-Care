package com.ankit.HealthCare_Backend.DTO;

import lombok.Data;

import java.time.LocalDate;

//this is the Type of Input we will take from the user Like Empty Object Type of this
@Data
public class RegisterRequestDTO {
    
    private String email;
    private String password;
    // Preferred for new clients. Database IDs are not stable between installs.
    private String roleName;
    // Kept temporarily so existing clients that send roleId continue to work.
    private Long roleId;
    // New fields for Doctor/Patient profiles
    private String firstName;
    private String lastName;
    private String specialty;
    private Long contactNumber;
    private LocalDate dob;
    private int experience; // in years
}
