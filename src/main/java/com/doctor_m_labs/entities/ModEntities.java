package com.doctor_m_labs.entities;

import mosslib.core.api.AutoRegister;

public final class ModEntities {
    private ModEntities(){
    }

    public static void register() {
        AutoRegister.entities(ModEntities.class);
    }
}
