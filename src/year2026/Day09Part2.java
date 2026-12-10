package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import main.Challenge;

public class Day09Part2 extends Challenge {
    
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
//        printGrid(grid);
        fillUnknownCells(grid, n, m);
        return calculatePrintTime(grid, n, m);
    }
    
    private void fillUnknownCells(char[][] grid, int n, int m) {
        List<int[]> empty = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i][j] == '.') {
                    empty.add(new int[] { i, j });
                }
            }
        }
        
        fillUnknownCells(grid, n, m, empty, 0);
    }
    
    private boolean fillUnknownCells(char[][] grid, int n, int m, List<int[]> empty, int i) {
        if (i == empty.size()) {
            return true;
        }
        
        int[] cell = empty.get(i);
        List<Character> availablePieces = availablePieces(grid, n, m, cell[0], cell[1]);
        for (char piece : availablePieces) {
            grid[cell[0]][cell[1]] = piece;
            if (fillUnknownCells(grid, n, m, empty, i + 1)) {
                return true;
            }
        }
        
        grid[cell[0]][cell[1]] = '.';
        return false;
    }
    
    private List<Character> availablePieces(char[][] grid, int n, int m, int i, int j) {
        List<Character> allPieces = new ArrayList<>(List.of('|', '-', 'F', '7', 'L', 'J'));
        
        List<Character> left = List.of('-', '7', 'J');
        List<Character> right = List.of('-', 'F', 'L');
        List<Character> up = List.of('|', 'L', 'J');
        List<Character> down = List.of('|', '7', 'F');
        
        boolean leftBlocked = j - 1 < 0 || leftBlocks.contains(grid[i][j - 1]);
        if (leftBlocked) {
            allPieces.removeAll(left);
        }

        boolean rightBlocked = j + 1 >= m || rightBlocks.contains(grid[i][j + 1]);
        if (rightBlocked) {
            allPieces.removeAll(right);
        }
        
        boolean upBlocked = i - 1 < 0 || upBlocks.contains(grid[i - 1][j]);
        if (upBlocked) {
            allPieces.removeAll(up);
        }
        
        boolean downBlocked = i + 1 >= n || downBlocks.contains(grid[i + 1][j]);
        if (downBlocked) {
            allPieces.removeAll(down);
        }
        
        boolean leftForced = j - 1 >= 0 && !leftBlocks.contains(grid[i][j - 1]) && grid[i][j - 1] != '.';
        if (leftForced) {
            allPieces.retainAll(left);
        }
        
        boolean rightForced = j + 1 < m && !rightBlocks.contains(grid[i][j + 1]) && grid[i][j + 1] != '.';
        if (rightForced) {
            allPieces.retainAll(right);
        }
        
        boolean upForced = i - 1 >= 0 && !upBlocks.contains(grid[i - 1][j]) && grid[i - 1][j] != '.';
        if (upForced) {
            allPieces.retainAll(up);
        }
        
        boolean downForced = i + 1 < n && !downBlocks.contains(grid[i + 1][j]) && grid[i + 1][j] != '.';
        if (downForced) {
            allPieces.retainAll(down);
        }
        
        return allPieces;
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
    
    private void printGrid(char[][] grid) {
        for (char[] line : grid) {
            System.out.println(String.valueOf(line));
        }
    }

}
