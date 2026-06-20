/**
 *  Copyright (C) 2018 Ryszard Wiśniewski <brut.alll@gmail.com>
 *  Copyright (C) 2018 Connor Tumbleson <connor.tumbleson@gmail.com>
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package brut.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class DuoTest {

    @Test
    public void testConstructorAndFields() {
        Duo<String, Integer> duo = new Duo<>("hello", 42);
        assertEquals("hello", duo.m1);
        assertEquals(Integer.valueOf(42), duo.m2);
    }

    @Test
    public void testEqualsIdentical() {
        Duo<String, Integer> duo1 = new Duo<>("hello", 42);
        Duo<String, Integer> duo2 = new Duo<>("hello", 42);
        assertTrue(duo1.equals(duo2));
        assertTrue(duo2.equals(duo1));
    }

    @Test
    public void testEqualsDifferentM1() {
        Duo<String, Integer> duo1 = new Duo<>("hello", 42);
        Duo<String, Integer> duo2 = new Duo<>("world", 42);
        assertFalse(duo1.equals(duo2));
    }

    @Test
    public void testEqualsDifferentM2() {
        Duo<String, Integer> duo1 = new Duo<>("hello", 42);
        Duo<String, Integer> duo2 = new Duo<>("hello", 99);
        assertFalse(duo1.equals(duo2));
    }

    @Test
    public void testEqualsNull() {
        Duo<String, Integer> duo = new Duo<>("hello", 42);
        assertFalse(duo.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Duo<String, Integer> duo = new Duo<>("hello", 42);
        assertFalse(duo.equals("not a duo"));
    }

    @Test
    public void testEqualsWithNullM1() {
        Duo<String, Integer> duo1 = new Duo<>(null, 42);
        Duo<String, Integer> duo2 = new Duo<>(null, 42);
        assertTrue(duo1.equals(duo2));
    }

    @Test
    public void testEqualsWithNullM2() {
        Duo<String, Integer> duo1 = new Duo<>("hello", null);
        Duo<String, Integer> duo2 = new Duo<>("hello", null);
        assertTrue(duo1.equals(duo2));
    }

    @Test
    public void testEqualsOneNullM1() {
        Duo<String, Integer> duo1 = new Duo<>(null, 42);
        Duo<String, Integer> duo2 = new Duo<>("hello", 42);
        assertFalse(duo1.equals(duo2));
    }

    @Test
    public void testEqualsOneNullM2() {
        Duo<String, Integer> duo1 = new Duo<>("hello", null);
        Duo<String, Integer> duo2 = new Duo<>("hello", 42);
        assertFalse(duo1.equals(duo2));
    }

    @Test
    public void testHashCodeConsistency() {
        Duo<String, Integer> duo = new Duo<>("hello", 42);
        int hash1 = duo.hashCode();
        int hash2 = duo.hashCode();
        assertEquals(hash1, hash2);
    }

    @Test
    public void testHashCodeEqualObjects() {
        Duo<String, Integer> duo1 = new Duo<>("hello", 42);
        Duo<String, Integer> duo2 = new Duo<>("hello", 42);
        assertEquals(duo1.hashCode(), duo2.hashCode());
    }

    @Test
    public void testHashCodeWithNulls() {
        Duo<String, Integer> duo = new Duo<>(null, null);
        int hash = duo.hashCode();
        // hash = 71 * (71 * 3 + 0) + 0 = 15123
        assertEquals(15123, hash);
    }

    @Test
    public void testEqualsBothNull() {
        Duo<String, Integer> duo1 = new Duo<>(null, null);
        Duo<String, Integer> duo2 = new Duo<>(null, null);
        assertTrue(duo1.equals(duo2));
    }

    @Test
    public void testSameReference() {
        Duo<String, Integer> duo = new Duo<>("hello", 42);
        assertTrue(duo.equals(duo));
    }
}
