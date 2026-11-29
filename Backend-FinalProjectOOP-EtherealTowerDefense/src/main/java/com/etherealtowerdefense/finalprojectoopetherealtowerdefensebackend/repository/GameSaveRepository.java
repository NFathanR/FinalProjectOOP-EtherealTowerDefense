package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameSave;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameSaveRepository extends JpaRepository<GameSave, Long> {
    Optional<GameSave> findByUserAndSlot(GameUser user, int slot);
}
