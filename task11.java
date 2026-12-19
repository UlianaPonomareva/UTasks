import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class task11 {

    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(?<![\\p{L}\\d])\\d{2}\\.\\d{2}\\.\\d{4}(?![\\p{L}\\d])"
            + "|(?<![\\p{L}\\d])\\d{1,2}\\s+"
            + "(?:января|февраля|марта|апреля|мая|июня|июля|"
            + "августа|сентября|октября|ноября|декабря)"
            + "(?:\\s+\\d{4})?(?![\\p{L}\\d])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    public static List<String> findDates(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return result;
        }
        Matcher m = DATE_PATTERN.matcher(text);
        while (m.find()) {
            result.add(m.group());
        }
        return result;
    }

    // самостоятельный ввод
    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите текст (даты будут найдены и выведены).");
        System.out.println("Пустая строка или слово 'exit' — завершить ввод.");
        System.out.println();

        while (true) {
            System.out.print("Текст: ");
            String line = scanner.nextLine();

            if (line.isEmpty() || line.equalsIgnoreCase("exit")) {
                System.out.println("Ввод завершён.");
                break;
            }

            List<String> dates = findDates(line);
            if (dates.isEmpty()) {
                System.out.println("Дат не найдено.");
            } else {
                System.out.println("Найдено дат: " + dates.size());
                for (int i = 0; i < dates.size(); i++) {
                    System.out.println("  " + (i + 1) + ") " + dates.get(i));
                }
            }
            System.out.println();
        }
    }

    // тесты 

    private static void test(String name, String input, List<String> expected) {
        List<String> actual = findDates(input);
        boolean ok = actual.equals(expected);
        System.out.println((ok ? "PASS" : "FAIL") + "  " + name);
        System.out.println(" вход: \"" + input + "\"");
        System.out.println(" ожидалось: " + expected);
        if (!ok) {
            System.out.println(" получено : " + actual);
        }
    }

    public static void main(String[] args) {
        // сначала прогоняем автотесты
        test("Т1: типичная числовая дата",
                "Встреча назначена на 20.12.2017 в офисе.",
                List.of("20.12.2017"));

        test("Т2: месяц с годом",
                "Октябрьская революция произошла 7 ноября 1917 года.",
                List.of("7 ноября 1917"));

        test("Т3: месяц без года, разный регистр",
                "8 Марта и 23 февраля — праздники.",
                List.of("8 Марта", "23 февраля"));

        test("Т4: ВЕРХНИЙ РЕГИСТР и регистронезависимость",
                "Мы встретимся 23 ФЕВРАЛЯ 2020.",
                List.of("23 ФЕВРАЛЯ 2020"));

        test("Т5: месяц без пробела склеен с числом (ложное срабатывание исключено)",
                "Он записал января2021 в отчёте, а потом стёр 5января.",
                List.of());

        test("Т6: цифры слева и справа от числовой даты (нет слипаний)",
                "Код в120.12.2017 и хвост 20.12.20175 — это не даты.",
                List.of());

        test("Т7: несколько дат разных типов в одном тексте",
                "01.01.2000, 9 мая и 31 декабря 1999 — три даты.",
                List.of("01.01.2000", "9 мая", "31 декабря 1999"));

        test("Т8: пустая строка",
                "",
                List.of());

        test("Т9: дата вплотную к знакам препинания",
                "Праздник 8 Марта, а также 01.01.2000!",
                List.of("8 Марта", "01.01.2000"));

        test("Т10: 'псевдодата' по определению задачи (только цифры)",
                "Значение 99.99.9999 не похоже на реальную дату.",
                List.of("99.99.9999"));

        System.out.println();

        runInteractive();
    }
}