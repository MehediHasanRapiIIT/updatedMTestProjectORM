package com.leads.microcube.testproject.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDetailsCommand {

    @JsonProperty("fatherName")
    private String fatherName;

    @JsonProperty("motherName")
    private String motherName;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("dateOfBirth")
    @Past(message = "Date of birth must be in the past")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    private LocalDate dateOfBirth;

    @JsonProperty("maritalStatus")
    private String maritalStatus;

    @JsonProperty("spouseName")
    private String spouseName;

    @JsonProperty("nid")
    private String nid;
}
