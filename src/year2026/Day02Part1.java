package year2026;

import java.util.Scanner;

import main.Challenge;

public class Day02Part1 extends Challenge {
    
    private long solve(String program) {
        String sequence = "roygbv";
        int distance = 0;
        int curr = 0;
        for (int i = 0; i < program.length(); i++) {
            int pos = posOf(sequence, program.charAt(i));
            distance += pos <= curr ? sequence.length() - (curr - pos) : pos - curr;
            curr = pos;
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
