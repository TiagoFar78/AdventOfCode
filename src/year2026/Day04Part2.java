package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import main.Challenge;

public class Day04Part2 extends Challenge {
    
    private long solve(List<String> barcodes) {
        StringBuilder sb = new StringBuilder();
        for (String barcode : barcodes) {
            sb.append(barcode);
        }
        
        return solve(sb.toString());
    }
    
    private long solve(String barcode) {
        int size = 1;
        while (!canSolveFor(barcode, size)) {
            size++;
        }
        
        return size;
    }
    
    private boolean canSolveFor(String barcode, int size) {
        Character[] solution = new Character[size];
        for (int i = 0; i < barcode.length(); i++) {
            if (barcode.charAt(i) == '?') {
                continue;
            }
            
            if (solution[i % size] != null && solution[i % size] != barcode.charAt(i)) {
                return false;
            }
            solution[i % size] = barcode.charAt(i);
        }
        
        return true;
    }
    
    @Override
    public long solve() {
        List<String> barcodes = new ArrayList<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            barcodes.add(reader.nextLine());
        }
        reader.close();
        
        return solve(barcodes);
    }

}
