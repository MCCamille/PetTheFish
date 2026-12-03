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
import org.springframework.transaction.annotation.Transactional;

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

    public FishActionsDTO createFishAction(FishActionsDTO fishActionDTO) {

        Fish fish = fishRepository.findById(fishActionDTO.getFishId())
                .orElseThrow(() -> new RuntimeException("Fish not found"));

        ActionType actionType = actionTypeRepository.findById(fishActionDTO.getActionType().getId())
                .orElseThrow(() -> new RuntimeException("ActionType not found"));



        fish.setHunger(limit(fish.getHunger() + actionType.getHungerDelta()));
        fish.setThirst(limit(fish.getThirst() + actionType.getThirstDelta()));
        fish.setSleep(limit(fish.getSleep() + actionType.getSleepDelta()));
        fish.setMentalHealth(limit(fish.getMentalHealth() + actionType.getMentalHealthDelta()));
        fish.setMoney(fish.getMoney() + actionType.getMoneyDelta());
        FishActions fishAction = new FishActions();

        fishAction.setFish(fish);
        fishAction.setActionType(actionType);
        fishAction.setDayNumber(fishActionDTO.getDayNumber());

        FishActions savedFishAction = fishActionRepository.save(fishAction);

        return convertToDTO(savedFishAction);
    }

    public FishActionsDTO getFishAction(Long id) {

        FishActions fishActions = fishActionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FishAction not found"));

        return convertToDTO(fishActions);
    }

    public List<FishActionsDTO> getActionsByFish(Long fishId) {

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