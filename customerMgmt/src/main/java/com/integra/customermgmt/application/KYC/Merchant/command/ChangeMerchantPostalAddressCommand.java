package com.integra.customermgmt.application.KYC.Merchant.command;

import com.integra.common.domain.model.Command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.ToString;

/**
 * ChangePostalAddressCommand
 */
@ToString
public class ChangeMerchantPostalAddressCommand extends Command{

  @Schema(example = "919824561777")
  private String merchantId;

  @Schema(example = "new street address")
  private String addressStreetAddress;

  @Schema(example = "Mumbai")
  private String addressCity;

  @Schema(example = "Maharashtra")
  private String addressStateProvince;

  @Schema(example = "560672", maxLength = 6, minLength = 6)
  private String addressPostalCode;

  @Schema(example = "IN")
  private String addressCountryCode;

  public ChangeMerchantPostalAddressCommand(String tenantId, String username, String addressStreetAddress,
      String addressCity, String addressStateProvince,
      String addressPostalCode, String addressCountryCode,
      String merchantId) {

    super();

    this.setAddressStreetAddress(addressStreetAddress);
    this.setAddressCity(addressCity);
    this.setAddressStateProvince(addressStateProvince);
    this.setAddressPostalCode(addressPostalCode);
    this.setAddressCountryCode(addressCountryCode);
    this.setMerchantId(merchantId);
  }

  public ChangeMerchantPostalAddressCommand() {
    super();
  }

  public String getAddressStreetAddress() {
    return this.addressStreetAddress;
  }

  public void setAddressStreetAddress(String addressStreetAddress) {
    this.addressStreetAddress = addressStreetAddress;
  }

  public String getAddressCity() {
    return this.addressCity;
  }

  public void setAddressCity(String addressCity) {
    this.addressCity = addressCity;
  }

  public String getAddressStateProvince() {
    return this.addressStateProvince;
  }

  public void setAddressStateProvince(String addressStateProvince) {
    this.addressStateProvince = addressStateProvince;
  }

  public String getAddressPostalCode() {
    return this.addressPostalCode;
  }

  public void setAddressPostalCode(String addressPostalCode) {
    this.addressPostalCode = addressPostalCode;
  }

  public String getAddressCountryCode() {
    return this.addressCountryCode;
  }

  public void setAddressCountryCode(String addressCountryCode) {
    this.addressCountryCode = addressCountryCode;
  }

  public String getMerchantId() {
    return merchantId;
  }

  public void setMerchantId(String merchantId) {
    this.merchantId = merchantId;
  }

}
