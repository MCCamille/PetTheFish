package com.basespringboot.controller;

import com.basespringboot.dto.FishActionsDTO;
import com.basespringboot.dto.FishDTO;
import com.basespringboot.service.FishActionService;
import com.basespringboot.service.FishService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fish")
public class FishController {

    private final FishService fishService;
    private final FishActionService fishActionService;

    public FishController(FishService fishService, FishActionService fishActionService) {
        this.fishService = fishService;
        this.fishActionService = fishActionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FishDTO create(@RequestBody FishDTO dto) {
        return fishService.createFish(dto);
    }

    @GetMapping
    public List<FishDTO> getAll() {
        return fishService.getAllFish();
    }

    @GetMapping("/{id}")
    public FishDTO getOne(@PathVariable("id") Long id) {
        return fishService.getFish(id);
    }

    @PutMapping("/{id}")
    public FishDTO update(@PathVariable("id") Long id, @RequestBody FishDTO dto) {
        return fishService.updateFish(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        fishService.deleteFish(id);
    }

    @PostMapping("/{id}/actions")
    @ResponseStatus(HttpStatus.CREATED)
    public FishActionsDTO createAction(@PathVariable("id") Long id,
                                       @RequestBody FishActionsDTO dto) {
        dto.setFishId(id);
        return fishActionService.createFishAction(dto);
    }

    @GetMapping("/{id}/actions")
    public List<FishActionsDTO> getActions(@PathVariable("id") Long id) {
        return fishActionService.getActionsByFish(id);
    }
    
    @PostMapping("/{id}/next-day")
    public FishDTO nextDay(@PathVariable("id") Long id) {
        return fishService.nextDay(id);
    }
}