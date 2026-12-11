import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class task9 {

    public static List<List<Integer>> selectionCount(List<Integer> weights, int sumWeight) {
        List<List<Integer>> result = new ArrayList<>();

        int n = weights.size();

        for (int mask = 0; mask < (1 << n); mask++) {
            int currentWeight = 0;
            List<Integer> combination = new ArrayList<>();

            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    currentWeight += weights.get(i);
                    combination.add(weights.get(i));
                }
            }

            if (currentWeight == sumWeight) {
                result.add(combination);
            }
        }

        return result;
    }
        public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Сколько гирь: ");
        int n = scanner.nextInt();

        if (n > 10) {
            System.out.println("Ошибка: больше 10 гирь нельзя");
            return;
        }

        List<Integer> weights = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            System.out.print("Вес гири №" + (i + 1) + ": ");
             int w = scanner.nextInt();

      // проверяем, что такой вес еще не вводили
            while (weights.contains(w)) {
                System.out.print("Такая гиря уже есть! Введите другой вес: ");
                w = scanner.nextInt();
            }

            weights.add(w);
        }

        System.out.print("Какой вес нужно набрать: ");
        int sumWeight = scanner.nextInt();

        List<List<Integer>> answer = selectionCount(weights, sumWeight);

        if (answer.isEmpty()) {
            System.out.println("Такой вес набрать нельзя");
        } else {
            System.out.println("Все способы набрать вес " + sumWeight + ":");
            for (List<Integer> variant : answer) {
                System.out.println(variant);
                
            }
        }
    }
}