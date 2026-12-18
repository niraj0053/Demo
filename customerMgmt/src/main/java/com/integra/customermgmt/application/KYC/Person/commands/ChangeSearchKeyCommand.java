package com.integra.customermgmt.application.KYC.Person.commands;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeSearchKeyCommand extends Command {

    @Schema(example = "ibkart")
    String programManagerId;

    @Schema(example = "1234567890")
    String personId;

    @Schema(example = "upi")
    String customFieldId;

    @Schema(example = "ibkart@upi")
    String updatedValue;

    

}
