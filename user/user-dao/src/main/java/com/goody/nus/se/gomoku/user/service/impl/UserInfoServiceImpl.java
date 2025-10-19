package com.goody.nus.se.gomoku.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.user.model.dao.User;
import com.goody.nus.se.gomoku.user.model.dto.UserDTO;
import com.goody.nus.se.gomoku.user.service.interfaces.IUserInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.USER_USER_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class UserInfoServiceImpl implements IUserInfoService {
    private final com.goody.nus.se.gomoku.user.model.dao.UserInfoMapper userInfoMapper;

    @Override
    public UserDTO getUserInfoById(Long userId) {
        // use lambda query wrapper to build query
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();
        query.eq(User::getId, userId);

        // use stream to map entity to dto
        return Optional.ofNullable(userInfoMapper.selectOne(query))
                .map(user -> UserDTO.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .nickname(user.getNickname())
                        .avatarUrl(user.getAvatarUrl())
                        .country(user.getCountry())
                        .gender(user.getGender())
                        .status(user.getStatus())
                        .createdAt(user.getCreatedAt())
                        .updatedAt(user.getUpdatedAt())
                        .build())
                .orElseThrow(() -> new BizException(USER_USER_NOT_FOUND, "User not found with id: " + userId));
    }
}
