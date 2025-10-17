package com.example.bankcards.service.impl;

import com.example.bankcards.constants.ApplicationConstants;
import com.example.bankcards.dto.request.CreateUserRequest;
import com.example.bankcards.dto.response.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    
    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public UserResponse createUser(CreateUserRequest request) {
        validateUserRequest(request);
        
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new BusinessException(ApplicationConstants.ERROR_USERNAME_EXISTS);
        }
        
        User user = userMapper.toEntity(request);
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }
    
    @Override
    public User save(User user) {
        return userRepository.save(user);
    }
    
    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    
    @Override
    public void initializeDefaultUsers() {
        createDefaultUserIfNotExists(ApplicationConstants.ADMIN_USERNAME, 
                                   ApplicationConstants.DEFAULT_ADMIN_PASSWORD, 
                                   UserRole.ADMIN);
        createDefaultUserIfNotExists("user", 
                                   ApplicationConstants.DEFAULT_USER_PASSWORD, 
                                   UserRole.USER);
    }
    
    private void createDefaultUserIfNotExists(String username, String password, UserRole role) {
        if (!userRepository.findByUsername(username).isPresent()) {
            CreateUserRequest request = new CreateUserRequest(username, password, password);
            User user = userMapper.toEntity(request);
            user.setRole(role);
            userRepository.save(user);
            System.out.println("✅ " + role + " user created: " + username + " / " + password);
        }
    }
    
    private void validateUserRequest(CreateUserRequest request) {
        if (!request.isPasswordConfirmed()) {
            throw new BusinessException(ApplicationConstants.ERROR_PASSWORDS_DONT_MATCH);
        }
    }
}
