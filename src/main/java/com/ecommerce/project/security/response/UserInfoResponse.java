package com.ecommerce.project.security.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class UserInfoResponse {

    private Long id;
    private String username;
    private List<String> roles;
    private String jwtToken;


    public UserInfoResponse(Long id, String username, List<String> roles) {

        this.id = id;
        this.username = username;
        this.roles = roles;
    }
//    public UserInfoResponse(Long id, String username, List<String> roles,String jwtToken) {
//
//        this.id = id;
//        this.username = username;
//        this.roles = roles;
//        this.jwtToken = jwtToken;
//    }
}
