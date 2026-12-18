import java.util.Scanner;

public class task7 {
    static int solution(int[] arr) {
        if (arr.length == 0) {
            return 0;
        }

        int maxLen = 1;   // самый длинный подряд, который мы нашли (минимум 1 элемент)
        int curLen = 1;   // текущая длина цепочки одинаковых элементов

        for (int i = 1; i < arr.length; i++) {
            if (arr[i] == arr[i - 1]) {
                // элемент такой же как предыдущий - цепочка продолжается
                curLen = curLen + 1;
            } else {
                // элемент другой - цепочка прервалась, начинаем заново
                curLen = 1;
            }

            if (curLen > maxLen) {
                maxLen = curLen;
            }
        }

        return maxLen;
    }

    static int[] inputArray() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Введите количество элементов массива: ");
        int n = sc.nextInt();

        if (n < 0) {
            n = 0;
        }

        int[] arr = new int[n];

        if (n > 0) {
            System.out.println("Введите " + n + " элементов:");
            for (int i = 0; i < n; i++) {
                arr[i] = sc.nextInt();
            }
        }

        return arr;
    }

    static void printArray(int[] arr) {
        if (arr.length == 0) {
            System.out.print("(пустой массив)");
        }
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println("ТЕСТЫ:");

        // 1) пустой массив
        int[] t1 = {};

        // 2) один элемент
        int[] t2 = {7};

        // 3) все элементы разные
        int[] t3 = {1, 2, 3, 4};

        // 4) все элементы одинаковые
        int[] t4 = {5, 5, 5, 5};

        // 5) обычный случай, цепочка в середине
        int[] t5 = {1, 1, 2, 2, 2, 3};

        // 6) самая длинная цепочка в конце
        int[] t6 = {1, 2, 2, 3, 3, 3};

        // 7) самая длинная цепочка в начале
        int[] t7 = {1, 1, 1, 2, 2};

        // 8) отрицательные числа
        int[] t8 = {-1, -1, -5, 0, 0};

        // 9) две цепочки одинаковой длины (берём первую встретившуюся)
        int[] t9 = {9, 9, 1, 1, 1, 9, 9, 9};

        // 10) цепочки разделены одним элементом
        int[] t10 = {0, 0, 0, 1, 0, 0};

        // 11) очень большие числа
        int[] t11 = {2000000000, 2000000000, -2000000000};

        // 12) цепочка из двух через один всю дорогу
        int[] t12 = {3, 3, 1, 3, 3, 1, 3, 3};

        // складываем тесты в массив массивов, чтобы не копировать код 12 раз
        int[][] tests = {t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12};

        for (int i = 0; i < tests.length; i++) {
            System.out.print("Тест " + (i + 1) + ": вход = ");
            printArray(tests[i]);
            int res = solution(tests[i]);
            System.out.println("         результат = " + res);
            System.out.println();
        }

        // свой тест
        System.out.println("Свой массив");
        int[] userArr = inputArray();
        System.out.print("Ваш массив: ");
        printArray(userArr);
        System.out.println("Максимальное количество подряд идущих одинаковых элементов: " + solution(userArr));
    }
}