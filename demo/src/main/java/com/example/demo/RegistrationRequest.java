package com.example.demo;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class RegistrationRequest {
    private String name;
    private String regNo;
    private String email;
}