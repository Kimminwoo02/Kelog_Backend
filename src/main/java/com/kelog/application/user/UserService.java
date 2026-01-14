package com.kelog.application.user;

import com.kelog.application.user.dto.command.UpdateProfileCommand;
import com.kelog.application.user.dto.result.UserResult;
import com.kelog.application.user.mapper.UserMapper;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * 사용자 조회 (username)
     */
    @Transactional(readOnly = true)
    public UserResult getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        Long followerCount = userRepository.countFollowersByUserId(user.getId());
        Long followingCount = userRepository.countFollowingByUserId(user.getId());

        return userMapper.toResult(user, followerCount, followingCount);
    }

    /**
     * 사용자 조회 (ID)
     */
    @Transactional(readOnly = true)
    public UserResult getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        Long followerCount = userRepository.countFollowersByUserId(user.getId());
        Long followingCount = userRepository.countFollowingByUserId(user.getId());

        return userMapper.toResult(user, followerCount, followingCount);
    }

    /**
     * 내 프로필 조회
     */
    @Transactional(readOnly = true)
    public UserResult getMyProfile(Long userId) {
        return getUserById(userId);
    }

    /**
     * 프로필 수정
     */
    public UserResult updateProfile(Long userId, UpdateProfileCommand command) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        user.updateProfile(command.name(), command.bio(), command.avatar());
        user.updateSocialLinks(command.githubUrl(), command.twitterUrl(), command.websiteUrl());

        Long followerCount = userRepository.countFollowersByUserId(user.getId());
        Long followingCount = userRepository.countFollowingByUserId(user.getId());

        return userMapper.toResult(user, followerCount, followingCount);
    }
}
