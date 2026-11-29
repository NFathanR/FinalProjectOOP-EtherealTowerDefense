package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Batas nomor slot save (1..9). */
public final class SaveSlots {

    public static final int MIN = 1;
    public static final int MAX = 9;

    private SaveSlots() { }

    public static void check(int slot) {
        if (slot < MIN || slot > MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slot harus " + MIN + ".." + MAX);
        }
    }
}
