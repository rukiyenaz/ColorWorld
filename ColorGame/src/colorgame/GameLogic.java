package colorgame;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class GameLogic {
    public static ArrayList<Color> createColors(int row, int column) {
        int sumCard = row * column;
        int pairCount = sumCard / 2;
        ArrayList<Color> colorPool = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < pairCount; i++) {
            Color randomColor = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
            colorPool.add(randomColor);
            colorPool.add(randomColor);
        }

        Collections.shuffle(colorPool); 
        return colorPool;
    }
}