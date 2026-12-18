package com.integra.customermgmt.domain.model.KYC;

public class NoKycData {
  private String data;

  public NoKycData(String data) {
    setData(data);
  }

  public String data() {
    return this.data;
  }

  private void setData(String data) {
    this.data = data;
  }
}
