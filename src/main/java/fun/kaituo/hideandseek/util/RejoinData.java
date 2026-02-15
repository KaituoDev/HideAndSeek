package fun.kaituo.hideandseek.util;

import fun.kaituo.gameutils.util.GameInventory;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public class RejoinData {
    public final UUID gameUUID;
    public final Location location;
    public final GameInventory inventory;
    public final GameCharacter character;

    public RejoinData(Player p, GameCharacter character, UUID gameUUID) {
        this.gameUUID = gameUUID;
        location = p.getLocation();
        inventory = new GameInventory(p);
        this.character = character;
    }
}
