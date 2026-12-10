package com.shopsphere.shopsphere.address;

import com.shopsphere.shopsphere.dto.AddressRequestDTO;
import com.shopsphere.shopsphere.dto.AddressResponseDTO;

import java.util.List;

public interface AddressService {

    AddressResponseDTO addAddress(
            AddressRequestDTO addressRequestDTO,Integer userId
    );

    List<AddressResponseDTO> getMyAddresses(Integer userId);

    AddressResponseDTO getAddressById(Integer addressId,Integer userId);

    AddressResponseDTO updateAddress(Integer AddressId,AddressRequestDTO addressRequestDTO,Integer userId);

    void deleteAddress(Integer addressId,Integer userId);

    AddressResponseDTO setDefaultAddress(Integer addressId,Integer userId);
}
