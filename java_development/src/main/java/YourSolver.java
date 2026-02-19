import com.codenjoy.dojo.client.Solver;
import com.codenjoy.dojo.client.WebSocketRunner;
import com.codenjoy.dojo.services.*;

import java.util.*;

public class YourSolver implements Solver<Board> {

    private Board board;

    public YourSolver(Dice dice) {}

    @Override
    public String get(Board board) {
        this.board = board;

        Point head = board.getHead();
        if (head == null) return Direction.UP.toString();

        Direction move = findBestMove(head);

        if (move != null) return move.toString();

        // fallback – рух за хвостом
        Direction tail = tailChaseMove(head);
        if (tail != null) return tail.toString();

        // останній шанс
        for (Direction dir : Direction.values()) {
            if (isSafeMove(dir)) return dir.toString();
        }

        return Direction.UP.toString();
    }

    // ================= ГОЛОВНА ЛОГІКА =================
    private Direction findBestMove(Point head) {

        List<Point> apples = board.getApples();
        Direction best = null;
        int shortest = Integer.MAX_VALUE;

        for (Point apple : apples) {

            List<Direction> path = bfs(head, apple, false);
            if (path == null || path.isEmpty()) continue;

            if (!isFullPathSafe(path)) continue;

            if (path.size() < shortest) {
                shortest = path.size();
                best = path.get(0);
            }
        }

        return best;
    }

    // ================= ПОВНА ПЕРЕВІРКА ШЛЯХУ =================
    private boolean isFullPathSafe(List<Direction> path) {

        List<Point> simulated = new ArrayList<Point>(board.getSnake());

        for (int i = 0; i < path.size(); i++) {

            Direction dir = path.get(i);
            Point newHead = move(simulated.get(0), dir);

            simulated.add(0, newHead);

            boolean last = (i == path.size() - 1);
            if (!last) {
                simulated.remove(simulated.size() - 1);
            }
        }

        Point newHead = simulated.get(0);
        Point tail = simulated.get(simulated.size() - 1);

        // 1️⃣ Чи є шлях до хвоста
        if (!existsPath(newHead, tail, simulated)) return false;

        // 2️⃣ Чи достатньо простору
        int freeSpace = countFreeSpace(newHead, simulated);
        if (freeSpace < simulated.size()) return false;

        return true;
    }

    // ================= TAIL CHASE =================
    private Direction tailChaseMove(Point head) {

        List<Point> snake = board.getSnake();
        if (snake.size() < 2) return null;

        Point tail = snake.get(snake.size() - 1);
        List<Direction> path = bfs(head, tail, false);

        if (path != null && !path.isEmpty()) {
            Direction candidate = path.get(0);
            if (isSafeMove(candidate)) return candidate;
        }

        return null;
    }

    // ================= BFS =================
    private List<Direction> bfs(Point start, Point target, boolean includeStones) {

        Queue<Point> queue = new LinkedList<Point>();
        Map<Point, Point> parent = new HashMap<Point, Point>();

        Set<Point> blocked = new HashSet<Point>(board.getSnake());
        blocked.remove(start);

        blocked.addAll(board.getWalls());
        if (!includeStones) blocked.addAll(board.getStones());

        queue.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {

            Point cur = queue.poll();

            if (cur.equals(target)) {
                return restorePath(start, target, parent);
            }

            for (Direction dir : Direction.values()) {

                Point next = move(cur, dir);

                if (next == null) continue;
                if (!isInside(next)) continue;
                if (parent.containsKey(next)) continue;
                if (blocked.contains(next)) continue;

                parent.put(next, cur);
                queue.add(next);
            }
        }
        return null;
    }

    private List<Direction> restorePath(Point start, Point end, Map<Point, Point> parent) {

        List<Point> points = new ArrayList<Point>();
        Point cur = end;

        while (cur != null) {
            points.add(cur);
            cur = parent.get(cur);
        }

        Collections.reverse(points);

        List<Direction> path = new ArrayList<Direction>();

        for (int i = 1; i < points.size(); i++) {
            path.add(direction(points.get(i - 1), points.get(i)));
        }

        return path;
    }

    // ================= EXISTS PATH =================
    private boolean existsPath(Point start, Point target, List<Point> snake) {

        Queue<Point> queue = new LinkedList<Point>();
        Set<Point> visited = new HashSet<Point>();

        Set<Point> blocked = new HashSet<Point>(snake);
        blocked.remove(target);

        blocked.addAll(board.getWalls());
        blocked.addAll(board.getStones());

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {

            Point cur = queue.poll();
            if (cur.equals(target)) return true;

            for (Direction dir : Direction.values()) {

                Point next = move(cur, dir);

                if (next == null) continue;
                if (!isInside(next)) continue;
                if (visited.contains(next)) continue;
                if (blocked.contains(next)) continue;

                visited.add(next);
                queue.add(next);
            }
        }
        return false;
    }

    // ================= FLOOD FILL =================
    private int countFreeSpace(Point start, List<Point> snakeSimulated) {

        Queue<Point> queue = new LinkedList<Point>();
        Set<Point> visited = new HashSet<Point>();

        Set<Point> blocked = new HashSet<Point>(snakeSimulated);
        blocked.addAll(board.getWalls());
        blocked.addAll(board.getStones());

        queue.add(start);
        visited.add(start);

        int count = 0;

        while (!queue.isEmpty()) {

            Point cur = queue.poll();
            count++;

            for (Direction dir : Direction.values()) {

                Point next = move(cur, dir);

                if (next == null) continue;
                if (!isInside(next)) continue;
                if (visited.contains(next)) continue;
                if (blocked.contains(next)) continue;

                visited.add(next);
                queue.add(next);
            }
        }
        return count;
    }

    private boolean isSafeMove(Direction dir) {

        Point newHead = move(board.getHead(), dir);
        if (newHead == null) return false;

        List<Point> snake = board.getSnake();

        if (snake.size() > 1 && newHead.equals(snake.get(1))) return false;
        if (!isInside(newHead)) return false;
        if (board.getWalls().contains(newHead)) return false;
        if (board.getSnake().contains(newHead)) return false;
        if (board.getStones().contains(newHead)) return false;

        return true;
    }

    private Point move(Point p, Direction d) {
        switch (d) {
            case UP: return new PointImpl(p.getX(), p.getY() + 1);
            case DOWN: return new PointImpl(p.getX(), p.getY() - 1);
            case LEFT: return new PointImpl(p.getX() - 1, p.getY());
            case RIGHT: return new PointImpl(p.getX() + 1, p.getY());
        }
        return null;
    }

    private Direction direction(Point a, Point b) {
        if (b.getX() == a.getX() && b.getY() == a.getY() + 1) return Direction.UP;
        if (b.getX() == a.getX() && b.getY() == a.getY() - 1) return Direction.DOWN;
        if (b.getX() == a.getX() - 1 && b.getY() == a.getY()) return Direction.LEFT;
        return Direction.RIGHT;
    }

    private boolean isInside(Point p) {
        return p.getX() >= 0 && p.getY() >= 0 &&
                p.getX() < board.size() && p.getY() < board.size();
    }

    public static void main(String[] args) {
        WebSocketRunner.runClient(
                "http://165.227.157.4/codenjoy-contest/board/player/a35en0xanrlfa9jy9l3g?code=3492879564162889401",
                new YourSolver(new RandomDice()),
                new Board()
        );
    }
}
