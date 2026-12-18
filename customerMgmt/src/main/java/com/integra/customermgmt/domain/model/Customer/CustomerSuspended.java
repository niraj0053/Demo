package com.integra.customermgmt.domain.model.Customer;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;

import lombok.ToString;

/**
 * CustomerSuspended
 */
@ToString
public class CustomerSuspended implements DomainEvent {

  private int eventVersion;
  private Date occurredOn;
  private Customer customer;

  public CustomerSuspended(Customer aCustomer) {
    super();

    this.eventVersion = 1;
    this.occurredOn = new Date();
    this.customer = aCustomer;
  }

  public Customer customer() {
    return this.customer;
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
