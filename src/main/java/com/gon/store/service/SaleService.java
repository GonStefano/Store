package com.gon.store.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gon.store.dto.SaleItemRequestDTO;
import com.gon.store.dto.SaleItemResponseDTO;
import com.gon.store.dto.SaleRequestDTO;
import com.gon.store.dto.SaleResponseDTO;
import com.gon.store.entity.Customer;
import com.gon.store.entity.Sale;
import com.gon.store.entity.SaleItem;
import com.gon.store.entity.VideoGame;
import com.gon.store.exception.EntityNotFoundException;
import com.gon.store.repository.SaleRepository;
import com.gon.store.repository.VideoGameRepository;

@Service 
public class SaleService {
    private final SaleRepository saleRepository;
    private final VideoGameRepository videoGameRepository;
    private final CustomerService customerService;

    public SaleService(SaleRepository saleRepository, VideoGameRepository videoGameRepository, CustomerService customerService){
        this.saleRepository = saleRepository;
        this.videoGameRepository = videoGameRepository;
        this.customerService = customerService;
    }

    @Transactional(readOnly = true)
    public SaleResponseDTO findById(Long id){
        Sale sale = saleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Sale",id));

        return toResponse(sale);
    }

    @Transactional 
    public SaleResponseDTO createSale(SaleRequestDTO saleRequestDTO){
        Customer customer = customerService.findEntityById(saleRequestDTO.idCustomer());

        Map<Long,Integer> quantitiesByGameId = new TreeMap<>();
        for (SaleItemRequestDTO item : saleRequestDTO.items()){
            quantitiesByGameId.merge(item.videogameId(), item.quantity(), Integer::sum);
        }

        Map<Long, VideoGame> gamesById = videoGameRepository.findAllById(quantitiesByGameId.keySet())
            .stream()
            .collect(Collectors.toMap(VideoGame::getId, Function.identity()));

        Sale sale = new Sale();
        sale.setCustomer(customer);
        
        for(Map.Entry<Long,Integer> entry : quantitiesByGameId.entrySet()) {
            Long gameId =entry.getKey();
            int quantity = entry.getValue();

            VideoGame game = gamesById.get(gameId);
            if (game == null) {
                throw new EntityNotFoundException("Videogame", gameId);
            }
            
            int updatedRows = videoGameRepository.decrementStock(gameId, quantity);
            if (updatedRows == 0) {
                throw new IllegalArgumentException("There is not enough stock for video game with ID "+gameId);
            }

            sale.addItem(game, quantity);
        }
        
        Sale savedSale = saleRepository.save(sale);

        return toResponse(savedSale);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponseDTO> findAll(Pageable pageable){
        return saleRepository.findAll(pageable).map(this::toResponse);
    }
    
    private SaleResponseDTO toResponse(Sale sale){
        return new SaleResponseDTO(
            sale.getId(),
            sale.getSaleDate(),
            sale.getCustomer().getName(),
            sale.getItems().stream().map(this::toItemResponse).toList(),
            sale.getTotal()
        );
    }

    private SaleItemResponseDTO toItemResponse(SaleItem item){
        BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new SaleItemResponseDTO(
            item.getVideogame().getId(), 
            item.getVideogame().getTitle(), 
            item.getQuantity(), 
            item.getUnitPrice(),
            subtotal
        );
    }
}
