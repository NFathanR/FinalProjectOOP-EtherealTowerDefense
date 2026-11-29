package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
}
