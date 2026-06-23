package com.monexo.request;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvBindByPosition;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class AppsFlyerCSVData {

	   @CsvBindByName(column = "Customer User ID")
	   private String customerId;

	   @CsvBindByName(column = "Media Source")
	   private String mediaSource;
	   
	   @CsvBindByName(column = "Campaign")
	   private String campaign;
	   
	   @CsvBindByName(column = "AppsFlyer ID")
	   private String appsflyerId;
	   
	   @CsvBindByName(column = "Advertising ID")
	   private String advId;
	 
}
