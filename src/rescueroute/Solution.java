package rescueroute;

import java.util.*;

public class Solution {

    public static List<int[]> findPath(
            String[][] map, int sr, int sc, int tr, int tc) {

        int rows = map.length;
        int cols = map[0].length;

        int[][] dist = new int[rows][cols];
        int[][][] prev = new int[rows][cols][2];

        for (int[] row : dist)
            Arrays.fill(row, Integer.MAX_VALUE);

        PriorityQueue<int[]> pq = new PriorityQueue<>(
                Comparator.comparingInt(a -> a[2]));

        dist[sr][sc] = 0;
        pq.add(new int[]{sr, sc, 0});

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!pq.isEmpty()) {

            int[] current = pq.poll();

            int r = current[0];
            int c = current[1];
            int cost = current[2];

            if (cost != dist[r][c]) continue;
            if (r == tr && c == tc) break;

            for (int i = 0; i < 4; i++) {

                int nr = r + dr[i];
                int nc = c + dc[i];

                if (nr < 0 || nr >= rows ||
                    nc < 0 || nc >= cols ||
                    map[nr][nc].equals("0"))
                    continue;

                int weight = map[nr][nc].equals("2") ? 3 : 1;

                if (cost + weight < dist[nr][nc]) {

                    dist[nr][nc] = cost + weight;
                    prev[nr][nc] = new int[]{r, c};

                    pq.add(new int[]{
                        nr, nc, dist[nr][nc]
                    });
                }
            }
        }

        List<int[]> path = new ArrayList<>();

        if (dist[tr][tc] == Integer.MAX_VALUE)
            return path;

        int r = tr, c = tc;

        while (r != sr || c != sc) {

            path.add(new int[]{r, c});

            int[] p = prev[r][c];
            r = p[0];
            c = p[1];
        }

        Collections.reverse(path);

        return path;
    }

    public static int pathCost(String[][] map, List<int[]> path) {

        int cost = 0;

        for (int[] p : path)
            cost += map[p[0]][p[1]].equals("2") ? 3 : 1;

        return cost;
    }
}