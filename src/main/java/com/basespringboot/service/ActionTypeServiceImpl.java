package com.basespringboot.service;

import com.basespringboot.dto.ActionTypeDTO;
import com.basespringboot.entity.ActionType;
import com.basespringboot.repository.ActionTypeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActionTypeServiceImpl implements ActionTypeService {

    private final ActionTypeRepository repository;

    public ActionTypeServiceImpl(ActionTypeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ActionTypeDTO> findAll() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public ActionTypeDTO findById(Integer id) {
        return toDTO(find(id));
    }

    @Override
    public ActionTypeDTO create(ActionTypeDTO dto) {
        ActionType entity = new ActionType();
        BeanUtils.copyProperties(dto, entity, "id");
        return toDTO(repository.save(entity));
    }

    @Override
    public ActionTypeDTO update(Integer id, ActionTypeDTO dto) {
        ActionType entity = find(id);
        BeanUtils.copyProperties(dto, entity, "id");
        return toDTO(repository.save(entity));
    }

    @Override
    public void delete(Integer id) {
        repository.delete(find(id));
    }

    private ActionType find(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("ActionType not found"));
    }

    private ActionTypeDTO toDTO(ActionType entity) {
        ActionTypeDTO dto = new ActionTypeDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}