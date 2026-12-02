package com.gon.store.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gon.store.entity.Rol;
import com.gon.store.entity.User;
import com.gon.store.exception.EntityNotFoundException;
import com.gon.store.exception.RegisterUserException;
import com.gon.store.repository.UserRepository;

@Service 
public class UserService implements UserDetailsService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(String username, String rawPassword, Rol rol){
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RegisterUserException(username);
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);

        User newUser = new User(username, encodedPassword, rol);
        return userRepository.save(newUser);
    }

    public User registerUser (String username, String password){
        return registerUser(username, password, Rol.CUSTOMER);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Transactional 
    public void deleteUser(Long id,  User currentUser){
        User userToDelete = userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("User", id));

        if (currentUser != null && userToDelete.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("You cannot delete your own user account");
        }
        
        userRepository.delete(userToDelete);
    }

}
