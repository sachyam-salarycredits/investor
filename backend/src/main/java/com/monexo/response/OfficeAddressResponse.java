package com.monexo.response;

public class OfficeAddressResponse {

	private String city;
	private String department;
	private String designation;
	private String doorNo;
	private String flatNo;
	private String pincode;
	private String state;
	

	public OfficeAddressResponse() {
		super();
	}

	public OfficeAddressResponse(String city, String department, String designation, String doorNo, String flatNo,
			String pincode, String state) {
		super();
		this.city = city;
		this.department = department;
		this.designation = designation;
		this.doorNo = doorNo;
		this.flatNo = flatNo;
		this.pincode = pincode;
		this.state = state;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getDoorNo() {
		return doorNo;
	}

	public void setDoorNo(String doorNo) {
		this.doorNo = doorNo;
	}

	public String getFlatNo() {
		return flatNo;
	}

	public void setFlatNo(String flatNo) {
		this.flatNo = flatNo;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

}
