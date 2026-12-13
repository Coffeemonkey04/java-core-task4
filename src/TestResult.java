import java.util.*;
import java.util.stream.Collectors;

public record TestResult(String name, Status status, long durationMs) {

    public static void printSummary(List<TestResult> run) {
        Map<Status, List<String>> map = run.stream()
                .collect(Collectors.groupingBy(TestResult::status, Collectors.mapping(TestResult::name, Collectors.toList())));

        List<String> top3LongestTests = run.stream()
                .sorted(Comparator.comparingLong(TestResult::durationMs).reversed())
                .limit(3)
                .map(TestResult::name)
                .toList();

        double averageDuration = run.stream()
                .filter(s -> s.status() == Status.PASSED)
                .collect(Collectors.averagingLong(TestResult::durationMs));

        System.out.println("=== Сводка прогона ===");
        Arrays.stream(Status.values())
                .forEach(status -> {
                    List<String> names = map.getOrDefault(status, List.of());
                    String str = String.join(", ", names);
                    System.out.printf("%s (%d): %s%n", status, names.size(), str);
                });
        System.out.println("Топ-3 долгих: " + String.join(", ", top3LongestTests));
        System.out.printf(Locale.US,"Среднее время прошедших: %.1f ms%n", averageDuration);

    }

    public static void main(String[] args) {
        List<TestResult> run = List.of(
                new TestResult("LoginTest",        Status.PASSED, 120),
                new TestResult("CreateTaskTest",   Status.PASSED, 940),
                new TestResult("UpdateStatusTest", Status.FAILED, 2100),
                new TestResult("CommentTest",      Status.PASSED, 380),
                new TestResult("DeleteTaskTest",   Status.FAILED, 760),
                new TestResult("StatsTest",        Status.SKIPPED, 0),
                new TestResult("LogoutTest",       Status.PASSED, 90)
        );

        printSummary(run);

    }
}
