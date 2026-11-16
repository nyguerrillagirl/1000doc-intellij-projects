package collection;

import java.util.*;

record Course(String name, int hours) {}

public class SortDemo {

    public static void main(String[] args) {
        List<Course> courses =  new ArrayList<>(
                List.of(
                        new Course("Java", 120),
                        new Course("SQL", 40),
                        new Course("Spring Boot", 80)
                )
        );

        courses.sort(Comparator.comparingInt(Course::hours));
        System.out.println(courses);    // sorted by hours ascending

        courses.sort(Comparator.comparing(Course::name).reversed());
        System.out.println(courses);    // by name, Z to A
    }
}
