package year2026;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import main.Challenge;

public class Day03Part2 extends Challenge {
    
    private static final char TREE = '#';
    
    private long solve(List<String> grid) {
        Set<String> treeLocations = new HashSet<>();
        int n = grid.size();
        int m = grid.get(0).length();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid.get(i).charAt(j) == TREE) {
                    treeLocations.add(i + " " + j);
                }
            }
        }

        int squares = 0;
        for (String p1 : treeLocations) {
            for (String p2 : treeLocations) {
                if (p1.equals(p2)) {
                    continue;
                }
                String[] p1Split = p1.split(" ");
                int p1x = Integer.parseInt(p1Split[0]);
                int p1y = Integer.parseInt(p1Split[1]);
                
                String[] p2Split = p2.split(" ");
                int p2x = Integer.parseInt(p2Split[0]);
                int p2y = Integer.parseInt(p2Split[1]);
                
                int mx = p2x - p1x;
                int my = p2y - p1y;
                
                int p3x = p2x - my;
                int p3y = p2y + mx;
                if (!treeLocations.contains(p3x + " " + p3y)) {
                    continue;
                }
                
                int p4x = p3x - mx;
                int p4y = p3y - my;
                if (treeLocations.contains(p4x + " " + p4y)) {
                    squares++;
                }
            }
        }
        
        return squares / 4;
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
