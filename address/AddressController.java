
package com.shopsphere.shopsphere.address;

import com.shopsphere.shopsphere.dto.AddressRequestDTO;
import com.shopsphere.shopsphere.dto.AddressResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserRepository userRepository;

    public AddressController(
            AddressService addressService,
            UserRepository userRepository) {
        this.addressService = addressService;
        this.userRepository = userRepository;
    }

    private Integer getLoggedInUserId(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return user.getId();
    }

    @PostMapping
    public ResponseEntity<AddressResponseDTO> addAddress(
            @Valid @RequestBody AddressRequestDTO requestDTO,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(addressService.addAddress(requestDTO, userId));
    }

    @GetMapping
    public ResponseEntity<List<AddressResponseDTO>> getMyAddresses(
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                addressService.getMyAddresses(userId));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponseDTO> getAddressById(
            @PathVariable Integer addressId,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                addressService.getAddressById(addressId, userId));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponseDTO> updateAddress(
            @PathVariable Integer addressId,
            @Valid @RequestBody AddressRequestDTO requestDTO,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                addressService.updateAddress(addressId, requestDTO, userId));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Integer addressId,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        addressService.deleteAddress(addressId, userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponseDTO> setDefaultAddress(
            @PathVariable Integer addressId,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                addressService.setDefaultAddress(addressId, userId));
    }
}
