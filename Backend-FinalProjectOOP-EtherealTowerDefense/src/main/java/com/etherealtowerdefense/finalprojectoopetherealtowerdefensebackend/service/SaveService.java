package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto.Dto;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameSave;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.SavedTower;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository.GameSaveRepository;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.util.SaveSlots;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class SaveService {

    private static final int MAX_TOWERS = 500;

    private final GameSaveRepository saves;

    public SaveService(GameSaveRepository saves) {
        this.saves = saves;
    }

    @Transactional
    public Dto.SaveResponse save(GameUser user, int slot, Dto.SaveData data) {
        SaveSlots.check(slot);
        validate(data);

        List<SavedTower> towers = new ArrayList<>();
        if (data.towers() != null) {
            for (Dto.TowerData t : data.towers()) {
                towers.add(new SavedTower(t.kind(), t.x(), t.y()));
            }
        }

        GameSave save = saves.findByUserAndSlot(user, slot).orElseGet(() -> new GameSave(user, slot));
        save.update(data.wave(), data.baseHp(), data.maxBaseHp(), data.denny(), towers);
        return toResponse(saves.save(save));
    }

    @Transactional(readOnly = true)
    public Dto.SaveResponse load(GameUser user, int slot) {
        SaveSlots.check(slot);
        GameSave save = saves.findByUserAndSlot(user, slot)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Belum ada save di slot " + slot));
        return toResponse(save);
    }

    private static void validate(Dto.SaveData d) {
        if (d == null) {
            throw bad("body kosong");
        }
        if (d.wave() < 0 || d.denny() < 0 || d.maxBaseHp() <= 0 || d.baseHp() < 0 || d.baseHp() > d.maxBaseHp()) {
            throw bad("nilai save tidak valid (wave/denny >= 0, 0 <= baseHp <= maxBaseHp, maxBaseHp > 0)");
        }
        if (d.towers() != null) {
            if (d.towers().size() > MAX_TOWERS) {
                throw bad("terlalu banyak tower (maks " + MAX_TOWERS + ")");
            }
            for (Dto.TowerData t : d.towers()) {
                if (t == null || t.kind() == null || t.kind().isBlank() || t.kind().length() > 32) {
                    throw bad("setiap tower butuh 'kind' (maks 32 karakter)");
                }
            }
        }
    }

    private static Dto.SaveResponse toResponse(GameSave save) {
        List<Dto.TowerData> towers = save.getTowers().stream()
            .map(t -> new Dto.TowerData(t.getKind(), t.getX(), t.getY()))
            .toList();
        Dto.SaveData data = new Dto.SaveData(
            save.getWave(), save.getBaseHp(), save.getMaxBaseHp(), save.getDenny(), towers);
        return new Dto.SaveResponse(save.getSlot(), save.getUpdatedAt(), data);
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
