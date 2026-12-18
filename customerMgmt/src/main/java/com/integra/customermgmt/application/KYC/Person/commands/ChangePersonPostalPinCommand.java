package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ChangePersonPostalPinCommand extends Command {

     @Schema(example = "919824561458")
    public String personId;

    @Schema(example = "ibkart")
    public String programManagerId;

    @Schema(example = "560032", maxLength = 6, minLength = 6)
    public String addressPostalCode;


}
