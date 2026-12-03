package com.basespringboot.repository;

import com.basespringboot.entity.Fish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FishActionsRepository extends JpaRepository<Fish, Long> {
}
