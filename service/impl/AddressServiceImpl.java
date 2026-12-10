package com.shopsphere.shopsphere.service.impl;

import com.shopsphere.shopsphere.address.Address;
import com.shopsphere.shopsphere.address.AddressRepository;
import com.shopsphere.shopsphere.address.AddressService;
import com.shopsphere.shopsphere.dto.AddressRequestDTO;
import com.shopsphere.shopsphere.dto.AddressResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;
@Service
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository, UserRepository userRepository){
        this.addressRepository=addressRepository;
        this.userRepository=userRepository;
    }
    @Override
    @Transactional
    public AddressResponseDTO addAddress(AddressRequestDTO addressRequestDTO, Integer userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not Found with this Id:"+userId));

        Address address=new Address();
        address.setFullName(addressRequestDTO.getFullName());
        address.setPhoneNo(addressRequestDTO.getPhoneNumber());
        address.setAddressLine(addressRequestDTO.getAddressLine());
        address.setCity(addressRequestDTO.getCity());
        address.setState(addressRequestDTO.getState());
        address.setPincode(addressRequestDTO.getPincode());
        address.setCountry(addressRequestDTO.getCountry());
        address.setCreatedAt(LocalDateTime.now());

        address.setUser(user);

        boolean makeDefault=Boolean.TRUE.equals(addressRequestDTO.getDefaultAddress());
        if(makeDefault || addressRepository.findUserById(userId).isEmpty()){
            clearDefaultAddress(userId);
            address.setDefaultAddress(true);
        }else{
            address.setDefaultAddress(false);
        }

        return mapToResponseDTO(addressRepository.save(address));

    }

    private AddressResponseDTO mapToResponseDTO(Address address){
        AddressResponseDTO responseDTO=new AddressResponseDTO();

        responseDTO.setId(address.getId());
        responseDTO.setFullName(address.getFullName());
        responseDTO.setPhoneNumber(address.getPhoneNo());
        responseDTO.setAddressLine(address.getAddressLine());
        responseDTO.setCity(address.getCity());
        responseDTO.setState(address.getState());
        responseDTO.setPincode(address.getPincode());
        responseDTO.setCountry(address.getCountry());
        responseDTO.setDefaultAddress(address.getDefaultAddress());
        responseDTO.setUserId(address.getUser().getId());

        return responseDTO;
    }

    @Override
    public List<AddressResponseDTO> getMyAddresses(Integer userId) {
        return addressRepository.findUserById(userId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    public AddressResponseDTO getAddressById(Integer addressId, Integer userId) {
      Address address= getOwnedAddress(addressId,userId);
      return mapToResponseDTO(address);
    }

    @Override
    public AddressResponseDTO updateAddress(Integer addressId, AddressRequestDTO addressRequestDTO, Integer userId) {
        Address address=getOwnedAddress(addressId,userId);
        address.setFullName(addressRequestDTO.getFullName());
        address.setPhoneNo(addressRequestDTO.getPhoneNumber());
        address.setAddressLine(addressRequestDTO.getAddressLine());
        address.setCity(addressRequestDTO.getCity());
        address.setState(addressRequestDTO.getState());
        address.setPincode(addressRequestDTO.getPincode());
        address.setCountry(addressRequestDTO.getCountry());

        if (Boolean.TRUE.equals(addressRequestDTO.getDefaultAddress())) {
            clearDefaultAddress(userId);
            address.setDefaultAddress(true);
        }

        return mapToResponseDTO(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(Integer addressId, Integer userId) {
        Address address=getOwnedAddress(addressId,userId);

        addressRepository.delete(address);

    }

    private Address getOwnedAddress(Integer addressId,Integer userId){
        return  addressRepository.findByIdAndUserId(addressId,userId).orElseThrow(()->
                new ResourceNotFoundException("Address Not Found"));
    }

    @Override
    public AddressResponseDTO setDefaultAddress(Integer addressId, Integer userId) {


        Address address=getOwnedAddress(addressId,userId);
        clearDefaultAddress(userId);
        address.setDefaultAddress(true);

        return mapToResponseDTO(addressRepository.save(address));

    }

    private void clearDefaultAddress(Integer userId) {
        List<Address> addresses=addressRepository.findUserById(userId);
        for(Address address:addresses){
            address.setDefaultAddress(false);
        }

        addressRepository.saveAll(addresses);
    }
}
