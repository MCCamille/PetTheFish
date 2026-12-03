package com.basespringboot.controller;

import com.basespringboot.dto.ActionTypeDTO;
import com.basespringboot.service.ActionTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/action-types")
public class ActionTypeController {

    private final ActionTypeService service;

    public ActionTypeController(ActionTypeService service) {
        this.service = service;
    }

    @GetMapping
    public List<ActionTypeDTO> getAll() {
        return service.findAll();
    }

    @PostMapping
    public ActionTypeDTO create(@RequestBody ActionTypeDTO dto) {
        return service.create(dto);
    }
}