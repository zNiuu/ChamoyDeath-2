package io.github.zniuu.chamoydeath.soullink;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;
import java.util.UUID;

/** Marca la inventory del menú de Soul Link para poder identificarla en los clicks. */
public class SoulLinkGUIHolder implements InventoryHolder {

    private Inventory inventory;
    private List<UUID> orden;

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public List<UUID> getOrden() {
        return orden;
    }

    public void setOrden(List<UUID> orden) {
        this.orden = orden;
    }
}