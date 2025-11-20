package assets;

import java.io.Serializable;
import java.util.ArrayList;

public class Card implements Serializable {
    int id;
    String name;
    ArrayList<Integer> enemies;

    public Card(int id, String name, ArrayList<Integer> enemies) {
        this.id = id;
        this.name = name;
        this.enemies = enemies;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Integer> getEnemies() {
        return enemies;
    }

    @Override
    public String toString(){
        return getName();
    }
}
