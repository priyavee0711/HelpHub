package com.helphub.service;

import com.helphub.model.Need;

/** A need together with its calculated progress (used by the templates). */
public class NeedRow {
    private final Need need;
    private final NeedProgress progress;

    public NeedRow(Need need, NeedProgress progress) {
        this.need = need;
        this.progress = progress;
    }
    public Need getNeed() { return need; }
    public NeedProgress getProgress() { return progress; }
}
