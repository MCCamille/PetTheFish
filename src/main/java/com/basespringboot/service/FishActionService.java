package com.basespringboot.service;

import com.basespringboot.dto.ActionTypeDTO;
import com.basespringboot.dto.FishActionsDTO;
import com.basespringboot.entity.ActionType;
import com.basespringboot.entity.Fish;
import com.basespringboot.entity.FishActions;
import com.basespringboot.repository.ActionTypeRepository;
import com.basespringboot.repository.FishActionsRepository;
import com.basespringboot.repository.FishRepository;

import org.springframework.stereotype.Service;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Transactional
@Service
public class FishActionService {

    private final FishActionsRepository fishActionRepository;
    private final FishRepository fishRepository;
    private final ActionTypeRepository actionTypeRepository;

    public FishActionService(FishActionsRepository fishActionRepository,
                             FishRepository fishRepository,
                             ActionTypeRepository actionTypeRepository) {
        this.fishActionRepository = fishActionRepository;
        this.fishRepository = fishRepository;
        this.actionTypeRepository = actionTypeRepository;
    }

    public FishActionsDTO createFishAction(FishActionsDTO dto) {

        Fish fish = fishRepository.findByIdAndDeletedFalse(dto.getFishId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fish not found"));

        if (dto.getActionType() == null || dto.getActionType().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "actionType.id obligatoire");
        }

        ActionType type = actionTypeRepository.findById(dto.getActionType().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ActionType not found"));

        if (!fish.isAlive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le poisson est mort");
        }

        if (type.getMoneyDelta() < 0 && fish.getMoney() + type.getMoneyDelta() < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pas assez d'argent");
        }

        if (type.getLongAction() && fishActionRepository
                .countByFishIdAndDayNumberAndActionType_LongActionTrue(fish.getId(), fish.getCurrentDay()) >= 2) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Deja 2 actions longues aujourd'hui");
        }

        fish.setHunger(limit(fish.getHunger() + type.getHungerDelta()));
        fish.setThirst(limit(fish.getThirst() + type.getThirstDelta()));
        fish.setSleep(limit(fish.getSleep() + type.getSleepDelta()));
        fish.setMentalHealth(limit(fish.getMentalHealth() + type.getMentalHealthDelta()));
        fish.setMoney(fish.getMoney() + type.getMoneyDelta());

        if (fish.getHunger() == 0 || fish.getThirst() == 0
                || fish.getSleep() == 0 || fish.getMentalHealth() == 0) {
            fish.setAlive(false);
            fish.setDied(true);
        }

        FishActions action = new FishActions();
        action.setFish(fish);
        action.setActionType(type);
        action.setDayNumber(fish.getCurrentDay());

        return convertToDTO(fishActionRepository.save(action));
    }

    public FishActionsDTO getFishAction(Long id) {

        FishActions fishActions = fishActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FishAction not found"));

        return convertToDTO(fishActions);
    }

    public List<FishActionsDTO> getActionsByFish(Long fishId) {

        if (fishRepository.findByIdAndDeletedFalse(fishId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fish not found");
        }

        return fishActionRepository.findByFishId(fishId)
                .stream()
                .map(this::convertToDTO)
                .toList(); // Java 16+ ; sinon : .collect(Collectors.toList())
    }

    private FishActionsDTO convertToDTO(FishActions fishActions) {

        FishActionsDTO dto = new FishActionsDTO();

        dto.setId(fishActions.getId());
        dto.setFishId(fishActions.getFish().getId());
        dto.setDayNumber(fishActions.getDayNumber());

        ActionTypeDTO actionTypeDTO = new ActionTypeDTO();
        BeanUtils.copyProperties(fishActions.getActionType(), actionTypeDTO);
        dto.setActionType(actionTypeDTO);

        return dto;
    }

    private int limit(int value) {
        return Math.max(0, Math.min(100, value));
    }
}