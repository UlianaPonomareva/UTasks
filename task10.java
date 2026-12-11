import java.util.ArrayList;
import java.util.Scanner;

public class task10 {

    public static class Rect {
        public int x1, y1, x2, y2;

        public Rect(int a, int b, int c, int d) {
            if (a <= c) { x1 = a; x2 = c; } else { x1 = c; x2 = a; }
            if (b <= d) { y1 = b; y2 = d; } else { y1 = d; y2 = b; }
        }

        public static Rect parseRectFromLine(String line) throws Exception {
            if (line == null || line.trim().isEmpty()) {
                throw new Exception("Пустая строка");
            }
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 4) {
                throw new Exception("Нужно ровно 4 числа: x1 y1 x2 y2");
            }
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            int c = Integer.parseInt(parts[2]);
            int d = Integer.parseInt(parts[3]);
            return new Rect(a, b, c, d);
        }
    }

    public static long perimeter(Rect r) {
        return 2L * ((long)(r.x2 - r.x1) + (long)(r.y2 - r.y1));
    }

    public static boolean contains(Rect box, Rect rect) {
        return box.x1 <= rect.x1 && rect.x2 <= box.x2
                && box.y1 <= rect.y1 && rect.y2 <= box.y2;
    }

    public static int countContainers(ArrayList<Rect> rects, int self) {
        int cnt = 0;
        Rect r = rects.get(self);
        for (int i = 0; i < rects.size(); i++) {
            if (i == self) continue;
            if (contains(rects.get(i), r)) cnt++;
        }
        return cnt;
    }

    // найти индекс лучшего прямоугольника
    public static int solve(ArrayList<Rect> rects) {
        if (rects.isEmpty()) return -1;

        int best = 0;
        int bestCnt = countContainers(rects, 0);

        for (int i = 1; i < rects.size(); i++) {
            int cnt = countContainers(rects, i);
            if (cnt > bestCnt) {
                best = i;
                bestCnt = cnt;
            } else if (cnt == bestCnt && perimeter(rects.get(i)) < perimeter(rects.get(best))) {
                best = i;
            }
        }
        return best;
    }

    public static String answerText(ArrayList<Rect> rects, int index) {
        if (index < 0) return "Прямоугольников нет";
        Rect r = rects.get(index);
        return "Ответ: прямоугольник №" + (index + 1)
                + " (" + r.x1 + " " + r.y1 + " " + r.x2 + " " + r.y2 + ")"
                + ", периметр = " + perimeter(r)
                + ", вложен в " + countContainers(rects, index) + " прямоуг.";
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Rect> rects = new ArrayList<>();

        System.out.print("Сколько прямоугольников нужно ввести? ");
        int n;
        try {
            n = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: нужно целое число.");
            return;
        }

        for (int i = 0; i < n; i++) {
            while (true) {
                System.out.printf("Прямоугольник #%d: введите x1 y1 x2 y2 (через пробел): ", i + 1);
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("Строка пустая. Попробуйте ещё раз.");
                    continue;
                }
                try {
                    Rect r = Rect.parseRectFromLine(line);
                    rects.add(r);
                    break; // ввод успешен, переходим к следующему
                } catch (Exception e) {
                    System.out.println("Ошибка: " + e.getMessage() + ". Введите ровно 4 целых числа.");
                }
            }
        }

        // вывод
        if (rects.isEmpty()) {
            System.out.println("Нет прямоугольников для обработки.");
            return;
        }

        int ansIndex = solve(rects);
        System.out.println(answerText(rects, ansIndex));

        // выведем все прямоугольники с их периметрами и числом вмещающих
        System.out.println("\nВсе прямоугольники:");
        for (int i = 0; i < rects.size(); i++) {
            Rect r = rects.get(i);
            long p = perimeter(r);
            int containers = countContainers(rects, i);
            String marker = (i == ansIndex) ? " <-- ОТВЕТ" : "";
            System.out.printf("#%d: (%d %d %d %d), периметр = %d, вложен в %d прямоуг.%s%n",
                    i + 1, r.x1, r.y1, r.x2, r.y2, p, containers, marker);
        }

        sc.close();
    }
}