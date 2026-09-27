package fun.kaituo.hideandseek.state;

import fun.kaituo.gameutils.game.GameState;
import fun.kaituo.gameutils.util.ItemUtils;
import fun.kaituo.gameutils.util.PlayerUtils;
import fun.kaituo.hideandseek.HideAndSeekGame;
import fun.kaituo.hideandseek.listener.GameTimeSignListener;
import fun.kaituo.hideandseek.util.GameCharacter;
import fun.kaituo.hideandseek.util.LocationUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Powerable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Objective;

import java.util.*;

public class IdleState implements GameState, Listener {

    private GameTimeSignListener gameTimeSignListener;

    private HideAndSeekGame game;
    private final Set<Integer> taskIds = new HashSet<>();

    public void init(HideAndSeekGame game) {
        this.game = game;
        gameTimeSignListener = new GameTimeSignListener(game, game.getLoc("gameTimeSign"));
    }

    @Override
    public void enter() {
        Bukkit.getPluginManager().registerEvents(this, game);
        Bukkit.getPluginManager().registerEvents(gameTimeSignListener, game);
        for (Player p : game.getPlayers()) {
            addPlayer(p);
        }
        Objective mainObjective = game.getMainObjective();
        game.clearMainObjective();
        game.setMainObjectiveDisplay(HideAndSeekGame.MainObjectiveDisplay.IDLE);
        mainObjective.displayName(Component.text("当前角色数量"));
        mainObjective.getScore("hider_count").setScore(game.getPlayers().size());
        mainObjective.getScore("seeker_count").setScore(0);
        Block startButton = Objects.requireNonNull(game.getLoc("startButton")).getBlock();
        startButton.setType(Material.OAK_BUTTON);
        Directional buttonData = (Directional) startButton.getBlockData();
        buttonData.setFacing(BlockFace.EAST);
        startButton.setBlockData(buttonData);
    }

    @Override
    public void exit() {
        HandlerList.unregisterAll(this);
        HandlerList.unregisterAll(gameTimeSignListener);
        for (Player p : game.getPlayers()) {
            removePlayer(p);
        }
        for (Integer taskId : taskIds) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        taskIds.clear();
    }

    @Override
    public void tick() {
    }

    @Override
    public void addPlayer(Player player) {
        player.setRespawnLocation(game.getLoc("hub"), true);
        player.getInventory().addItem(ItemUtils.getMenu());
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, -1, 4, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, -1, 0, false, false));
        player.teleport(game.getGameTeleportLocation());
        player.setExp(0);
        player.setLevel(0);
        game.selectCharacter(player, GameCharacter.HIDER);
    }

    @Override
    public void removePlayer(Player player) {
        player.getInventory().clear();
        player.removePotionEffect(PotionEffectType.RESISTANCE);
        player.removePotionEffect(PotionEffectType.SATURATION);
    }

    @Override
    public void forceStop() {
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Location location = Objects.requireNonNull(event.getClickedBlock()).getLocation();
        if (LocationUtils.blockLocationEquals(location, Objects.requireNonNull(game.getLoc("startButton")))) {
            if (((Powerable) event.getClickedBlock().getBlockData()).isPowered())
                return;
            for (Player player : game.getPlayers()) {
                if (!game.getSeekers().contains(player) && !game.getHiders().contains(player)) {
                    game.selectCharacter(player, GameCharacter.HIDER);
                }
            }
            if (game.getPlayers().size() < 2) {
                Player player = event.getPlayer();
                player.sendMessage(Component.text("人数不足，无法开始游戏！", NamedTextColor.RED));
                return;
            }

            // select 20% random player to be seeker
            List<Player> playerList = new ArrayList<>(game.getPlayers());
            Random random = new Random();
            final int seekerCount = (int) Math.ceil(playerList.size() * 0.2);
            for (int i = 0; i < seekerCount; i++) {
                int index = random.nextInt(playerList.size());
                Player seeker = playerList.remove(index);
                game.selectCharacter(seeker, GameCharacter.SEEKER);
                seeker.sendMessage(Component.text("你是搜寻者！", NamedTextColor.GOLD));
                for (Player p : game.getPlayers()) {
                    if (!p.equals(seeker)) {
                        p.sendMessage(Component.text(seeker.getName() + " 被选为搜寻者！", NamedTextColor.GREEN));
                    }
                }
            }
            for (Player player : game.getPlayers()) {
                taskIds.addAll(PlayerUtils.displayCountdown(player, 5, game));
            }
            taskIds.add(Bukkit.getScheduler().runTaskLater(game,
                    () -> game.setState(game.getRunningState()), 5 * 20L).getTaskId());
        }
    }
}
