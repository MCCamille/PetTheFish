package com.basespringboot.service;

import com.basespringboot.dto.FishDTO;
import com.basespringboot.entity.Fish;
import com.basespringboot.repository.FishRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@SuppressWarnings("unused")
@Service
public class FishService {

    private final FishRepository fishRepository;

    public FishService(FishRepository fishRepository) {
        this.fishRepository = fishRepository;
    }

    public FishDTO createFish(FishDTO fishDTO) {

        Fish fish = new Fish();

        fish.setName(fishDTO.getName());

        Fish savedFish = fishRepository.save(fish);

        return convertToDTO(savedFish);
    }

    public FishDTO getFish(Long id) {

        Fish fish = fishRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fish not found"));

        return convertToDTO(fish);
    }

    public List<FishDTO> getAllFish() {

        return fishRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private FishDTO convertToDTO(Fish fish) {

        FishDTO dto = new FishDTO();

        dto.setId(fish.getId());
        dto.setName(fish.getName());
        dto.setHunger(fish.getHunger());
        dto.setThirst(fish.getThirst());
        dto.setSleep(fish.getSleep());
        dto.setMentalHealth(fish.getMentalHealth());
        dto.setMoney(fish.getMoney());
        dto.setCurrentDay(fish.getCurrentDay());
        dto.setAlive(fish.isAlive());
        dto.setDied(fish.isDied());

        return dto;
    }

    @Transactional
    public FishDTO nextDay(Long id) {

        Fish fish = fishRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fish not found"));

        if (!fish.isAlive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le poisson est mort");
        }

        fish.setCurrentDay(fish.getCurrentDay() + 1);
        fish.setHunger(Math.max(0, fish.getHunger() - 20));
        fish.setThirst(Math.max(0, fish.getThirst() - 25));
        fish.setSleep(Math.max(0, fish.getSleep() - 15));

        if (fish.getHunger() == 0 || fish.getThirst() == 0 || fish.getSleep() == 0) {
            fish.setAlive(false);
            fish.setDied(true);
        }

        return convertToDTO(fish);
    }
}
