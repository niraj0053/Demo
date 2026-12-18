package com.integra.customermgmt.application.Customer.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * SuspendCustomerCommand
 */
@ToString
@NoArgsConstructor
public class SuspendCustomerCommand extends Command{

  private String CustomerId;

  public SuspendCustomerCommand(String aCustomerId) {
    this.setCustomerId(aCustomerId);
  }

  public String getCustomerId() {
    return CustomerId;
  }

  public void setCustomerId(String customerId) {
    CustomerId = customerId;
  }

}
