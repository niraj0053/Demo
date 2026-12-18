package com.integra.customermgmt.application.Customer.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * AddCustomerCommand
 */
@ToString
@NoArgsConstructor
public class AddCustomerCommand extends Command{

  private String customerId;
  private String programManagerId;
  private String customerType;

  public AddCustomerCommand(String aCustomerId, String aProgramManagerId,
      String customerType) {
    this.setCustomerId(aCustomerId);
    this.setProgramManagerId(aProgramManagerId);
    this.setCustomerType(customerType);
  }

  public String getCustomerId() {
    return customerId;
  }

  public void setCustomerId(String customerId) {
    this.customerId = customerId;
  }

  public String getProgramManagerId() {
    return programManagerId;
  }

  public void setProgramManagerId(String programManagerId) {
    this.programManagerId = programManagerId;
  }

  public String getCustomerType() {
    return customerType;
  }

  public void setCustomerType(String customerType) {
    this.customerType = customerType;
  }

}
