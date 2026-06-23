package com.monexo.response;

public class ResidenceAddressResponse {

	private String flatNo;
	private String doorNo;
	private String city;
	private String pincode;
	private String state;

	public ResidenceAddressResponse(String flatNo, String doorNo, String city, String pincode, String state) {
		super();
		this.flatNo = flatNo;
		this.doorNo = doorNo;
		this.city = city;
		this.pincode = pincode;
		this.state = state;
	}

	public String getFlatNo() {
		return flatNo;
	}

	public void setFlatNo(String flatNo) {
		this.flatNo = flatNo;
	}

	public String getDoorNo() {
		return doorNo;
	}

	public void setDoorNo(String doorNo) {
		this.doorNo = doorNo;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

}
