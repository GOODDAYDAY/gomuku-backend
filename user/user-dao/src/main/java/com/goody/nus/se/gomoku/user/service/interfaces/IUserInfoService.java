package com.goody.nus.se.gomoku.user.service.interfaces;

import com.goody.nus.se.gomoku.user.api.response.UserInfoResponse;

public interface IUserInfoService {
    UserInfoResponse getUserInfoById(Long userId);
}
