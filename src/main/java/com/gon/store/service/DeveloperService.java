package com.gon.store.service;

import java.util.Collections;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gon.store.dto.DeveloperRequestDTO;
import com.gon.store.dto.DeveloperResponseDTO;
import com.gon.store.entity.Developer;
import com.gon.store.entity.VideoGame;
import com.gon.store.exception.EntityNotFoundException;
import com.gon.store.repository.DeveloperRepository;

@Service 
public class DeveloperService {
    private final DeveloperRepository developerRepository;

    public DeveloperService(DeveloperRepository developerRepository){
        this.developerRepository = developerRepository;
    }

    @Transactional
    public DeveloperResponseDTO createDeveloper(DeveloperRequestDTO developer){
        Developer dev = developerRepository.save(toEntity(developer));
        return toResponse(dev);
    }

    @Transactional(readOnly = true)
    public DeveloperResponseDTO findById(Long id){
        Developer dev = developerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Developer", id));

        return toResponse(dev);
    }

    @Transactional(readOnly = true)
    public Page<DeveloperResponseDTO> findAll(Pageable pageable){
        return developerRepository.findAll(pageable)
            .map(this::toResponse);
    }

    @Transactional
    public void updateDeveloper(Long id, DeveloperRequestDTO developer){
        Developer dev = developerRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Developer",id));

        dev.setName(developer.name());
        dev.setCountry(developer.country());
        dev.setWebsite(developer.website());

        developerRepository.save(dev);
    }

    @Transactional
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
