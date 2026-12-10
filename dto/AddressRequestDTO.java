package com.shopsphere.shopsphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddressRequestDTO {

    @NotBlank
    @Size(max=150)
    private String fullName;

    @NotBlank
    @Pattern(regexp="^[0-9]{10,15}$",message="Phone no must contain 10 to 15 digits")
    private String phoneNumber;

    @NotBlank
    @Size(max=255)
    private String addressLine;

    @NotBlank
    @Size(max=100)
    private String city;

    @NotBlank
    @Size(max=100)
    private String state;

    @NotBlank
    @Pattern(regexp="^[0-9]{4,10}$",message="Invalid Pincode")
    private String pincode;

    @NotBlank
    @Size(max = 100)
    private String country;

    private Boolean defaultAddress = false;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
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

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Boolean getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(Boolean defaultAddress) {
        this.defaultAddress = defaultAddress;
    }
}
