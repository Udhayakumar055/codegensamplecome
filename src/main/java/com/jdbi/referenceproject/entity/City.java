package com.jdbi.referenceproject.entity;


import lombok.Data;
import java.sql.Timestamp;


public class City {
    private int cityId;
    private String city;
    private int countryId;
 
	public int getCityId() {
		return cityId;
	}
	public void setCityId(int cityId) {
		this.cityId = cityId;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public int getCountryId() {
		return countryId;
	}
	public void setCountryId(int countryId) {
		this.countryId = countryId;
	}

    
}
