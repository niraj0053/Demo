package com.integra.programMngrMgmt.domain.model;

public interface WalletComplianceService {

	public Boolean regulatoryAuthorityFullKycExists();

	public Boolean issuerFullKycExists();

	public Boolean regulatoryAuthorityMinimalKycExists();

	public Boolean issuerMinimalKycExists();

	public Boolean regulatoryAuthorityNoKycExists();

	public Boolean issuerNoKycExists();

	public Boolean regulatoryAuthorityFullKycWalletVelocityExists();

	public Boolean regulatoryAuthorityMinimalKycWalletVelocityExists();

	public Boolean regulatoryAuthorityNoKycWalletVelocityExists();

	public Boolean issuerFullKycWalletVelocityExists();

	public Boolean issuerMinimalKycWalletVelocityExists();

	public Boolean issuerNoKycWalletVelocityExists();
}
