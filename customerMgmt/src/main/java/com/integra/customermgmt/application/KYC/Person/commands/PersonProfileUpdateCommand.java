package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
public class PersonProfileUpdateCommand extends Command {

    @Schema(example = "ibkart")
    String programManagerId;

    @Schema(example = "88655489")
    String personId;

    @Schema(example = "niraj@gmail.com")
    String emailAddress;

    @Schema(example = "Niraj street address")
    String addressStreetAddress;

    @Schema(example = "Siwan")
    String addressCity;

    @Schema(example = "Bihar")
    String addressStateProvince;

    @Schema(example = "841507", maxLength = 6, minLength = 6)
    String addressPostalCode;

    @Schema(example = "IN")
    String addressCountryCode;

    @Schema(example = "6280458043", minLength = 10, maxLength = 10)
    String mobileNumber;

    @Schema(example = "91", minLength = 2, maxLength = 2)
    String mobileCountryCode;

    @Schema(example = "Niraj")
    String firstName;

    @Schema(example = "Kumar")
    String lastName;

    @Schema(example = "967710110006162", minLength = 9, maxLength = 18)
    String settlementAccountNo;

    @Schema(example = "ICIC0002468", maxLength = 11, minLength = 11)
    String settlementAccountIfscCode;

}
