package com.gon.store.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gon.store.dto.AdminUserCreateRequestDTO;
import com.gon.store.dto.UserResponseDTO;
import com.gon.store.entity.User;
import com.gon.store.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }
    
    @Operation (summary = "Create user with assigned role (Admin only).", description = "Allows administrators to create users specifying their authority role.")
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody AdminUserCreateRequestDTO request) {
        User newUser = userService.registerUser(request.username(), request.password(), request.rol());
        
        return ResponseEntity.ok(new UserResponseDTO(newUser.getId(), newUser.getUsername(), newUser.getRol()));
    }

    @Operation(summary = "Get store staff (Admin only).", description = "Retrieves a paginated list of ADMIN and EMPLOYEE users.")
    @GetMapping("/users")
    public ResponseEntity<Page<UserResponseDTO>> getStaff(@ParameterObject @PageableDefault(page = 0, size = 12, sort = "username", direction = Sort.Direction.ASC) Pageable pageable){
        return ResponseEntity.ok(userService.getStaffUsers(pageable));
    }

    @Operation(summary = "Delete user by id (Admin only).", description = "Deletes a user account by its ID, preventing an administrator from deleting their own account.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User currentUser){
        userService.deleteUser(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
