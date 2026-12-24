package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.math.Pose;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoutePlanner {
    static final double FIELD = 144;
    static final double SAFE = 20;

    static double[][] obstacles = {
            {46, 50, 48.6, 91.4},
            {43.4, 137.7, 50.1, 141.5},
            {0, 43.65, 3.8, 50.35}

    };

    static double distance(double x, double y, double[] o) {
        double dx = Math.max(0, Math.max(o[0] - x, x - o[2]));
        double dy = Math.max(0, Math.max(o[1] - y, y - o[3]));
        return Math.hypot(dx, dy);
    }

    static boolean isFree(Pose a, Pose b) {
        int steps = (int) Math.ceil(a.distance(b) * 2) + 1;
        for (double[] o : obstacles) {
            double fromA = distance(a.x(), a.y(), o);
            double fromB = distance(b.x(), b.y(), o);
            if (fromA == 0 || fromB == 0) return false;
            double needed = Math.max(0.001, Math.min(SAFE, Math.min(fromA, fromB)) - 0.05);
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / steps;
                double x = a.x() + (b.x() - a.x()) * t;
                double y = a.y() + (b.y() - a.y()) * t;
                if (distance(x, y, o) < needed) return false;
            }
        }
        return true;
    }

    static List<Pose> corners(double heading) {
        List<Pose> result = new ArrayList<>();
        for (double[] o : obstacles) {
            for (double cx : new double[]{o[0] - SAFE, o[2] + SAFE}) {
                for (double cy : new double[]{o[1] - SAFE, o[3] + SAFE}) {
                    // Не даём точке выйти за поле
                    double x = Math.max(SAFE, Math.min(FIELD - SAFE, cx));
                    double y = Math.max(SAFE, Math.min(FIELD - SAFE, cy));
                    boolean ok = true;
                    for (double[] other : obstacles) {
                        if (distance(x, y, other) < SAFE) ok = false;
                    }
                    if (ok) result.add(new Pose(x, y, heading));
                }
            }
        }
        return result;
    }

     public static List<Pose> findRoute(Pose start, Pose goal) {
        if (isFree(start, goal)) return new ArrayList<>(Arrays.asList(goal));

        List<Pose> corners = corners(goal.heading());
        List<Pose> best = null;
        double bestLength = Double.MAX_VALUE;

        for (Pose p : corners) {
            if (!isFree(start, p)) continue;
            for (Pose q : corners) {
                double length = start.distance(p) + p.distance(q) + q.distance(goal);
                if (length < bestLength && isFree(p, q) && isFree(q, goal)) {
                    bestLength = length;
                    best = new ArrayList<>();
                    best.add(p);
                    if (p != q) best.add(q);
                    best.add(goal);
                }
            }
        }
        return best;
    }
}
