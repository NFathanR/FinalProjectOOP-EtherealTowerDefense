package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameUserRepository extends JpaRepository<GameUser, Long> {
    Optional<GameUser> findByUsername(String username);
    boolean existsByUsername(String username);
}
