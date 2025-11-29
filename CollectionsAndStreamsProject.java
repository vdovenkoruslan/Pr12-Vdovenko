import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;

public class CollectionsAndStreamsProject {

    private static final int RECORD_COUNT = 1500;
    private static final int BENCHMARK_OPERATIONS = 50000;
    private static final Random RANDOM = new Random();

    static class Product {
        private final int id;
        private final String name;
        private final double price;
        private final String category;
        private final int stock;

        public Product(int id) {
            this(id, "Product_" + id, 10.0 + (990.0 * RANDOM.nextDouble()),
                 new String[]{"Electronics", "Books", "Clothing", "Food", "Toys"}[RANDOM.nextInt(5)],
                 RANDOM.nextInt(200) + 1);
        }

        public Product(int id, String name, double price, String category, int stock) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.stock = stock;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
        public int getStock() { return stock; }

        @Override
        public String toString() {
            return String.format("Product{id=%d, name='%s', price=%.2f, category='%s', stock=%d}", id, name, price, category, stock);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Product product = (Product) o;
            return id == product.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    private static final List<Product> ALL_PRODUCTS = generateProducts(RECORD_COUNT);

    /**
     * Обґрунтування вибору колекцій (≥1000 записів):
     *
     * 1. List (ArrayList): Вибрано для швидкого доступу за індексом ($O(1)$) та ефективного використання в Streams.
     * 2. Set (HashSet): Вибрано для забезпечення унікальності елементів та швидких операцій додавання/пошуку ($O(1)$).
     * 3. Map (HashMap): Вибрано для швидкого пошуку об'єкта за ключем (ID) ($O(1)$).
     */
    private static List<Product> productList = new ArrayList<>(ALL_PRODUCTS);
    private static Map<Integer, Product> productMap = ALL_PRODUCTS.stream()
            .collect(Collectors.toMap(Product::getId, p -> p));

    private static List<Product> generateProducts(int count) {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            products.add(new Product(i));
        }
        return products;
    }

    // --- Реалізація Streams API та Optional ---
    public static void runStreamsDemo() {
        System.out.println("--- 3. Обробка даних за допомогою Streams API та Optional ---");

        // Фільтрація
        List<Product> expensiveBooks = productList.stream()
                .filter(p -> p.getCategory().equals("Books") && p.getPrice() > 400.00)
                .collect(Collectors.toList());
        System.out.println("1. Фільтрація (Дорогі книги): " + expensiveBooks.size() + " продуктів.");

        // Мапінг
        Map<Integer, String> idToNameMap = productList.stream()
                .collect(Collectors.toMap(Product::getId, Product::getName));
        System.out.println("2. Мапінг (Створено Map ID->Назва): " + idToNameMap.size() + " записів.");

        // Групування
        Map<String, List<Product>> productsByCategory = productList.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
        System.out.println("3. Групування (Категорії): " + productsByCategory.size() + " унікальних категорій.");

        // Агрегування
        Map<String, Integer> totalStockByCategory = productList.stream()
                .collect(Collectors.groupingBy(Product::getCategory,
                        Collectors.summingInt(Product::getStock)));
        System.out.println("4. Агрегування (Stock 'Electronics'): " +
                totalStockByCategory.getOrDefault("Electronics", 0));

        // Використання Optional
        Optional<Product> cheapestProduct = productList.stream()
                .min(Comparator.comparingDouble(Product::getPrice));

        System.out.print("5. Optional (Найкраща ціна): ");
        cheapestProduct.ifPresentOrElse(
                p -> System.out.println(p.getName() + " - " + String.format("%.2f", p.getPrice())),
                () -> System.out.println("Список продуктів порожній.")
        );

        Optional<Product> missingProduct = findProductById(99999);
        Product safeProduct = missingProduct.orElseGet(() ->
            new Product(-1, "DEFAULT_ITEM", 0.0, "None", 0)
        );
        System.out.println("   Optional orElseGet (Відсутній ID): " + safeProduct.getName());
    }

    private static Optional<Product> findProductById(int id) {
        return Optional.ofNullable(productMap.get(id));
    }


    // --- Сортування та Фільтрація (Багатокритеріальні) ---
    public static void runSortingAndFiltering() {
        System.out.println("\n--- 4. Сортування та Фільтрація (Комбіновані) ---");

        List<Product> demoProducts = new ArrayList<>(Arrays.asList(
                new Product(101, "A_Book", 450.0, "Books", 15),
                new Product(102, "Z_Tool", 5000.0, "Electronics", 5),
                new Product(103, "B_Book", 450.0, "Books", 50),
                new Product(104, "A_Shirt", 150.0, "Clothing", 100)
        ));

        // Багатокритеріальне сортування: Категорія (зростання) -> Ціна (спадання) -> Назва (зростання)
        Comparator<Product> combinedComparator = Comparator.comparing(Product::getCategory)
                .thenComparing(Comparator.comparingDouble(Product::getPrice).reversed())
                .thenComparing(Product::getName);

        List<Product> sortedProducts = demoProducts.stream()
                .sorted(combinedComparator)
                .collect(Collectors.toList());

        System.out.println("\n4.1 Результат багатокритеріального сортування (Категорія, Ціна спад, Назва):");
        sortedProducts.forEach(p -> System.out.println(
                String.format("  [%s] Ціна: %.2f, Назва: %s", p.getCategory(), p.getPrice(), p.getName())
        ));

        // Комбінована фільтрація: Ціна в діапазоні І Підрядок у назві
        Predicate<Product> priceRange = p -> p.getPrice() > 100.0 && p.getPrice() <= 500.0;
        Predicate<Product> nameMatch = p -> p.getName().contains("Book");
        Predicate<Product> combinedPredicate = priceRange.and(nameMatch);

        List<Product> filteredProducts = demoProducts.stream()
                .filter(combinedPredicate)
                .collect(Collectors.toList());

        System.out.println("\n4.2 Результат фільтрації (Ціна [100-500] І 'Book'): " + filteredProducts.size() + " продуктів.");
        filteredProducts.forEach(p -> System.out.println("  " + p.getName()));
    }


    // --- Прості Бенчмарки ---
    public static void runBenchmarks() {
        System.out.println("\n--- 5. Прості Бенчмарки та Висновки ---");
        int TEST_SIZE = 10000;
        List<Product> products = generateProducts(TEST_SIZE);

        List<Product> arrayList = new ArrayList<>(products);
        List<Product> linkedList = new LinkedList<>(products);

        long timeArrayListInsert = measureTime(() -> arrayList.add(TEST_SIZE / 2, new Product(0)), BENCHMARK_OPERATIONS);
        long timeLinkedListInsert = measureTime(() -> linkedList.add(TEST_SIZE / 2, new Product(0)), BENCHMARK_OPERATIONS);
        long timeArrayListGet = measureTime(() -> arrayList.get(TEST_SIZE / 2), BENCHMARK_OPERATIONS);
        long timeLinkedListGet = measureTime(() -> linkedList.get(TEST_SIZE / 2), BENCHMARK_OPERATIONS);

        System.out.println("\n5.1 Тестування List (час у ms для " + BENCHMARK_OPERATIONS + " опер.):");
        System.out.printf("  Вставка в середину: ArrayList=%d, LinkedList=%d%n", timeArrayListInsert, timeLinkedListInsert);
        System.out.printf("  Читання за індексом: ArrayList=%d, LinkedList=%d%n", timeArrayListGet, timeLinkedListGet);

        /**
         * Висновок List:
         * - ArrayList: Швидкий доступ за індексом ($O(1)$). Використовувати, коли багато читання.
         * - LinkedList: Швидка вставка/видалення в середину ($O(1)$). Використовувати, коли багато змін.
         */

        Map<Integer, Product> hashMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));
        Map<Integer, Product> treeMap = new TreeMap<>(hashMap);

        long timeHashMapPut = measureTime(() -> hashMap.put(RANDOM.nextInt(TEST_SIZE), new Product(0)), BENCHMARK_OPERATIONS);
        long timeTreeMapPut = measureTime(() -> treeMap.put(RANDOM.nextInt(TEST_SIZE), new Product(0)), BENCHMARK_OPERATIONS);
        long timeHashMapGet = measureTime(() -> hashMap.get(RANDOM.nextInt(TEST_SIZE)), BENCHMARK_OPERATIONS);
        long timeTreeMapGet = measureTime(() -> treeMap.get(RANDOM.nextInt(TEST_SIZE)), BENCHMARK_OPERATIONS);

        System.out.println("\n5.2 Тестування Map (час у ms для " + BENCHMARK_OPERATIONS + " опер.):");
        System.out.printf("  Додавання/Put: HashMap=%d, TreeMap=%d%n", timeHashMapPut, timeTreeMapPut);
        System.out.printf("  Читання/Get: HashMap=%d, TreeMap=%d%n", timeHashMapGet, timeTreeMapGet);

        /**
         * Висновок Map:
         * - HashMap: Надшвидкий пошук ($O(1)$). Використовувати, коли порядок не важливий.
         * - TreeMap: Швидкий пошук ($O(\log N)$) + **Ключі завжди відсортовані**. Використовувати, коли потрібен порядок.
         */
    }

    private static long measureTime(Runnable operation, int iterations) {
        long startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            operation.run();
        }
        long endTime = System.nanoTime();
        return TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
    }

    // --- Тести на крайові випадки та коректність ---
    public static void runTests() {
        System.out.println("\n--- 6. Прості Тести на Коректність ---");

        testEmptyListSorting();
        testMultiCriteriaCorrectness();
        testNoMatchFiltering();
    }

    private static void testEmptyListSorting() {
        List<Product> emptyList = new ArrayList<>();
        Comparator<Product> nameComparator = Comparator.comparing(Product::getName);
        List<Product> sortedEmptyList = emptyList.stream().sorted(nameComparator).collect(Collectors.toList());
        boolean passed = sortedEmptyList.isEmpty();
        System.out.println("1. Тест на порожній список: " + (passed ? "УСПІШНО" : "НЕУСПІШНО"));
    }

    private static void testMultiCriteriaCorrectness() {
        List<Product> testData = new ArrayList<>(Arrays.asList(
                new Product(1, "A_Low", 100.0, "Z_Cat", 10),
                new Product(2, "B_Mid", 200.0, "A_Cat", 10),
                new Product(3, "A_High", 200.0, "A_Cat", 5)
        ));

        Comparator<Product> combined = Comparator.comparing(Product::getCategory)
                .thenComparing(Comparator.comparingDouble(Product::getPrice).reversed())
                .thenComparing(Product::getName);

        List<Product> sorted = testData.stream().sorted(combined).collect(Collectors.toList());

        boolean passed = sorted.get(0).getName().equals("A_High") &&
                         sorted.get(1).getName().equals("B_Mid") &&
                         sorted.get(2).getName().equals("A_Low");

        System.out.println("2. Тест на коректність сортування: " + (passed ? "УСПІШНО" : "НЕУСПІШНО"));
    }

    private static void testNoMatchFiltering() {
        List<Product> products = generateProducts(10);
        Predicate<Product> impossibleFilter = p -> p.getPrice() > 999999.0;
        List<Product> filtered = products.stream().filter(impossibleFilter).collect(Collectors.toList());
        boolean passed = filtered.isEmpty();
        System.out.println("3. Тест на фільтрацію без збігів: " + (passed ? "УСПІШНО" : "НЕУСПІШНО"));
    }

    public static void main(String[] args) {
        System.out.println("===== Початок Виконання Проєкту Collections та Streams =====");

        runStreamsDemo();
        runSortingAndFiltering();
        runBenchmarks();
        runTests();

        System.out.println("\n===== Проєкт Завершено =====");
    }
}