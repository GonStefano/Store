package com.gon.store.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.gon.store.dto.DeveloperRequestDTO;
import com.gon.store.dto.DeveloperResponseDTO;
import com.gon.store.service.DeveloperService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/developer")
public class DeveloperController {
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService){
        this.developerService = developerService;
    }

    @Operation(summary = "Create a new developer.", description = "Registers a new video game developer in the system.")
    @PostMapping
    public ResponseEntity<Void> createDeveloper(@Valid @RequestBody DeveloperRequestDTO developer, UriComponentsBuilder ucb) {
        DeveloperResponseDTO dev = developerService.createDeveloper(developer);
        URI locationOfNewDeveloper = ucb
            .path("/api/developer/{id}")
            .buildAndExpand(dev.id())
            .toUri();

        return ResponseEntity.created(locationOfNewDeveloper).build();
    }

    @Operation(summary = "Get developer by id.", description = "Retrieves developer details by their unique identifier.")
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.findById(id));
    }
    

    @Operation(summary = "Get all developers.", description = "Retrieves a list of all registered developers.")
    @GetMapping
    public ResponseEntity<Page<DeveloperResponseDTO>> findAll(@ParameterObject @PageableDefault(page = 0, size = 50, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(developerService.findAll(pageable));
    }
    
    @Operation(summary = "Update a developer by id.", description = "Updates an existing developer's information by their ID.")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDeveloper(@PathVariable Long id, @Valid  @RequestBody DeveloperRequestDTO developer) {
        developerService.updateDeveloper(id, developer);
        
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a developer by id.", description = "Delete an existing developer's information by their ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(@PathVariable Long id){
        developerService.deleteDeveloper(id);

        return ResponseEntity.noContent().build();
    }
}
