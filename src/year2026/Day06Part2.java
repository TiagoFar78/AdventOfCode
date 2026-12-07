package year2026;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Scanner;

import main.Challenge;

public class Day06Part2 extends Challenge {
    
    private static final int[][] DIRS = {
            { 1, 0 },
            { 0, -1 },
            { -1, 0 },
            { 0, 1 }
    };    
    
    private String solve(Map<Integer, List<Integer>> connections) {
        int threeConnectionsCounts = 0;
        List<Integer> twoConnectionsIds = new ArrayList<>();
        for (Entry<Integer, List<Integer>> entry : connections.entrySet()) {
            int size = entry.getValue().size();
            if (size == 2) {
                twoConnectionsIds.add(entry.getKey());
            }
            else if (size == 3) {
                threeConnectionsCounts++;
            }
        }
        
        int sideSize = threeConnectionsCounts / 4 + 2;
        int[][] grid = new int[sideSize][sideSize];
        grid[0][0] = twoConnectionsIds.remove(0);
        fillMainDiagonal(connections, grid, sideSize);
        twoConnectionsIds.remove(Integer.valueOf(grid[sideSize - 1][sideSize - 1]));
        
        grid[0][sideSize - 1] = twoConnectionsIds.remove(0);
        fillOtherDiagonal(connections, grid, sideSize);
        
        int middleCell = sideSize / 2;
        for (int[] dir : DIRS) {
            for (int distance = 1; distance <= sideSize / 2; distance += 2) {
                for (int diag = 0; distance + diag <= sideSize / 2; diag++) {
                    int r = middleCell + dir[0] * distance + dir[0] * diag;
                    int c = middleCell + dir[1] * distance + dir[1] * diag;
                    completeCell(connections, grid, r + dir[1] * diag, c + dir[0] * diag, dir[0], dir[1]);
                    completeCell(connections, grid, r - dir[1] * diag, c - dir[0] * diag, dir[0], dir[1]);
                }
            }
        }
        
        int[] pos1 = null, pos2 = null, pos3 = null, pos2026 = null;
        for (int i = 0; i < sideSize; i++) {
            for (int j = 0; j < sideSize; j++) {
                if (grid[i][j] == 1) {
                    pos1 = new int[] { i, j };
                }
                else if (grid[i][j] == 2) {
                    pos2 = new int[] { i, j };
                }
                else if (grid[i][j] == 3) {
                    pos3 = new int[] { i, j };
                }
                else if (grid[i][j] == 2026) {
                    pos2026 = new int[] { i, j };
                }
            }
        }

        int[] target1 = new int[] { 47, 30 };
        int[] target2 = new int[] { 29, 59 };
        int[] target3 = new int[] { 56, 35 };
        int[] targetDiff12 = new int[] { target2[0] - target1[0], target2[1] - target1[1] };
        int[] targetDiff13 = new int[] { target3[0] - target1[0], target3[1] - target1[1] };
        int[] targetDiff23 = new int[] { target3[0] - target2[0], target3[1] - target2[1] };
        
        int center = sideSize / 2;
        int i = 0;
        while (!pointsRelationMatch(pos1, pos2, pos3, targetDiff12, targetDiff13, targetDiff23) && i < 4) {
            rotate90(pos1, center);
            rotate90(pos2, center);
            rotate90(pos3, center);
            rotate90(pos2026, center);
            i++;
        }
        
        if (!pointsRelationMatch(pos1, pos2, pos3, targetDiff12, targetDiff13, targetDiff23) && i == 4) {
            flip(pos1, center);
            flip(pos2, center);
            flip(pos3, center);
            flip(pos2026, center);
        }
        
        i = 0;
        while (!pointsRelationMatch(pos1, pos2, pos3, targetDiff12, targetDiff13, targetDiff23) && i < 4) {
            rotate90(pos1, center);
            rotate90(pos2, center);
            rotate90(pos3, center);
            rotate90(pos2026, center);
            i++;
        }
        
        if (!pointsRelationMatch(pos1, pos2, pos3, targetDiff12, targetDiff13, targetDiff23) && i == 4) {
            throw new IllegalStateException("Weird... For my input it worked fine. If this message shows I have no clue why it isn't working... Maybe 45º rotation?");
        }
        
        pos2026[0] += target1[0] - pos1[0];
        pos2026[1] += target1[1] - pos1[1];
        
        return pos2026[0] + "," + pos2026[1];
    }

    private void fillMainDiagonal(Map<Integer, List<Integer>> connections, int[][] grid, int sideSize) {
        List<Integer> previousAdjacent = new ArrayList<>();
        List<Integer> adjacent = new ArrayList<>();
        for (int i = 1; i < sideSize; i++) {
            adjacent.clear();
            for (int connection : connections.get(grid[i - 1][i - 1])) {
                if (!previousAdjacent.contains(connection)) {
                    adjacent.add(connection);
                }
            }
            
            grid[i][i] = common(connections.get(adjacent.get(0)), connections.get(adjacent.get(1)), grid[i - 1][i - 1]);
            
            previousAdjacent.clear();
            previousAdjacent.addAll(adjacent);
        }
    }
    
    private void fillOtherDiagonal(Map<Integer, List<Integer>> connections, int[][] grid, int sideSize) {
        List<Integer> previousAdjacent = new ArrayList<>();
        List<Integer> adjacent = new ArrayList<>();
        for (int i = 1; i < sideSize; i++) {
            adjacent.clear();
            for (int connection : connections.get(grid[i - 1][sideSize - 1 - i + 1])) {
                if (!previousAdjacent.contains(connection)) {
                    adjacent.add(connection);
                }
            }
            
            grid[i][sideSize - 1 - i] = common(
                    connections.get(adjacent.get(0)), connections.get(adjacent.get(1)), 
                    grid[i - 1][sideSize - 1 - i + 1]);
            
            previousAdjacent.clear();
            previousAdjacent.addAll(adjacent);
        }
    }
    
    private void completeCell(Map<Integer, List<Integer>> connections, int[][] grid, int r, int c, int dr, int dc) {
        List<Integer> adjacent = dr == 0 ? 
                List.of(grid[r][c - dc], grid[r - 1][c], grid[r + 1][c]) :
                List.of(grid[r - dr][c], grid[r][c - 1], grid[r][c + 1]);
        int common = common(connections, adjacent.get(0), adjacent.get(1), adjacent.get(2));
        grid[r][c] = common;
        List<Integer> otherConnection = new ArrayList<>(connections.get(common));
        otherConnection.removeAll(adjacent);
        
        if (!otherConnection.isEmpty()) {
            grid[r + dr][c + dc] = otherConnection.get(0);
        }
    }
    
    private boolean pointsRelationMatch(int[] p1, int[] p2, int[] p3, int[] target12, int[] target13, int[] target23) {
        int[] diff12 = new int[] { p2[0] - p1[0], p2[1] - p1[1] };
        int[] diff13 = new int[] { p3[0] - p1[0], p3[1] - p1[1] };
        int[] diff23 = new int[] { p3[0] - p2[0], p3[1] - p2[1] };
        return diff12[0] == target12[0] && diff12[1] == target12[1] &&
                diff13[0] == target13[0] && diff13[1] == target13[1] &&
                diff23[0] == target23[0] && diff23[1] == target23[1];
    }
    
    private void rotate90(int[] pos, int center) {
        pos[0] -= center;
        pos[1] -= center;
        
        int temp = pos[0];
        pos[0] = -pos[1];
        pos[1] = temp;
        
        pos[0] += center;
        pos[1] += center;
    }
    
    private void flip(int[] pos, int center) {
        pos[0] -= center;
        pos[1] -= center;
        
        pos[1] = -pos[1];
        
        pos[0] += center;
        pos[1] += center;
    }
    
    @SuppressWarnings("unused")
    private void printGrid(int[][] grid) {
        int n = grid.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }
    }

    private int common(List<Integer> l1, List<Integer> l2, int excluding) {
        for (int e1 : l1) {
            if (e1 != excluding && l2.contains(e1)) {
                return e1;
            }
        }
        
        throw new IllegalStateException();
    }
    
    private int common(Map<Integer, List<Integer>> connections, int e1, int e2, int e3) {
        List<Integer> temp = new ArrayList<>(connections.get(e1));
        temp.retainAll(connections.get(e2));
        temp.retainAll(connections.get(e3));
        return temp.get(0);
    }
    
    @Override
    public String solveString() {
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

    @Override
    public long solve() {
        return 0; // Ignored
    }

}
