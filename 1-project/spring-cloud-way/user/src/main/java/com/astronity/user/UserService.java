package com.astronity.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User getOneById(Long id) {
        return userRepository.findById(id).orElseThrow(NotFoundException::new);
    }
}
