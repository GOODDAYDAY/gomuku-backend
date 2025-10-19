package com.goody.nus.se.gomoku.user.controller;

import com.goody.nus.se.gomoku.user.api.request.UserInfoRequest;
import com.goody.nus.se.gomoku.user.model.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.goody.nus.se.gomoku.user.model.dao.UserTokenDynamicSqlSupport.userId;

@RestController
@RequestMapping("/user/info")
@RequiredArgsConstructor
public class UserInfoController {
    private final com.goody.nus.se.gomoku.user.service.interfaces.IUserInfoService userInfoService;

    @GetMapping("/{userId}")
    public UserDTO getUserInfoById(UserInfoRequest request) {
        return userInfoService.getUserInfoById(request.getUserId());
    }
}
