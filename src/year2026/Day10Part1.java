package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;

import main.Challenge;

public class Day10Part1 extends Challenge {
    
    private static final char ROBOT = '@';
    private static final char SHELTER = 'S';
    private static final char CRYSTAL = '#';

    private static final int[][] DIRS = {
            { 1, 0 },
            { 0, 1 },
            { -1, 0 },
            { 0, -1 }
    };
    
    private long solve(List<List<String>> regions) {
        long mult = 1;
        for (List<String> region : regions) {
            mult *= solveRegion(region);
        }
        
        return mult;
    }
    
    private int solveRegion(List<String> region) {
        int sum = 0;
        int m = region.get(0).length();
        for (int j = 1; j < m; j++) {
            if (region.get(1).charAt(j) == ROBOT) {
                sum += solveRobot(region, 1, j);
            }
        }
        
        return sum;
    }
    
    private int solveRobot(List<String> region, int i, int j) {
        Queue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); // { moves, i, j, prevI, prevJ }
        pq.add(new int[] { 0, i, j, i, j });
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            char c = region.get(curr[1]).charAt(curr[2]);
            if (c == SHELTER) {
                return curr[0];
            }
            
            if (c == CRYSTAL) {
                continue;
            }
            
            for (int[] dir : DIRS) {
                int newI = curr[1] + dir[0];
                int newJ = curr[2] + dir[1];
                if (newI == curr[3] && newJ == curr[4]) {
                    continue;
                }
                
                pq.add(new int[] { curr[0] + 1, newI, newJ, curr[1], curr[2] });
            }
        }
        
        throw new IllegalStateException(); 
    }

    @Override
    public long solve() {
        List<List<String>> regions = new ArrayList<>();
        
        Scanner reader = getInputFile();
        List<String> region = new ArrayList<>();
        while (reader.hasNextLine()) {
            String line = reader.nextLine();
            if (line.isEmpty()) {
                regions.add(region);
                region = new ArrayList<>();
                continue;
            }
            
            region.add(line);
        }
        reader.close();
        regions.add(region);
        
        return solve(regions);
    }

}
