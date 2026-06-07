/**
 * Лабораторна робота №7
 * Тема: Робота з колекціями в мові програмування Java
 *
 * Номер залікової книжки: 5103
 *
 * Варіант:
 *   C2 = 5103 % 2 = 1 → Інтерфейс: Set
 *   C3 = 5103 % 3 = 0 → Структура: масив, початковий розмір 15,
 *                        збільшення на 30% при переповненні
 *
 * Тип елементів колекції: Flower (з лабораторної роботи №6)
 */

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

abstract class Flower {
    private String name;
    private double price;
    private double stemLength;
    private int freshnessLevel;

    public Flower(String name, double price,
                  double stemLength, int freshnessLevel) {
        this.name = name;
        this.price = price;
        this.stemLength = stemLength;
        this.freshnessLevel = freshnessLevel;
    }

    public String getName()        { return name; }
    public double getPrice()       { return price; }
    public double getStemLength()  { return stemLength; }
    public int getFreshnessLevel() { return freshnessLevel; }

    public abstract String getAroma();

    /** Два об'єкти Flower рівні якщо рівні всі їх поля */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Flower)) return false;
        Flower other = (Flower) obj;
        return this.name.equals(other.name)
            && Double.compare(this.price, other.price) == 0
            && Double.compare(this.stemLength, other.stemLength) == 0
            && this.freshnessLevel == other.freshnessLevel;
    }

    @Override
    public int hashCode() {
        int result = name.hashCode();
        result = 31 * result + Double.hashCode(price);
        result = 31 * result + Double.hashCode(stemLength);
        result = 31 * result + freshnessLevel;
        return result;
    }

    @Override
    public String toString() {
        return String.format("%s [ціна=%.2f грн, стебло=%.1f см, свіжість=%d/10]",
            name, price, stemLength, freshnessLevel);
    }
}

class Rose extends Flower {
    private String color;
    public Rose(double price, double stemLength, int freshness, String color) {
        super("Троянда", price, stemLength, freshness);
        this.color = color;
    }
    @Override public String getAroma() { return "насичений квітковий"; }
    @Override public String toString()  { return super.toString() + ", колір=" + color; }
}

class Tulip extends Flower {
    private String petalShape;
    public Tulip(double price, double stemLength, int freshness, String petalShape) {
        super("Тюльпан", price, stemLength, freshness);
        this.petalShape = petalShape;
    }
    @Override public String getAroma() { return "ніжний, легкий"; }
    @Override public String toString()  { return super.toString() + ", пелюстки=" + petalShape; }
}

class Lily extends Flower {
    private int budCount;
    public Lily(double price, double stemLength, int freshness, int budCount) {
        super("Лілія", price, stemLength, freshness);
        this.budCount = budCount;
    }
    @Override public String getAroma() { return "солодкий, інтенсивний"; }
    @Override public String toString()  { return super.toString() + ", бутонів=" + budCount; }
}

// =============================================================
// Власна колекція: FlowerSet
// Реалізує Set<Flower>
// Внутрішня структура: масив, початковий розмір 15,
//                      збільшення на 30% при переповненні
// =============================================================

class FlowerSet implements Set<Flower> {

    /** Початкова місткість масиву */
    private static final int INITIAL_CAPACITY = 15;

    /** Коефіцієнт збільшення (30%) */
    private static final double GROW_FACTOR = 1.3;

    /** Внутрішній масив елементів */
    private Flower[] data;

    /** Поточна кількість елементів */
    private int size;

    // Конструктор 1: порожня колекція

    /**
     * Створює порожню колекцію з початковим розміром 15.
     */
    public FlowerSet() {
        this.data = new Flower[INITIAL_CAPACITY];
        this.size = 0;
    }

    // Конструктор 2: один об'єкт

    public FlowerSet(Flower flower) {
        this();
        add(flower);
    }

    // Конструктор 3: стандартна колекція

    /**
     * Створює колекцію з елементів стандартної колекції.
   
     */
    public FlowerSet(Collection<? extends Flower> collection) {
        this();
        addAll(collection);
    }


    /**
     * Збільшує внутрішній масив на 30% якщо він заповнений. hzshka
     */
    private void grow() {
        int newCapacity = (int) (data.length * GROW_FACTOR);
        if (newCapacity <= data.length) {
            newCapacity = data.length + 1;
        }
        Flower[] newData = new Flower[newCapacity];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }

    /**
     * Повертає кількість елементів у колекції.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Перевіряє чи колекція порожня.
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Перевіряє наявність об'єкта в колекції через equals.
     * @param obj об'єкт для пошуку
     */
    @Override
    public boolean contains(Object obj) {
        for (int i = 0; i < size; i++) {
            if (data[i].equals(obj)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Додає елемент до колекції.
     * Set не допускає дублікатів — перевіряється через equals!!!
     *
     * @param flower квітка для додавання
     * @return true якщо елемент додано, false якщо вже існує
     */
    @Override
    public boolean add(Flower flower) {
        if (flower == null) {
            throw new NullPointerException("Елемент не може бути null");
        }
        if (contains(flower)) {
            return false;
        }
        if (size == data.length) {
            grow();
        }
        data[size++] = flower;
        return true;
    }

    /**
     * Видаляє елемент з колекції.
     *
     * @param obj об'єкт для видалення
     * @return true якщо елемент було видалено
     */
    @Override
    public boolean remove(Object obj) {
        for (int i = 0; i < size; i++) {
            if (data[i].equals(obj)) {
                // Зсуваємо елементи ліворуч
                for (int j = i; j < size - 1; j++) {
                    data[j] = data[j + 1];
                }
                data[--size] = null;
                return true;
            }
        }
        return false;
    }

    /**
     * Перевіряє чи містить колекція всі елементи з переданої колекції.
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
        }
        return true;
    }

    /**
     * Додає всі елементи з переданої колекції.
     */
    @Override
    public boolean addAll(Collection<? extends Flower> c) {
        boolean changed = false;
        for (Flower f : c) {
            if (add(f)) changed = true;
        }
        return changed;
    }

    /**
     * Залишає в колекції тільки елементи що є у переданій колекції.
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--) {
            if (!c.contains(data[i])) {
                remove(data[i]);
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Видаляє всі елементи що є у переданій колекції.
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object item : c) {
            if (remove(item)) changed = true;
        }
        return changed;
    }

    /**
     * Очищає колекцію.
     */
    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    /**
     * Повертає масив елементів колекції.
     */
    @Override
    public Object[] toArray() {
        Flower[] result = new Flower[size];
        for (int i = 0; i < size; i++) {
            result[i] = data[i];
        }
        return result;
    }

    /**
     * Повертає масив елементів колекції у переданий масив.
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size) {
            return (T[]) toArray();
        }
        for (int i = 0; i < size; i++) {
            arr[i] = (T) data[i];
        }
        if (arr.length > size) {
            arr[size] = null;
        }
        return arr;
    }

    /**
     * Повертає ітератор для перебору елементів.
     */
    @Override
    public Iterator<Flower> iterator() {
        return new Iterator<Flower>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public Flower next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Елементи закінчились");
                }
                return data[index++];
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("FlowerSet{");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", \n          ");
            sb.append(data[i]);
        }
        sb.append("}");
        return sb.toString();
    }
}


// Головний клас із виконавчим методом

public class Lab7 {

    public static void main(String[] args) {

        try {
            // --- Конструктор 1: порожня колекція ---
            FlowerSet emptySet = new FlowerSet();
            System.out.println("=== Лабораторна робота №7 ===");
            System.out.println("\nКонструктор 1 — порожня колекція:");
            System.out.println("  isEmpty() = " + emptySet.isEmpty());
            System.out.println("  size()    = " + emptySet.size());

            // --- Конструктор 2: один елемент ---
            Flower singleFlower = new Rose(85.0, 60.0, 9, "Червона");
            FlowerSet singleSet = new FlowerSet(singleFlower);
            System.out.println("\nКонструктор 2 — один елемент:");
            System.out.println("  " + singleSet);

            // --- Конструктор 3: стандартна колекція ---
            java.util.List<Flower> sourceList = new java.util.ArrayList<>();
            sourceList.add(new Rose(85.0,  60.0, 9, "Червона"));   // дублікат — не додасться
            sourceList.add(new Rose(75.0,  45.0, 6, "Біла"));
            sourceList.add(new Tulip(40.0, 35.0, 8, "Округла"));
            sourceList.add(new Tulip(45.0, 50.0, 5, "Гостра"));
            sourceList.add(new Lily(110.0, 70.0, 7, 4));
            sourceList.add(new Lily(95.0,  55.0, 10, 3));
            sourceList.add(new Rose(90.0,  65.0, 4, "Рожева"));

            FlowerSet flowerSet = new FlowerSet(sourceList);
            System.out.println("\nКонструктор 3 — зі стандартної колекції:");
            System.out.println("  size() = " + flowerSet.size()
                + " (дублікат Червона Троянда не додався)");
            printSet(flowerSet);

            // --- Перевірка contains ---
            Flower searchFlower = new Tulip(40.0, 35.0, 8, "Округла");
            System.out.println("\ncontains(Тюльпан Округла): "
                + flowerSet.contains(searchFlower));

            // --- Перевірка remove ---
            flowerSet.remove(searchFlower);
            System.out.println("\nПісля remove(Тюльпан Округла), size() = "
                + flowerSet.size());
            printSet(flowerSet);

            // --- Ітератор ---
            System.out.println("\nПеребір через Iterator:");
            for (Flower f : flowerSet) {
                System.out.println("  → " + f.getName()
                    + ", свіжість=" + f.getFreshnessLevel());
            }

        } catch (NullPointerException e) {
            System.err.println("Помилка: null-значення: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Помилка вхідних даних: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Непередбачена помилка: " + e.getMessage());
        }
    }


    static void printSet(FlowerSet set) {
        int i = 0;
        for (Flower f : set) {
            System.out.println("  [" + i++ + "] " + f);
        }
    }
}