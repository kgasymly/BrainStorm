// dto/AddClientForm.java
package ru.itis.dto;

import lombok.Data;

@Data
public class AddClientForm {
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
}