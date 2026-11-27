package org.example.springexample;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomHashMapTest {

    private CustomHashMap<String, Integer> map;

    @BeforeEach
    void setUp() {
        map = new CustomHashMap<>();
    }


    @Test
    @DisplayName("put и get одного элемента")
    void putAndGetSingleElement() {
        assertNull(map.put("one", 1));
        assertEquals(1, map.get("one"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("put возвращает предыдущее значение при перезаписи")
    void putReturnsOldValueOnOverwrite() {
        map.put("key", 100);
        Integer old = map.put("key", 200);
        assertEquals(100, old);
        assertEquals(200, map.get("key"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("get несуществующего ключа возвращает null")
    void getMissingKeyReturnsNull() {
        assertNull(map.get("missing"));
    }

    @Test
    @DisplayName("get с null-ключом")
    void nullKeySupported() {
        assertNull(map.put(null, 42));
        assertEquals(42, map.get(null));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("несколько элементов в разных бакетах")
    void multipleElements() {
        for (int i = 0; i < 10; i++) {
            map.put("key" + i, i);
        }
        assertEquals(10, map.size());
        for (int i = 0; i < 10; i++) {
            assertEquals(i, map.get("key" + i));
        }
    }

    @Test
    @DisplayName("коллизии: элементы с одинаковым hashCode")
    void collisionHandling() {
        assertEquals("Aa".hashCode(), "BB".hashCode());
        map.put("Aa", 1);
        map.put("BB", 2);
        assertEquals(1, map.get("Aa"));
        assertEquals(2, map.get("BB"));
        assertEquals(2, map.size());
    }


    @Test
    @DisplayName("remove существующего элемента")
    void removeExisting() {
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(1, map.remove("a"));
        assertNull(map.get("a"));
        assertEquals(2, map.get("b"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("remove несуществующего ключа возвращает null")
    void removeMissing() {
        assertNull(map.remove("nope"));
    }

    @Test
    @DisplayName("remove из пустой мапы")
    void removeFromEmpty() {
        assertNull(map.remove("anything"));
        assertEquals(0, map.size());
    }

    @Test
    @DisplayName("remove первого элемента в цепочке коллизий")
    void removeHeadOfChain() {
        map.put("Aa", 1);
        map.put("BB", 2);
        assertEquals(1, map.remove("Aa"));
        assertEquals(2, map.get("BB"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("remove элемента из середины/конца цепочки")
    void removeMiddleOfChain() {
        map.put("Aa", 1);
        map.put("BB", 2);
        map.put("AaAa", 3); // тот же hashCode
        assertEquals(2, map.remove("BB"));
        assertEquals(1, map.get("Aa"));
        assertEquals(3, map.get("AaAa"));
    }

    @Test
    @DisplayName("remove с null-ключом")
    void removeNullKey() {
        map.put(null, 5);
        assertEquals(5, map.remove(null));
        assertNull(map.get(null));
        assertEquals(0, map.size());
    }


    @Test
    @DisplayName("size пустой мапы = 0")
    void sizeEmpty() {
        assertEquals(0, map.size());
    }

    @Test
    @DisplayName("size учитывает перезаписи, а не увеличивается")
    void sizeAfterOverwrite() {
        map.put("k", 1);
        map.put("k", 2);
        map.put("k", 3);
        assertEquals(1, map.size());
    }


    @Test
    @DisplayName("resize при превышении порога (по умолчанию 12)")
    void resizeOnThreshold() {
        // порог = 16 * 0.75 = 12
        for (int i = 0; i < 13; i++) {
            map.put("k" + i, i);
        }
        assertEquals(13, map.size());
        for (int i = 0; i < 13; i++) {
            assertEquals(i, map.get("k" + i));
        }
    }

    @Test
    @DisplayName("много элементов: resize несколько раз")
    void multipleResizes() {
        int n = 1000;
        for (int i = 0; i < n; i++) {
            map.put("key" + i, i);
        }
        assertEquals(n, map.size());
        for (int i = 0; i < n; i++) {
            assertEquals(i, map.get("key" + i));
        }
    }

    @Test
    @DisplayName("resize сохраняет коллизии")
    void resizePreservesCollisions() {
        // Заполним до resize, используя коллизии
        map.put("Aa", 1);
        map.put("BB", 2);
        for (int i = 0; i < 20; i++) {
            map.put("x" + i, i);
        }
        assertEquals(22, map.size());
        assertEquals(1, map.get("Aa"));
        assertEquals(2, map.get("BB"));
    }

    @Test
    @DisplayName("resize корректно работает с null-ключом")
    void resizeWithNullKey() {
        map.put(null, 999);
        for (int i = 0; i < 50; i++) {
            map.put("k" + i, i);
        }
        assertEquals(999, map.get(null));
        assertEquals(51, map.size());
    }


    @Test
    @DisplayName("смешанные операции put/get/remove")
    void mixedOperations() {
        for (int i = 0; i < 100; i++) {
            map.put("key" + i, i);
        }
        for (int i = 0; i < 100; i += 2) {
            assertEquals(i, map.remove("key" + i));
        }
        assertEquals(50, map.size());
        for (int i = 0; i < 100; i++) {
            if (i % 2 == 0) {
                assertNull(map.get("key" + i));
            } else {
                assertEquals(i, map.get("key" + i));
            }
        }
    }

    @Test
    @DisplayName("повторное добавление после удаления")
    void reinsertAfterRemove() {
        map.put("a", 1);
        map.remove("a");
        assertNull(map.get("a"));
        map.put("a", 2);
        assertEquals(2, map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("get с null-ключом, когда в мапе есть другие элементы")
    void getNullKeyWhenAbsent() {
        map.put("a", 1);
        assertNull(map.get(null));
    }
}