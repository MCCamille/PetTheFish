package com.basespringboot.repository;

import com.basespringboot.entity.FishActions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FishActionsRepository extends JpaRepository<FishActions, Long> {

    List<FishActions> findByFishId(Long fishId);

    long countByFishIdAndDayNumberAndActionType_LongActionTrue(Long fishId, Integer dayNumber);
}