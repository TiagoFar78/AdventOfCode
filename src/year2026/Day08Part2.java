package year2026;

import java.util.Scanner;

import main.Challenge;

public class Day08Part2 extends Challenge {
    
    private String solve(String seed, long passwordStart, int passwordLength) {
        int n = minimumNToFit(passwordStart + passwordLength - seed.length());
        
        char[] pass = new char[passwordLength];
        for (int i = 0; i < passwordLength; i++) {
            pass[i] = seed.charAt(indexInSeed(seed.length(), n, passwordStart + i - 1));
        }
        
        return String.valueOf(pass);
    }
    
    private int minimumNToFit(long length) {
        // n^2 + n - length * 2 >= 0
        double a = 1;
        double b = 1;
        double c = -length * 2;
        return (int) Math.ceil((-b + Math.sqrt(b * b - 4 * a * c)) / 2);
    }
    
    private int indexInSeed(int seedSize, int n, long i) {
        if (n == 0) {
            return (int) i;
        }
        
        int stringSize = seedSize + (n * n + n) / 2;
        if (i < stringSize - n) {
            return indexInSeed(seedSize, minimumNToFit(i + 1 - seedSize), i);
        }
        
        return indexInSeed(seedSize, n - 1, n - 1 + reverse((int) (i - (stringSize - n)), n));
    }
    
    private int reverse(int i, int size) {
        return size - i - 1;
    }
    
    @Override
    public String solveString() {
        String seedInputPrefix = "Seed: ";
        String passwordStartInputPrefix = "Password start: ";
        String passwordLengthInputPrefix = "Password length: ";
        
        Scanner reader = getInputFile();
        String seed = reader.nextLine().substring(seedInputPrefix.length());
        long passwordStart = 100000000000000L; 
        passwordStart += Integer.parseInt(reader.nextLine().substring(passwordStartInputPrefix.length()));
        int passwordLength = Integer.parseInt(reader.nextLine().substring(passwordLengthInputPrefix.length()));
        reader.close();
        
        return solve(seed, passwordStart, passwordLength);
    }

    @Override
    public long solve() {
        // Ignored
        return 0;
    }

}
