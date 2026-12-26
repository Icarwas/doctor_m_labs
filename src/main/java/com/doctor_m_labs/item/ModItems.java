package com.doctor_m_labs.item;

import com.doctor_m_labs.entities.ModEntities;
import com.doctor_m_labs.item.sar.SARAItem;
import com.doctor_m_labs.item.sar.SARHItem;
import com.doctor_m_labs.item.sar.SARLItem;
import mosslib.core.api.AutoRegister;
import net.minecraft.world.item.Item;

public final class ModItems {
    private ModItems(){}

    public static final Item SARL = AutoRegister.item("doctor_m_labs","sarl",props -> new SARLItem(props.stacksTo(1)));
    public static final Item SARH = AutoRegister.item("doctor_m_labs","sarh",props -> new SARAItem(props.stacksTo(1)));
    public static final Item SARA = AutoRegister.item("doctor_m_labs","sara",props -> new SARHItem(props.stacksTo(1)));

    public static void register(){
        AutoRegister.items(ModItems.class);
    }
}
