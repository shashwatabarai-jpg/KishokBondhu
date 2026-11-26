package com.krishokbondhu.service;

import com.krishokbondhu.model.User;
import com.krishokbondhu.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** লগইনের সময় Spring Security এই ক্লাস দিয়ে মোবাইল নম্বর ধরে ব্যবহারকারী খোঁজে। */
@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String phone = FarmService.normalizePhone(username);
        if (phone == null) {
            throw new UsernameNotFoundException("invalid phone");
        }
        User user = userRepository.findByPhone(phone)
                .filter(u -> u.getPasswordHash() != null)
                .orElseThrow(() -> new UsernameNotFoundException("not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getPhone())
                .password(user.getPasswordHash())
                .roles(user.getRole().toUpperCase(Locale.ROOT))
                .build();
    }
}
