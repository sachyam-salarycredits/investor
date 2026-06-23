package com.monexo.marketplace.response;

import com.google.gson.Gson;

public class UpdateRedimpitionResponce {
	 public String statusCode;
	    public String message;
		public String getStatusCode() {
			return statusCode;
		}
		public void setStatusCode(String statusCode) {
			this.statusCode = statusCode;
		}
		public String getMessage() {
			return message;
		}
		public void setMessage(String message) {
			this.message = message;
		}
		@Override
		public String toString() {
			return "UpdateRedimpitionResponce JSON : "+new Gson().toJson(this);
		}
		

}
