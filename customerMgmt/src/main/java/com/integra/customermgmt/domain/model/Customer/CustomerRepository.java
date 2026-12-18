package com.integra.customermgmt.domain.model.Customer;

/**
 * CustomerRepository
 */
public interface CustomerRepository {

  public Customer findCustomerByCifNumber(CIFNumber aCifNumber);

  public Customer findCustomerByCustomerId(CustomerId aCustomerId);

  public void save(Customer aCustomer);

  public Boolean existsByCustomerId(CustomerId aCustomerId);

  public Boolean existsByMobile(String aMobile);

  public Customer findCustomerByMobile(String aMobile);

}
