
package test;
import java.util.ArrayList;
import util.*;
import model.Player;
import controller.GameController;
public class TestNewFeatures {
 public static void main(String[] args) throws Exception {
   SaveManager sm = new SaveManager();
   ArrayList<SavedTower> towers = new ArrayList<>();
   towers.add(new SavedTower("IceTower", 120, 150));
   GameSaveData data = new GameSaveData(1, "PlayerTest", 300, 450, "Hard", 3, towers);
   sm.save(data);
   GameSaveData loaded = sm.load();
   if (loaded.getWave()!=3 || loaded.getTowers().size()!=1 || !loaded.getDifficulty().equals("Hard"))
     throw new AssertionError("Save/load mismatch");
   Player p = new Player(1, "PlayerTest", 500);
   GameController gc = new GameController(p, "Hard");
   gc.prepareResume(3);
   gc.startGame();
   if (gc.getGameManager().getWaveManager().getCurrentWave()!=3)
     throw new AssertionError("Resume wave mismatch: "+gc.getGameManager().getWaveManager().getCurrentWave());
   if (gc.getTowerController().getTowerCounts().size()!=0) throw new AssertionError();
   System.out.println("Save/load OK; resume wave OK; difficulty="+gc.getDifficulty());
 }
}
