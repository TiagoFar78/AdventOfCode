package year2026;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import main.Challenge;

public class Day01Part2 extends Challenge {
    
    private long solve(List<Integer> ids) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int id : ids) {
            if (!count.containsKey(id)) {
                count.put(id, 0);
            }
            count.put(id, count.get(id) + 1);
        }
        
        int[][] threeMostCommon = new int[3][2];
        for (int[] entry : threeMostCommon) {
            Arrays.fill(entry, Integer.MAX_VALUE);
        }
        
        for (Entry<Integer, Integer> entry : count.entrySet()) {
            int k = entry.getKey();
            int v = entry.getValue();
            for (int i = 0; i < 3; i++) {
                if (v < threeMostCommon[i][0]) {
                    int[] temp = Arrays.copyOf(threeMostCommon[i], 2);
                    threeMostCommon[i][0] = v;
                    threeMostCommon[i][1] = k;
                    
                    k = temp[1];
                    v = temp[0];
                }
            }
        }
        
        return threeMostCommon[0][1] * threeMostCommon[1][1] * threeMostCommon[2][1];
    }
    
    @Override
    public long solve() {
        List<Integer> ids = new ArrayList<>();
        
        Pattern pattern = Pattern.compile("(\\d+)");
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            Matcher matcher = pattern.matcher(reader.nextLine());
            matcher.find();
            ids.add(Integer.parseInt(matcher.group(1)));
        }
        reader.close();
        
        return solve(ids);
    }

}
