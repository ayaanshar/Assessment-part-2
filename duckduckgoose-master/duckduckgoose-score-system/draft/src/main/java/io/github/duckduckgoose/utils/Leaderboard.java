package io.github.duckduckgoose.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.util.ArrayList;
import java.util.Scanner;

//holds the top 5 scores and saves them to a text file
//the scores are always kept in order from highest to lowest
public class Leaderboard {
    private static final String fileName = ".duckduckgoose/leaderboard.txt";
    private static final int maxEntries = 5;
    private ArrayList<String[]> entries = new ArrayList<>(); //each entry is {name, score}

    public Leaderboard() {
        read(); //loads any saved scores as soon as the leaderboard is made
    }

    public void read() {
        entries.clear(); //stops the scores being added twice if read() is called again
        FileHandle file = Gdx.files.external(fileName);
        if (!file.exists()) {
            return; //no scores saved yet so the leaderboard stays empty
        }

        Scanner scanner = new Scanner(file.readString());
        while (scanner.hasNextLine()) {
            String[] parts = scanner.nextLine().split(",");
            //skips any line that isn't "name,score" so a broken line can't crash the game
            if (parts.length == 2 && parts[1].matches("[0-9]+")) {
                insertEntry(parts[0], Integer.parseInt(parts[1]));
            }
        }
        scanner.close();
    }

    //returns true if the score is good enough to get onto the leaderboard
    public boolean isHighScore(int score) {
        if (entries.size() < maxEntries) {
            return true; //there's still a free spot
        }
        //the last entry is always the lowest because the list is kept in order
        int lowestScore = Integer.parseInt(entries.get(entries.size() - 1)[1]);
        return score > lowestScore;
    }

    //adds a new score to the leaderboard and saves it
    public void addScore(String name, int score) {
        insertEntry(name, score);
        write();
    }

    //puts the score in the right place so the list stays in order from highest to lowest
    private void insertEntry(String name, int score) {
        int position = entries.size(); //goes at the bottom unless it beats one of the scores
        for (int i = 0; i < entries.size(); i++) {
            if (score > Integer.parseInt(entries.get(i)[1])) {
                position = i;
                break;
            }
        }
        entries.add(position, new String[] {name, String.valueOf(score)});

        //only keeps the top 5
        //loops backwards so removing an entry doesn't skip the next one
        for (int i = entries.size() - 1; i >= maxEntries; i--) {
            entries.remove(i);
        }
    }

    public ArrayList<String[]> getEntries() {
        return entries;
    }

    //turns the entries back into lines of "name,score" and saves them to the file
    public void write() {
        String text = "";
        for (String[] entry : entries) {
            text += entry[0] + "," + entry[1] + "\n";
        }
        Gdx.files.external(fileName).writeString(text, false); //false overwrites the file instead of adding to the end
    }
}
