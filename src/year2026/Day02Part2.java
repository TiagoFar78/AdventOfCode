package year2026;

import java.util.Scanner;

import main.Challenge;

public class Day02Part2 extends Challenge {
    
    private long solve(String program) {
        String perfectOrder = "rvbgyo";
        int[] counts = new int[perfectOrder.length()];
        for (int i = 0; i < program.length(); i++) {
            int pos = posOf(perfectOrder, program.charAt(i));
            counts[pos]++;
        }
        
        int first = 0;
        while (counts[first] == 0) {
            first++;
        }
        
        int distance = 6 - first;
        int letterChangeDistance = 5;
        for (int i = first + 1; i < perfectOrder.length(); i++) {
            if (counts[i] == 0) {
                letterChangeDistance--;
            }
            else {
                distance += letterChangeDistance;
                letterChangeDistance = 5;
            }
        }
        
        for (int i = first; i < perfectOrder.length(); i++) {
            distance += (Math.max(0, counts[i] - 1)) * 6;
        }
        
        return distance;
    }
    
    private int posOf(String chars, char c) {
        for (int i = 0; i < chars.length(); i++) {
            if (chars.charAt(i) == c) {
                return i;
            }
        }
        
        throw new IllegalStateException();
    }
    
    @Override
    public long solve() {
        Scanner reader = getInputFile();
        String program = reader.nextLine();
        reader.close();
        
        return solve(program);
    }

}
