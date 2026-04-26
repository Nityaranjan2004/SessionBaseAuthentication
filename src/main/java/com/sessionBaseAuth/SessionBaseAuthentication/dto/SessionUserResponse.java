package com.sessionBaseAuth.SessionBaseAuthentication.dto;

import com.sessionBaseAuth.SessionBaseAuthentication.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SessionUserResponse {

    private String username;
    private Role role;
    private String sessionId;


}
