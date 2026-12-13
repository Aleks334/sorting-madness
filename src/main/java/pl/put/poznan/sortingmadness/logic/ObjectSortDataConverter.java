package pl.put.poznan.sortingmadness.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Zamienia obiekty z wejścia na surowe dane do sortowania według wybranej własności.
 *
 * <p>Wartość własności jest wyciągana z każdego obiektu jeden raz, przed sortowaniem
 * (poprawność wejścia sprawdza {@link ObjectPropertyExtractor}). Algorytmy porównują więc
 * gotowe klucze, a pomiar czasu nie obejmuje wyszukiwania własności w mapach.</p>
 *
 * <p>Każdy obiekt trafia do {@link SortableObject}, który obok klucza pamięta oryginalny
 * obiekt i jego pozycję na wejściu. Pozycja rozstrzyga kolejność obiektów o równych kluczach,
 * dlatego wynik jest taki sam dla każdego algorytmu, także niestabilnych
 * (selection, quick, heap). Bez tego te same dane mogłyby wrócić w innej kolejności
 * w zależności od wybranego algorytmu.</p>
 *
 * <p>Przykład użycia razem z dowolnym {@link SortingAlgorithm}:</p>
 * <pre>{@code
 * List<SortableObject> items = ObjectSortDataConverter.toSortableObjects(objects, "age");
 * algorithm.sort(items, ObjectSortDataConverter.comparator());
 * List<Object> sorted = ObjectSortDataConverter.toObjects(items);
 * }</pre>
 */
public final class ObjectSortDataConverter {

    private static final Comparator<SortableObject> BY_KEY_THEN_POSITION =
            Comparator.<SortableObject, Object>comparing(SortableObject::getKey, DataValueComparator.INSTANCE)
                    .thenComparingInt(SortableObject::getPosition);

    private ObjectSortDataConverter() {
    }

    /**
     * Zamienia obiekty na dane do sortowania: klucz (wartość własności) razem z oryginalnym obiektem.
     *
     * <p>Zwrócona lista jest modyfikowalna, więc algorytmy mogą ją sortować w miejscu.
     * Obiekty wejściowe nie są kopiowane ani zmieniane.</p>
     *
     * @param objects lista obiektów z żądania, każdy jako {@link Map} (nazwa własności na wartość)
     * @param property nazwa własności, według której sortujemy
     * @return nowa, modyfikowalna lista w kolejności z wejścia
     * @throws InvalidObjectDataException gdy zbiór danych lub nazwa własności są niepoprawne
     *         (szczegóły w {@link ObjectPropertyExtractor#extractValues(List, String)})
     */
    public static List<SortableObject> toSortableObjects(List<?> objects, String property) {
        List<Object> keys = ObjectPropertyExtractor.extractValues(objects, property);

        List<SortableObject> sortableObjects = new ArrayList<>(keys.size());
        for (int position = 0; position < keys.size(); position++) {
            // rzutowanie jest bezpieczne: ObjectPropertyExtractor sprawdził, że każdy element to Map
            sortableObjects.add(new SortableObject(keys.get(position), position, (Map<?, ?>) objects.get(position)));
        }
        return sortableObjects;
    }

    /**
     * Zwraca komparator porządkujący rosnąco według klucza: liczby numerycznie, teksty
     * leksykograficznie (tak jak {@link DataValueComparator}). Przy równych kluczach
     * decyduje pozycja na wejściu.
     *
     * @return bezstanowy komparator, bezpieczny do współdzielenia między wątkami
     */
    public static Comparator<SortableObject> comparator() {
        return BY_KEY_THEN_POSITION;
    }

    /**
     * Zamienia (posortowane) dane z powrotem na oryginalne obiekty, w kolejności z listy.
     *
     * @param sortableObjects dane zwrócone wcześniej przez {@link #toSortableObjects(List, String)}
     * @return nowa lista oryginalnych obiektów (te same referencje, bez kopiowania)
     * @throws NullPointerException gdy {@code sortableObjects} jest {@code null}
     */
    public static List<Object> toObjects(List<SortableObject> sortableObjects) {
        Objects.requireNonNull(sortableObjects, "sortableObjects nie może być null");

        List<Object> objects = new ArrayList<>(sortableObjects.size());
        for (SortableObject sortableObject : sortableObjects) {
            objects.add(sortableObject.getObject());
        }
        return objects;
    }

    /**
     * Obiekt z wejścia razem z kluczem sortowania. Niemutowalny.
     *
     * <p>Instancje tworzy wyłącznie {@link ObjectSortDataConverter#toSortableObjects(List, String)},
     * więc klucz jest zawsze poprawną liczbą albo tekstem, a wszystkie klucze z jednego zbioru
     * są tego samego rodzaju.</p>
     */
    public static final class SortableObject {

        private final Object key;
        private final int position;
        private final Map<?, ?> object;

        private SortableObject(Object key, int position, Map<?, ?> object) {
            this.key = key;
            this.position = position;
            this.object = object;
        }

        /**
         * Zwraca wartość własności, według której sortujemy.
         *
         * @return liczba ({@link Number}) albo tekst ({@link String})
         */
        public Object getKey() {
            return key;
        }

        /**
         * Zwraca pozycję obiektu na liście wejściowej (liczoną od 0).
         *
         * @return indeks z wejścia, rozstrzygający kolejność przy równych kluczach
         */
        public int getPosition() {
            return position;
        }

        /**
         * Zwraca oryginalny obiekt z wejścia.
         *
         * @return ta sama referencja, bez kopiowania
         */
        public Map<?, ?> getObject() {
            return object;
        }

        @Override
        public String toString() {
            return "SortableObject{key=" + key + ", position=" + position + "}";
        }
    }
}
