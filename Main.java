import java.io.*;
import java.util.*;
import java.net.*;
import java.util.regex.*;

//МОДЕЛІ ТА ІНТЕРФЕЙСИ (Task 2)

interface Drawable extends Serializable {
    void draw();
}

abstract class Shape implements Drawable {
    protected String shapeColor;

    public Shape(String shapeColor) {
        this.shapeColor = shapeColor;
    }

    public abstract double calcArea();

    @Override
    public String toString() {
        return "Shape color: " + shapeColor;
    }
}

class Rectangle extends Shape {
    private double width, height;

    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return width * height;
    }

    @Override
    public void draw() {
        System.out.println("Drawing a Rectangle");
    }

    @Override
    public String toString() {
        return "Rectangle [color=" + shapeColor +
                ", width=" + width +
                ", height=" + height +
                ", area=" + calcArea() + "]";
    }
}

class Triangle extends Shape {
    private double base, height;

    public Triangle(String color, double base, double height) {
        super(color);
        this.base = base;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return 0.5 * base * height;
    }

    @Override
    public void draw() {
        System.out.println("Drawing a Triangle");
    }

    @Override
    public String toString() {
        return "Triangle [color=" + shapeColor +
                ", base=" + base +
                ", height=" + height +
                ", area=" + calcArea() + "]";
    }
}

class Circle extends Shape {
    private double radius;

    public Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }

    @Override
    public double calcArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public void draw() {
        System.out.println("Drawing a Circle");
    }

    @Override
    public String toString() {
        return "Circle [color=" + shapeColor +
                ", radius=" + radius +
                ", area=" + calcArea() + "]";
    }
}

//КОНТРОЛЕР ФІГУР (Task 2)

class ShapeController {

    public static void displayAll(Shape[] shapes) {
        for (Shape s : shapes) {
            System.out.println(s);
        }
    }

    public static double totalArea(Shape[] shapes) {
        double total = 0;
        for (Shape s : shapes) {
            total += s.calcArea();
        }
        return total;
    }

    public static double totalAreaByType(Shape[] shapes, Class<?> type) {
        double total = 0;
        for (Shape s : shapes) {
            if (s.getClass() == type) {
                total += s.calcArea();
            }
        }
        return total;
    }

    public static void sortByArea(Shape[] shapes) {
        Arrays.sort(shapes, Comparator.comparingDouble(Shape::calcArea));
    }

    public static void sortByColor(Shape[] shapes) {
        Arrays.sort(shapes, Comparator.comparing(s -> s.shapeColor));
    }

    public static void searchByColor(Shape[] shapes, String color) {
        boolean found = false;
        for (Shape s : shapes) {
            if (s.shapeColor.equalsIgnoreCase(color)) {
                System.out.println(s);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Фігур з кольором " + color + " не знайдено.");
        }
    }
}

//КЛАС ДЛЯ РОБОТИ З ФАЙЛАМИ (Task 2 + Вимоги 1–4)

class ShapeFileManager {

    public static void saveShapes(Shape[] shapes, String filePath) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(shapes); // серіалізація за замовчуванням
            System.out.println("Набір фігур збережено у файл: " + filePath);
        } catch (IOException e) {
            System.out.println("Помилка збереження у файл: " + e.getMessage());
        }
    }

    public static Shape[] loadShapes(String filePath) {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(filePath))) {
            Object obj = ois.readObject();
            if (obj instanceof Shape[]) {
                System.out.println("Набір фігур завантажено з файлу: " + filePath);
                return (Shape[]) obj;
            } else {
                System.out.println("Невірний формат файлу.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("Файл не знайдено: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Клас не знайдено: " + e.getMessage());
        }
        return null;
    }
}

//VIEW (Task 2)

class ShapeView {
    public static void showMessage(String msg) {
        System.out.println(msg);
    }
}

//ФІЛЬТРИ ДЛЯ ШИФРУВАННЯ/ДЕШИФРУВАННЯ (Task 3)

class EncryptWriter extends FilterWriter {
    private final int keyCode;

    protected EncryptWriter(Writer out, char key) {
        super(out);
        this.keyCode = (int) key;
    }

    @Override
    public void write(int c) throws IOException {
        super.write(c + keyCode);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            cbuf[i] = (char) (cbuf[i] + keyCode);
        }
        super.write(cbuf, off, len);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        char[] buf = str.substring(off, off + len).toCharArray();
        for (int i = 0; i < buf.length; i++) {
            buf[i] = (char) (buf[i] + keyCode);
        }
        super.write(buf, 0, buf.length);
    }
}

class DecryptReader extends FilterReader {
    private final int keyCode;

    protected DecryptReader(Reader in, char key) {
        super(in);
        this.keyCode = (int) key;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        if (c == -1) return -1;
        return c - keyCode;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int read = super.read(cbuf, off, len);
        if (read == -1) return -1;
        for (int i = off; i < off + read; i++) {
            cbuf[i] = (char) (cbuf[i] - keyCode);
        }
        return read;
    }
}

//ГОЛОВНИЙ КЛАС З МЕНЮ ДЛЯ ВСІХ 4 ЗАВДАНЬ

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt(scanner, "Ваш вибір: ");

            switch (choice) {
                case 1:
                    runMaxWordsInLine(scanner);       // Task 1
                    break;
                case 2:
                    runShapesApp(scanner);            // Task 2
                    break;
                case 3:
                    runEncryptDecrypt(scanner);       // Task 3
                    break;
                case 4:
                    runHtmlTagFrequency(scanner);     // Task 4
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Невірний вибір. Спробуйте ще раз.");
            }
        }

        System.out.println("Програма завершена.");
    }

    //ГОЛОВНЕ МЕНЮ

    private static void printMainMenu() {
        System.out.println("\n=== ГОЛОВНЕ МЕНЮ ===");
        System.out.println("1 - Рядок з максимальною кількістю слів у файлі (Task 1)");
        System.out.println("2 - Робота з фігурами та файлами (Task 2)");
        System.out.println("3 - Шифрування / дешифрування текстового файлу (Task 3)");
        System.out.println("4 - Підрахунок частоти HTML-тегів за URL (Task 4)");
        System.out.println("0 - Вихід");
    }

    //Task 1: Рядок з максимальною кількістю слів

    private static void runMaxWordsInLine(Scanner scanner) {
        System.out.println("\n=== Task 1: Рядок з максимальною кількістю слів ===");
        System.out.println("Введіть шлях до файлу:");
        String path = scanner.nextLine();

        String maxLine = null;
        int maxWords = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                String[] words = trimmed.split("\\s+");
                if (words.length > maxWords) {
                    maxWords = words.length;
                    maxLine = line;
                }
            }

            if (maxLine != null) {
                System.out.println("Рядок з максимальною кількістю слів (" + maxWords + "):");
                System.out.println(maxLine);
            } else {
                System.out.println("Файл порожній або не містить слів.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("Файл не знайдено: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }
    }

    //Task 2: Simple OOP + файли (у вигляді підменю)

    private static void runShapesApp(Scanner scanner) {
        System.out.println("\n=== Task 2: Робота з фігурами ===");

        Shape[] shapes = {
                new Rectangle("Red", 4, 5),
                new Rectangle("Blue", 3, 7),
                new Circle("Green", 2.5),
                new Circle("Red", 1.5),
                new Triangle("Yellow", 4, 6),
                new Triangle("Blue", 3, 5),
                new Rectangle("Green", 2, 9),
                new Circle("Blue", 4),
                new Triangle("Red", 5, 2),
                new Rectangle("Yellow", 6, 3)
        };

        boolean running = true;
        while (running) {
            printShapesMenu();
            int choice = readInt(scanner, "Ваш вибір: ");

            switch (choice) {
                case 1:
                    ShapeView.showMessage("=== Усі фігури ===");
                    ShapeController.displayAll(shapes);
                    break;
                case 2:
                    ShapeView.showMessage(
                            "Загальна площа всіх фігур: " + ShapeController.totalArea(shapes));
                    ShapeView.showMessage(
                            "Площа прямокутників: " +
                                    ShapeController.totalAreaByType(shapes, Rectangle.class));
                    ShapeView.showMessage(
                            "Площа кіл: " +
                                    ShapeController.totalAreaByType(shapes, Circle.class));
                    ShapeView.showMessage(
                            "Площа трикутників: " +
                                    ShapeController.totalAreaByType(shapes, Triangle.class));
                    break;
                case 3:
                    ShapeController.sortByArea(shapes);
                    ShapeView.showMessage("=== Відсортовано за площею ===");
                    ShapeController.displayAll(shapes);
                    break;
                case 4:
                    ShapeController.sortByColor(shapes);
                    ShapeView.showMessage("=== Відсортовано за кольором ===");
                    ShapeController.displayAll(shapes);
                    break;
                case 5:
                    System.out.println("Введіть шлях та ім’я файлу для збереження:");
                    String savePath = scanner.nextLine();
                    ShapeFileManager.saveShapes(shapes, savePath);
                    break;
                case 6:
                    System.out.println("Введіть шлях та ім’я файлу для читання:");
                    String loadPath = scanner.nextLine();
                    Shape[] loaded = ShapeFileManager.loadShapes(loadPath);
                    if (loaded != null) {
                        shapes = loaded;
                    }
                    break;
                case 7:
                    System.out.println("Введіть колір для пошуку:");
                    String color = scanner.nextLine();
                    ShapeController.searchByColor(shapes, color);
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Невірний вибір. Спробуйте ще раз.");
            }
        }
    }

    private static void printShapesMenu() {
        System.out.println("\n=== МЕНЮ ФІГУР (Task 2) ===");
        System.out.println("1 - Показати всі фігури");
        System.out.println("2 - Показати сумарні площі");
        System.out.println("3 - Сортувати за площею");
        System.out.println("4 - Сортувати за кольором");
        System.out.println("5 - Зберегти набір фігур у файл");
        System.out.println("6 - Завантажити набір фігур з файлу");
        System.out.println("7 - Пошук фігур за кольором (введення з клавіатури)");
        System.out.println("0 - Повернутися в головне меню");
    }

    //Task 3: Шифрування/дешифрування

    private static void runEncryptDecrypt(Scanner scanner) {
        System.out.println("\n=== Task 3: Шифрування / дешифрування ===");
        System.out.println("1 - Шифрування");
        System.out.println("2 - Дешифрування");
        int mode = readInt(scanner, "Ваш вибір: ");

        System.out.println("Введіть шлях вхідного файлу:");
        String inPath = scanner.nextLine();

        System.out.println("Введіть шлях вихідного файлу:");
        String outPath = scanner.nextLine();

        System.out.println("Введіть ключовий символ (перший символ рядка буде використано):");
        String keyStr = scanner.nextLine();
        if (keyStr.isEmpty()) {
            System.out.println("Порожній ключ. Буде використано символ 'a'.");
            keyStr = "a";
        }
        char key = keyStr.charAt(0);

        if (mode == 1) {
            encryptFile(inPath, outPath, key);
        } else if (mode == 2) {
            decryptFile(inPath, outPath, key);
        } else {
            System.out.println("Невірний режим.");
        }
    }

// a) метод шифрування
private static void encryptFile(String inputPath, String outputPath, char key) {
    try (FileInputStream fis = new FileInputStream(inputPath);
         FileOutputStream fos = new FileOutputStream(outputPath)) {

        int b;
        while ((b = fis.read()) != -1) {
            fos.write(b ^ key); // XOR з тим самим ключем
        }
        System.out.println("Файл зашифровано в: " + outputPath);
    } catch (IOException e) {
        System.out.println("Помилка шифрування: " + e.getMessage());
    }
}

// b) метод дешифрування
private static void decryptFile(String inputPath, String outputPath, char key) {
    // Для XOR шифрування логіка ОДНА І ТА Ж
    try (FileInputStream fis = new FileInputStream(inputPath);
         FileOutputStream fos = new FileOutputStream(outputPath)) {

        int b;
        while ((b = fis.read()) != -1) {
            fos.write(b ^ key); // знову XOR з тим самим ключем
        }
        System.out.println("Файл розшифровано в: " + outputPath);
    } catch (IOException e) {
        System.out.println("Помилка дешифрування: " + e.getMessage());
    }
}


    //Task 4: Частота тегів HTML

    private static void runHtmlTagFrequency(Scanner scanner) {
        System.out.println("\n=== Task 4: Частота HTML-тегів ===");
        System.out.println("Введіть URL (наприклад, https://example.com):");
        String urlStr = scanner.nextLine();

        Map<String, Integer> tagCount = new HashMap<>();
        Pattern tagPattern = Pattern.compile("<\\s*([a-zA-Z0-9]+)");

        try {
            URL url = new URL(urlStr);
            try (BufferedReader br =
                         new BufferedReader(new InputStreamReader(url.openStream()))) {

                String line;
                while ((line = br.readLine()) != null) {
                    Matcher m = tagPattern.matcher(line);
                    while (m.find()) {
                        String tag = m.group(1).toLowerCase();
                        tagCount.put(tag, tagCount.getOrDefault(tag, 0) + 1);
                    }
                }
            }

            if (tagCount.isEmpty()) {
                System.out.println("Теги не знайдено.");
                return;
            }

            // a) у лексикографічному порядку
            System.out.println("\nТеги у лексикографічному порядку:");
            List<String> tags = new ArrayList<>(tagCount.keySet());
            Collections.sort(tags);
            for (String tag : tags) {
                System.out.println(tag + " : " + tagCount.get(tag));
            }

            // b) у порядку зростання частоти
            System.out.println("\nТеги у порядку зростання частоти:");
            List<Map.Entry<String, Integer>> entries =
                    new ArrayList<>(tagCount.entrySet());
            entries.sort(Comparator.comparingInt(Map.Entry::getValue));
            for (Map.Entry<String, Integer> e : entries) {
                System.out.println(e.getKey() + " : " + e.getValue());
            }

        } catch (MalformedURLException e) {
            System.out.println("Некоректний URL: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Помилка при доступі до URL: " + e.getMessage());
        }
    }

    //Допоміжні методи (читання int з try-catch – Вимога 6)

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Помилка вводу. Введіть ціле число.");
            }
        }
    }
}
