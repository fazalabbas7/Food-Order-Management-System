package org.abbas.ordermgmt.security;

import org.abbas.ordermgmt.model.User;
import org.abbas.ordermgmt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException { // Changed parameter name to email
        User user = userRepository.findByEmail(email) // Changed from findByUsername to findByEmail
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email)); // Updated error message
        return new CustomUserDetails(user);
    }
}