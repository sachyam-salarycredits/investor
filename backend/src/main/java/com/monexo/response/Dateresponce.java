package com.monexo.response;
//date
public class Dateresponce {
	private String date_first_collection;
	private String date_final_collection;
	public Dateresponce(String date_first_collection, String date_final_collection) {
		super();
		this.date_first_collection = date_first_collection;
		this.date_final_collection = date_final_collection;
	}
	
	public String getDate_first_collection() {
		
		return date_first_collection;
	}
	public void setDate_first_collection(String date_first_collection) {
		this.date_first_collection = date_first_collection;
	}
	public String getDate_final_collection() {
		return date_final_collection;
	}
	public void setDate_final_collection(String date_final_collection) {
		this.date_final_collection = date_final_collection;
	}
	

}
