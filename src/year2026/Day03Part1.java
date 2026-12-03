package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import main.Challenge;

public class Day03Part1 extends Challenge {
    
    private static final char TREE = '#';
    
    private long solve(List<String> grid) {
        int squares = 0;
        int n = grid.size();
        int m = grid.get(0).length();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid.get(i).charAt(j) == TREE) {
                    for (int d = 1; i + d < n && j + d < m; d++) {
                       if (grid.get(i + d).charAt(j + d) == TREE && 
                               grid.get(i + d).charAt(j) == TREE && 
                               grid.get(i).charAt(j + d) == TREE) {
                           squares++;
                       }
                    }
                }
            }
        }
        
        return squares;
    }
    
    @Override
    public long solve() {
        List<String> grid = new ArrayList<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            grid.add(reader.nextLine());
        }
        reader.close();
        
        return solve(grid);
    }

}
