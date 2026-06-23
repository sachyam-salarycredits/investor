package com.monexo.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.google.gson.Gson;

@Entity
@Table(name = "aadhar_verification_details")
public class AadharVerificationDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column (name ="`id`")
	private Integer id;
	
	@Column(name = "customer_id",nullable = false,unique = true)
	private String customerId;

	@Column(name = "full_name")
	private String fullName;

	@Column(name = "date_of_birth")
	private String dateOfBirth;

	@Column(name = "gender")
	private String gender;

	@Column(name = "aadhar_card_number")
	private String aadharCardNumber;
	
	@Transient
	private String lat;
	
	@Transient
	private String lng;

	@Column(name = "address")
	private String address;

	@Column(name = "facematch")
	private boolean facematch;

	@Column(name = "facematch_scrore")
	private String facematchScore;

	private String profileImageUrl;
	private String livenessScore;
	private String aadharfrontImageUrl;
	private String aadharbackImageUrl;
	private String ip;
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getDateOfBirth() {
		return dateOfBirth;
	}
	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public String getAadharCardNumber() {
		return aadharCardNumber;
	}
	public void setAadharCardNumber(String aadharCardNumber) {
		this.aadharCardNumber = aadharCardNumber;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public boolean isFacematch() {
		return facematch;
	}
	public void setFacematch(boolean facematch) {
		this.facematch = facematch;
	}
	public String getFacematchScore() {
		return facematchScore;
	}
	public void setFacematchScore(String facematchScore) {
		this.facematchScore = facematchScore;
	}
	public String getProfileImageUrl() {
		return profileImageUrl;
	}
	public void setProfileImageUrl(String profileImageUrl) {
		this.profileImageUrl = profileImageUrl;
	}
	public String getAadharfrontImageUrl() {
		return aadharfrontImageUrl;
	}
	public void setAadharfrontImageUrl(String aadharfrontImageUrl) {
		this.aadharfrontImageUrl = aadharfrontImageUrl;
	}
	public String getAadharbackImageUrl() {
		return aadharbackImageUrl;
	}
	public void setAadharbackImageUrl(String aadharbackImageUrl) {
		this.aadharbackImageUrl = aadharbackImageUrl;
	}
	
	
	

	public String getLat() {
		return lat;
	}
	public void setLat(String lat) {
		this.lat = lat;
	}
	public String getLng() {
		return lng;
	}
	public void setLng(String lng) {
		this.lng = lng;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	
	
	public String getLivenessScore() {
		return livenessScore;
	}
	public void setLivenessScore(String livenessScore) {
		this.livenessScore = livenessScore;
	}
	
	
	@Override
	public String toString() {
		return "AadharVerificationDetails JSON : "+new Gson().toJson(this);
	}
	
	



}
