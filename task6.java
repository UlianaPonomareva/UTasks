import java.util.Scanner;

public class task6 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);     //по условию R=1

        System.out.print("Введите x (,где |x| < 1): ");
        double x = scanner.nextDouble();

        System.out.print("Введите количество слагаемых n: ");
        int n = scanner.nextInt();

        System.out.print("Введите точность e: ");
        double e = scanner.nextDouble();

        if (Math.abs(x) >= 1) { //проверка диапазона
            System.out.println("Ошибка! не выполняется условие: |x| < 1.");
            return;
        }

        // Переменные для сумм
        double sumN = 0;       // 1) Сумма n слагаемых
        double sumE = 0;       // 2) Сумма слагаемых > e
        double sumE10 = 0;     // 3) Сумма слагаемых > e/10

        // Переменная для текущего члена ряда (a_n). Начинаем с a_0 = x
        double a = x; 

        // Флаги для остановки суммирования (т.к. члены убывают по модулю и ряд бесконечен и бесконечность сложить нельзя)
        boolean stopE = false;
        boolean stopE10 = false;

        for (int i = 0; i < n; i++) {

            sumN += a;  //сумма слогаемых n (1)

            if (!stopE) {   //Сумма тех, которые по модулю больше (2)
                if (Math.abs(a) > e) {
                    sumE += a;
                } else {
                    stopE = true;
                }
            }

            //Сумма тех, которые по модулю больше e/10 (3)
            if (!stopE10) {
                if (Math.abs(a) > e / 10.0) {
                    sumE10 += a;
                } else {
                    stopE10 = true;
                }
            }

            if (i == n - 1) { //последний шаг (номер)
                break; 
            }

            //формула: a_n = a_{n-1} * (- (2n-1)^2 * x^2) / (2n * (2n+1))
            
            int shag = i + 1;
            
            double A = -Math.pow(2 * shag - 1, 2) * x * x;
            double B = (2.0 * shag) * (2 * shag + 1);
            
            a = a * (A / B);
        }

        //формула: ln(x + sqrt(x^2 + 1))
        double mathValue = Math.log(x + Math.sqrt(x * x + 1));

        System.out.printf("1) Сумма %d слагаемых: %.3f\n", n, sumN);
        System.out.printf("2) Сумма слагаемых > e (%.3f): %.3f\n", e, sumE);
        System.out.printf("3) Сумма слагаемых > e/10 (%.3f): %.3f\n", e/10.0, sumE10);
        System.out.printf("4) Значение функции (Math): %.3f\n", mathValue);
    }
}


