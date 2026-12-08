package com.shopsphere.shopsphere.user;

import com.shopsphere.shopsphere.dto.AuthResponseDTO;
import com.shopsphere.shopsphere.dto.LoginRequestDTO;

public interface UserService {

    String registerUser(RegisterRequestDTO registerRequestDTO);

    AuthResponseDTO loginUser(LoginRequestDTO requestDTO);
}
