package com.monexo.marketplace.response;

public class AboutBorrower {

	public Object state;
	public Object role;
	public Object gender;
	public Object employementType;
	public String age;

	public Object getState() {
		return state;
	}

	public void setState(Object state) {
		this.state = state;
	}

	public Object getRole() {
		return role;
	}

	public void setRole(Object role) {
		this.role = role;
	}

	public Object getGender() {
		return gender;
	}

	public void setGender(Object gender) {
		this.gender = gender;
	}

	public Object getEmployementType() {
		return employementType;
	}

	public void setEmployementType(Object employementType) {
		this.employementType = employementType;
	}

	public String getAge() {
		return age;
	}

	public void setAge(String age) {
		this.age = age;
	}

	@Override
	public String toString() {
		return "AboutBorrower [state=" + state + ", role=" + role + ", gender=" + gender + ", employementType="
				+ employementType + ", age=" + age + "]";
	}
	

}
