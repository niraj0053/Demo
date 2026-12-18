package com.integra.customermgmt.application.KYC.Person.commands;

import java.util.Map;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ChangePersonCustomFieldsCommand  extends Command{

    @Schema(example = "1234567890")
    public  String personId;

     @Schema(example  = "ibkart")
    public String programManagerId;

     @Schema(example = "{ \"State\" : [\"KA\", \"MH\", \"HP\"] }")
    public  Map<String, Object> customFields;


}
