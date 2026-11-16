package collection;

import java.util.*;

public class FrameworkTour {

    public static void main(String[] args) {

        List<String> tasks = new ArrayList<>(
                List.of("build", "test", "build", "deploy"));
        System.out.println("List keeps duplicated: " + tasks);

        Set<String> unique = new HashSet<>(tasks);
        System.out.println("Set removed one: " + unique);

        Set<String> sorted = new TreeSet<>(tasks);
        System.out.println("TreeSet sorts: " + sorted);

        Deque<String> stack = new ArrayDeque<>();
        stack.push("first");
        stack.push("second");
        System.out.println("Stack pops: " + stack.pop()); // second

        Map<String, Integer> freq = new HashMap<>();
        for (String t : tasks) {
            freq.merge(t, 1, Integer::sum); // count occurrences
        }
        System.out.println("Word counts: " + freq);
    }
}
