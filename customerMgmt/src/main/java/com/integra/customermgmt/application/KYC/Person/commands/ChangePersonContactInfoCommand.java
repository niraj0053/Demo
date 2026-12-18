package com.integra.customermgmt.application.KYC.Person.commands;


import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ChangePersonContactInfoCommand extends Command{

    
    @Schema(example  = "ibkart")
    public String programManagerId;

    
    @Schema(example = "1234567890")
    public  String personId;

    
    @Schema(example = "alluarjun3@integramicro.com")
    public String emailAddress;
  
    @Schema(example = "Bangalore")
    public String addressCity;

    @Schema(example = "560032", maxLength = 6, minLength = 6)
    public String addressPostalCode;




}
