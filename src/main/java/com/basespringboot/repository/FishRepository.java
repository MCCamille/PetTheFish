
package com.basespringboot.repository;

import com.basespringboot.entity.Fish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FishRepository extends JpaRepository<Fish, Long> {

    List<Fish> findByDeletedFalse();

    Optional<Fish> findByIdAndDeletedFalse(Long id);
}
