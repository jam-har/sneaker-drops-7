package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.repository.SneakerRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SneakerService {
    private final SneakerRepository sneakerRepository;

    public SneakerService(SneakerRepository sneakerRepository) {
        this.sneakerRepository = sneakerRepository;
    }

    public List<Sneaker> getAll(){
        return sneakerRepository.findAll();
    }

    public Sneaker getById(int id){
        return sneakerRepository.findById(id).orElse(null);
    }

    public List<Sneaker> search(String brand, BigDecimal minPrice, BigDecimal maxPrice, Boolean limited){
        List<Sneaker> sneakers = sneakerRepository.findAll();
        if(brand !=null){
            sneakers = sneakerRepository.findByBrand(brand);
        }else{sneakers = sneakerRepository.findAll();}

        return sneakers.stream()
                .filter(sneaker -> brand == null || sneaker.getBrand().equalsIgnoreCase(brand))
                .filter(sneaker -> minPrice == null || sneaker.getPrice().compareTo(minPrice) >= 0)
                .filter(sneaker -> maxPrice == null || sneaker.getPrice().compareTo(maxPrice) <= 0)
                .filter(sneaker -> limited == null || sneaker.isLimitedEdition() == limited)
                .collect(Collectors.toList());

    }

    public Sneaker create(Sneaker sneaker) {
        sneaker.setSneakerId(0);
        if(sneakerRepository.existsByBrandAndModel(sneaker.getBrand(), sneaker.getModel())){
            return null;//no else make the if before setSneaker
        } else return sneakerRepository.save(sneaker);
    }

    public Sneaker update(int id, Sneaker sneaker) {
        Sneaker existing = sneakerRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setBrand(sneaker.getBrand());
        existing.setModel(sneaker.getModel());
        existing.setPrice(sneaker.getPrice());
        existing.setReleaseYear(sneaker.getReleaseYear());
        existing.setLimitedEdition(sneaker.isLimitedEdition());

        return sneakerRepository.save(existing);
    }

    public boolean delete(int id) {
        if (!sneakerRepository.existsById(id)) {
            return false;
        }

        sneakerRepository.deleteById(id);
        return true;
    }

}
