package io.github.zniuu.chamoydeath.wormhole;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;
import java.util.UUID;

public class WormholeGUIHolder implements InventoryHolder {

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