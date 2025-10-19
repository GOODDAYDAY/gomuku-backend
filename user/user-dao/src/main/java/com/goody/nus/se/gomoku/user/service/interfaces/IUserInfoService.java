package com.goody.nus.se.gomoku.user.service.interfaces;

import com.goody.nus.se.gomoku.user.model.dto.UserDTO;

public interface IUserInfoService {
    UserDTO getUserInfoById(Long userId);
}
