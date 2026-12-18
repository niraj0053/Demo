package com.integra.customermgmt.application.Customer.commands;

import com.integra.common.domain.model.Command;

import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * ActivateCustomerCommand
 */
@ToString
@NoArgsConstructor
public class ActivateCustomerCommand extends Command {

	private String CustomerId;

	public ActivateCustomerCommand(String aCustomerId) {
		this.setCustomerId(aCustomerId);
	}

	public String getCustomerId() {
		return CustomerId;
	}

	public void setCustomerId(String customerId) {
		CustomerId = customerId;
	}

}
