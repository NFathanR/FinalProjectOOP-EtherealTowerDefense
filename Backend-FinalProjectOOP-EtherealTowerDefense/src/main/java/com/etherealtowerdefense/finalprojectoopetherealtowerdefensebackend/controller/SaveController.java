package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.controller;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto.Dto;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service.AuthService;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service.SaveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/saves")
public class SaveController {

    private final AuthService auth;
    private final SaveService saves;

    public SaveController(AuthService auth, SaveService saves) {
        this.auth = auth;
        this.saves = saves;
    }

    @PutMapping("/{slot}")
    public Dto.SaveResponse save(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable("slot") int slot,
        @RequestBody Dto.SaveData body
    ) {
        GameUser user = auth.requireUser(authorization);
        return saves.save(user, slot, body);
    }

    @GetMapping("/{slot}")
    public Dto.SaveResponse load(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @PathVariable("slot") int slot
    ) {
        GameUser user = auth.requireUser(authorization);
        return saves.load(user, slot);
    }
}
