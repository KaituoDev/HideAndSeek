package fun.kaituo.hideandseek.listener;

import fun.kaituo.gameutils.util.AbstractSignListener;
import fun.kaituo.hideandseek.HideAndSeekGame;
import org.bukkit.Location;
import org.bukkit.event.player.PlayerInteractEvent;

public class GameTimeSignListener extends AbstractSignListener {

    private int gameTimeMinutes = 3;
    private final HideAndSeekGame game;

    public GameTimeSignListener(HideAndSeekGame plugin, Location location) {
        super(plugin, location);
        game = plugin;
        lines.set(0, "寻找时间为 " + gameTimeMinutes + " 分钟");
        update();
    }

    @Override
    public void onRightClick(PlayerInteractEvent event) {
        if (game.getState() != game.getIdleState()) return;
        if (gameTimeMinutes < 10) {
            gameTimeMinutes++;
        }
        lines.set(0, "寻找时间为 " + gameTimeMinutes + " 分钟");
        update();
    }

    @Override
    public void onSneakingRightClick(PlayerInteractEvent event) {
        if (game.getState() != game.getIdleState()) return;
        if (gameTimeMinutes > 3) {
            gameTimeMinutes--;
        }
        lines.set(0, "寻找时间为 " + gameTimeMinutes + " 分钟");
        update();
    }

    @Override
    public void update() {
        super.update();
        game.setGameTimeMinutes(gameTimeMinutes);
    }
}
