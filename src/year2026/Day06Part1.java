package year2026;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Scanner;

import main.Challenge;

public class Day06Part1 extends Challenge {
    
    private long solve(Map<Integer, List<Integer>> connections) {
        int threeConnectionsCounts = 0;
        int twoConnectionsId = -1;
        for (Entry<Integer, List<Integer>> entry : connections.entrySet()) {
            int size = entry.getValue().size();
            if (size == 2) {
                twoConnectionsId = entry.getKey();
            }
            else if (size == 3) {
                threeConnectionsCounts++;
            }
        }
        
        int middleElementMoves = threeConnectionsCounts / 4 / 2 + 1;
        List<Integer> previousAdjacent = new ArrayList<>();
        List<Integer> adjacent = new ArrayList<>();
        int current = twoConnectionsId;
        for (int i = 0; i < middleElementMoves; i++) {
            adjacent.clear();
            for (int connection : connections.get(current)) {
                if (!previousAdjacent.contains(connection)) {
                    adjacent.add(connection);
                }
            }
            
            current = common(connections.get(adjacent.get(0)), connections.get(adjacent.get(1)), current);
            
            previousAdjacent.clear();
            previousAdjacent.addAll(adjacent);
        }
        
        return current;
    }
    
    private int common(List<Integer> l1, List<Integer> l2, int excluding) {
        for (int e1 : l1) {
            if (e1 != excluding && l2.contains(e1)) {
                return e1;
            }
        }
        
        throw new IllegalStateException();
    }
    
    @Override
    public long solve() {
        Map<Integer, List<Integer>> connections = new HashMap<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            String[] parts = reader.nextLine().split("-");
            int left = Integer.parseInt(parts[0]);
            connections.putIfAbsent(left, new ArrayList<>());
            List<Integer> leftConnections = connections.get(left);
            
            for (String rightString : parts[1].split(",")) {
                int right = Integer.parseInt(rightString);
                leftConnections.add(right);
                connections.putIfAbsent(right, new ArrayList<>());
                connections.get(right).add(left);
            }
        }
        reader.close();
        
        return solve(connections);
    }

}
