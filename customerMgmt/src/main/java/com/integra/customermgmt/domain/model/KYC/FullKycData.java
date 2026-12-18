package com.integra.customermgmt.domain.model.KYC;

import com.integra.common.domain.model.ValueObject;

/**
 * FullKycData
 */
public class FullKycData extends ValueObject {

	private String data;

	public FullKycData(String data) {
		setData(data);
	}

	public String data() {
		return this.data;
	}

	private void setData(String data) {
		this.data = data;
	}

}
