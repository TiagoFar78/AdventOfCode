package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import main.Challenge;

public class Day09Part1 extends Challenge {
    
    private static final Map<Character, Integer> base = Map.of('|', 2, '-', 3, 'F', 5, '7', 7, 'L', 11, 'J', 13);
    
    private static final List<Character> leftBlocks = List.of('#', '|', '7', 'J');
    private static final List<Character> rightBlocks = List.of('#', '|', 'F', 'L');
    private static final List<Character> upBlocks = List.of('#', '-', 'L', 'J');
    private static final List<Character> downBlocks = List.of('#', '-', '7', 'F');
    
    private long solve(List<String> gridList) {
        int n = gridList.size();
        int m = gridList.get(0).length();
        char[][] grid = toCharArray(gridList);
        fillKnowCells(grid, n, m);
        return calculatePrintTime(grid, n, m);
    }    
    
    private void fillKnowCells(char[][] grid, int n, int m) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < m; j++) {
                    changed = changed || placePiece(grid, n, m, i, j);
                }
            }
        }
    }
    
    private boolean placePiece(char[][] grid, int n, int m, int i, int j) {
        if (grid[i][j] != '.') {
            return false;
        }
        
        boolean leftBlocked = j - 1 < 0 || leftBlocks.contains(grid[i][j - 1]);
        boolean rightBlocked = j + 1 >= m || rightBlocks.contains(grid[i][j + 1]);
        boolean upBlocked = i - 1 < 0 || upBlocks.contains(grid[i - 1][j]);
        boolean downBlocked = i + 1 >= n || downBlocks.contains(grid[i + 1][j]);
        
        char newChar = '.';
        if (leftBlocked && rightBlocked) {
            newChar = '|';
        }
        else if (leftBlocked && upBlocked) {
            newChar = 'F';
        }
        else if (leftBlocked && downBlocked) {
            newChar = 'L';
        }
        else if (rightBlocked && downBlocked) {
            newChar = 'J';
        }
        else if (rightBlocked && upBlocked) {
            newChar = '7';
        }
        else if (downBlocked && upBlocked) {
            newChar = '-';
        }
        
        if (newChar != '.') {
            grid[i][j] = newChar;
            return true;
        }
        
        boolean leftForced = j - 1 >= 0 && !leftBlocks.contains(grid[i][j - 1]) && grid[i][j - 1] != '.';
        boolean rightForced = j + 1 < m && !rightBlocks.contains(grid[i][j + 1]) && grid[i][j + 1] != '.';
        boolean upForced = i - 1 >= 0 && !upBlocks.contains(grid[i - 1][j]) && grid[i - 1][j] != '.';
        boolean downForced = i + 1 < n && !downBlocks.contains(grid[i + 1][j]) && grid[i + 1][j] != '.';
        
        if (leftForced && rightForced) {
            newChar = '-';
        }
        else if (leftForced && upForced) {
            newChar = 'J';
        }
        else if (leftForced && downForced) {
            newChar = '7';
        }
        else if (rightForced && downForced) {
            newChar = 'F';
        }
        else if (rightForced && upForced) {
            newChar = 'L';
        }
        else if (downForced && upForced) {
            newChar = '|';
        }
        
        grid[i][j] = newChar;
        return newChar != '.';
    }

    private char[][] toCharArray(List<String> l) {
        int n = l.size();
        int m = l.get(0).length();
        char[][] a = new char[n][m];
        for (int i = 0; i < n; i++) {
            a[i] = l.get(i).toCharArray();
        }
        
        return a;
    }
    
    private long calculatePrintTime(char[][] grid, int n, int m) {
        long microseconds = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                char c = grid[i][j];
                int baseValue = base.containsKey(c) ? base.get(c) : 0;
                microseconds += baseValue * (1 + j * 1000 + i);
            }
        }
        
        return microseconds;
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
