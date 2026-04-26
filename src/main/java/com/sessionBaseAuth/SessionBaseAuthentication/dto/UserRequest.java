package com.sessionBaseAuth.SessionBaseAuthentication.dto;

import com.sessionBaseAuth.SessionBaseAuthentication.entity.Role;
import lombok.Data;

@Data
public class UserRequest {

    private String username;
    private String password;
    private Role role;


}
