package com.gon.store.service;

import java.util.Collections;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gon.store.dto.DeveloperRequestDTO;
import com.gon.store.dto.DeveloperResponseDTO;
import com.gon.store.entity.Developer;
import com.gon.store.entity.VideoGame;
import com.gon.store.exception.EntityNotFoundException;
import com.gon.store.repository.DeveloperRepository;

@Service 
public class DeveloperService {
    private final DeveloperRepository developerRepository;

    private DeveloperService(DeveloperRepository developerRepository){
        this.developerRepository = developerRepository;
    }

    public DeveloperResponseDTO createDeveloper(DeveloperRequestDTO developer){
        Developer dev = developerRepository.save(toEntity(developer));
        return toResponse(dev);
    }

    public DeveloperResponseDTO findById(Long id){
        Developer dev = developerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Developer", id));

        return toResponse(dev);
    }

    public Page<DeveloperResponseDTO> findAll(Pageable pageable){
        return developerRepository.findAll(pageable)
            .map(this::toResponse);
    }

    public void updateDeveloper(Long id, DeveloperRequestDTO developer){
        Developer dev = developerRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Developer",id));

        dev.setName(developer.name());
        dev.setCountry(developer.country());
        dev.setWebsite(developer.website());

        developerRepository.save(dev);
    }

    public void deleteDeveloper(Long id){
        if (!developerRepository.existsById(id)) {
            throw new EntityNotFoundException("Developer", id);
        }

        developerRepository.deleteById(id);
    }

    private Developer toEntity(DeveloperRequestDTO developer){
        return new Developer(
            null, 
            developer.name(), 
            developer.country(), 
            developer.website(), 
            null);
    }

    private DeveloperResponseDTO toResponse(Developer developer){
        List<String> gameTitles = developer.getGames() != null 
            ? developer.getGames().stream().map(VideoGame::getTitle).toList()
            : Collections.emptyList();
        
        return new DeveloperResponseDTO(
            developer.getId(),
            developer.getName(),
            developer.getCountry(),
            developer.getWebsite(),
            gameTitles
        );
    }
}
