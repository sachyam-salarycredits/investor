package com.monexo.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class TartanResponse {
	private int code;
	private String pan;
	private String maskedAadhaar;
	private String lastFourDigit;
	private String typeOfHolder;
	private String name;
	private String firstName;
	private String middleName;
	private String lastName;
	private String gender;
	private String dob;
	private String address;
	private String city;
	private String state;
	private String country;
	private String pincode;
	private String mobile_no;
	private String email;
	private boolean isValid;
	private boolean aadhaarSeedingStatus;
}
