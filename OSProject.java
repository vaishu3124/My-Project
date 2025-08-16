import java.util.*;

class Process {
    int pid;
    int arrival_time;
    int total_time;
    int io1;
    int compute;
    int io2;
    int compute_ready_time;
    int compute_duration;
    int finished;
    int end_time;
}

public class OSProject {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n, a, b, c;
        System.out.print("Enter number of processes: ");
        n = sc.nextInt();

        Process[] p = new Process[n];
        int[] total_times = new int[n];
        int[] arrivals = new int[n];

        for (int i = 0; i < n; i++) {
            System.out.printf("Enter arrival time for P[%d]: ", i + 1);
            arrivals[i] = sc.nextInt();
        }

        for (int i = 0; i < n; i++) {
            System.out.printf("Enter total execution time for P[%d]: ", i + 1);
            total_times[i] = sc.nextInt();
        }

        System.out.print("Enter first execution time percentage doing I/O: ");
        a = sc.nextInt();
        System.out.print("Enter percentage of time doing computation: ");
        b = sc.nextInt();
        System.out.print("Enter last execution time percentage doing I/O again: ");
        c = sc.nextInt();

        if (a + b + c != 100) {
            System.out.println("Error: Percentages must add up to 100.");
            sc.close();
            System.exit(1);
        }

        for (int i = 0; i < n; i++) {
            p[i] = new Process();
            p[i].pid = i + 1;
            p[i].arrival_time = arrivals[i];
            p[i].total_time = total_times[i];
            p[i].io1 = (a * total_times[i]) / 100;
            p[i].compute = (b * total_times[i]) / 100;
            p[i].io2 = (c * total_times[i]) / 100;
            p[i].compute_ready_time = p[i].arrival_time + p[i].io1;
            p[i].compute_duration = p[i].compute;
            p[i].finished = 0;
            p[i].end_time = 0;
        }

        System.out.println();
        System.out.println("Process Timing Breakdown:");
        System.out.println("PID | Arrival | Total | Initial I/O | Compute | Final I/O");
        System.out.println("----+---------+-------+-------------+---------+-----------");
        for (int i = 0; i < n; i++) {
            System.out.printf("P%d  | %7d | %5d | %11d | %7d | %9d%n",
                    p[i].pid, p[i].arrival_time, p[i].total_time,
                    p[i].io1, p[i].compute, p[i].io2);
        }

        System.out.println();
        System.out.println("Gantt Chart (SRTF - Compute Phases Only):");

        int time = 0, cpu_busy = 0, completed = 0;
        int current = -1;

        while (completed < n) {
            int selected = -1;
            int min_remaining = Integer.MAX_VALUE;

            for (int i = 0; i < n; i++) {
                if (p[i].finished == 0 &&
                    time >= p[i].compute_ready_time &&
                    p[i].compute_duration > 0 &&
                    p[i].compute_duration < min_remaining) {
                    min_remaining = p[i].compute_duration;
                    selected = i;
                }
            }

            if (selected == -1) {
                time++;
                continue;
            }

            if (current != selected) {
                System.out.printf("Time %2d: P%d starts/resumes%n", time, p[selected].pid);
                current = selected;
            }

            p[selected].compute_duration--;
            cpu_busy++;
            time++;

            if (p[selected].compute_duration == 0) {
                p[selected].finished = 1;
                p[selected].end_time = time + p[selected].io2;
                System.out.printf("Time %2d: P%d finishes compute%n", time, p[selected].pid);
                completed++;
                current = -1;
            }
        }

        int max_end_time = 0;
        for (int i = 0; i < n; i++) {
            if (p[i].end_time > max_end_time) {
                max_end_time = p[i].end_time;
            }
        }

        int total_time = max_end_time;
        int cpu_idle = total_time - cpu_busy;
        float cpu_idle_percent = (cpu_idle * 100.0f) / total_time;

        System.out.println();
        System.out.printf("CPU Busy Time     : %d units%n", cpu_busy);
        System.out.printf("Total Time        : %d units%n", total_time);
        System.out.printf("CPU Idle Time     : %d units%n", cpu_idle);
        System.out.printf("CPU Idle Percent  : %.2f%%%n", cpu_idle_percent);
    }
}
