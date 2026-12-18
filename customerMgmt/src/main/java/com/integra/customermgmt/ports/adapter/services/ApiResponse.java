package com.integra.customermgmt.ports.adapter.services;

/**
 * ApiResponse
 */
public class ApiResponse {

  public static enum STATUS {
    OK, ERROR
  };

  private STATUS status;
  private Object data;
  private Error error;

  protected class Error {

    private String errorCode;
    private String errorDescription;

    public Error(String anErrorCode, String anErrorDescription) {
      this.errorCode = anErrorCode;
      this.errorDescription = anErrorDescription;
    }

    public String getErrorCode() {
      return errorCode;
    }

    public String getErrorDescription() {
      return errorDescription;
    }
  }

  private ApiResponse() {
    super();
  }

  public ApiResponse(STATUS aStatus, Object aData) {
    this();
    this.status = aStatus;
    this.data = aData;
    this.error = null;
  }

  public ApiResponse(STATUS aStatus, String anErrorCode, String anErrorDescription) {
    this();
    this.status = aStatus;
    this.error = new ApiResponse().new Error(anErrorCode, anErrorDescription);
  }

  public STATUS getStatus() {
    return status;
  }

  public Object getData() {
    return data;
  }

  public Error getError() {
    return error;
  }

}
