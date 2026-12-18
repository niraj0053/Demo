package com.integra.customermgmt.domain.model.KYC.BankDetails;

import java.util.Date;

import com.integra.common.domain.model.DomainEvent;
import com.integra.customermgmt.domain.model.KYC.Person.PersonID;

/**
 * BankDetailsChanged
 */
public class BankDetailsChanged implements DomainEvent {

  private int eventVersion;
  private Account account;
  private PersonID personID;
  private BankDetailsID bankDetailsID;
  private Date occurredOn;

  public BankDetailsChanged(Account anAccount, BankDetailsID aBankDetailsID, PersonID aPersonID) {
    super();

    this.eventVersion = 1;
    this.account = anAccount;
    this.personID = aPersonID;
    this.bankDetailsID = aBankDetailsID;
    this.occurredOn = new Date();
  }

  @Override
  public int eventVersion() {
    return this.eventVersion;
  }

  public Account account() {
    return this.account;
  }

  public BankDetailsID bankDetailsID() {
    return this.bankDetailsID;
  }

  public PersonID personID() {
    return this.personID;
  }

  @Override
  public Date occurredOn() {
    return this.occurredOn;
  }

}
