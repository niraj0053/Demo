package com.integra.common.infrastrure.exception;

public interface ApplicationExceptionRepository {

	public void save(ApplicationException exceptionResponse);

	public Boolean existsByDefinedErrorCode(String definedErrorCode);

	public ApplicationException findByDefinedErrorCode(String definedErrorCode);
}
