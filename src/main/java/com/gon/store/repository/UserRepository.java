package com.gon.store.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.gon.store.entity.Rol;
import com.gon.store.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{
    Optional<User> findByUsername(String username);

    Page<User> findByRolIn(Collection<Rol> roles, Pageable pageable);
}
