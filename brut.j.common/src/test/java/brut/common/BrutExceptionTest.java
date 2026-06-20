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
package brut.common;

import org.junit.Test;

import static org.junit.Assert.*;

public class BrutExceptionTest {

    @Test
    public void testDefaultConstructor() {
        BrutException ex = new BrutException();
        assertNull(ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testMessageConstructor() {
        BrutException ex = new BrutException("test error");
        assertEquals("test error", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testCauseConstructor() {
        IOException cause = new IOException("io error");
        BrutException ex = new BrutException(cause);
        assertEquals(cause, ex.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor() {
        IOException cause = new IOException("io error");
        BrutException ex = new BrutException("wrapper", cause);
        assertEquals("wrapper", ex.getMessage());
        assertEquals(cause, ex.getCause());
    }

    @Test
    public void testIsException() {
        BrutException ex = new BrutException("test");
        assertTrue(ex instanceof Exception);
    }

    @Test
    public void testInvalidUnknownFileException() {
        InvalidUnknownFileException ex = new InvalidUnknownFileException("invalid file");
        assertEquals("invalid file", ex.getMessage());
        assertTrue(ex instanceof BrutException);
    }

    @Test
    public void testRootUnknownFileException() {
        RootUnknownFileException ex = new RootUnknownFileException("root file");
        assertEquals("root file", ex.getMessage());
        assertTrue(ex instanceof BrutException);
    }

    @Test
    public void testTraversalUnknownFileException() {
        TraversalUnknownFileException ex = new TraversalUnknownFileException("traversal");
        assertEquals("traversal", ex.getMessage());
        assertTrue(ex instanceof BrutException);
    }

    @Test
    public void testExceptionHierarchy() {
        InvalidUnknownFileException invalid = new InvalidUnknownFileException("test");
        RootUnknownFileException root = new RootUnknownFileException("test");
        TraversalUnknownFileException traversal = new TraversalUnknownFileException("test");

        assertTrue(invalid instanceof Exception);
        assertTrue(root instanceof Exception);
        assertTrue(traversal instanceof Exception);
    }

    @Test(expected = BrutException.class)
    public void testThrowAndCatch() throws BrutException {
        throw new BrutException("thrown");
    }

    @Test
    public void testCatchSubclass() {
        try {
            throw new InvalidUnknownFileException("subclass");
        } catch (BrutException ex) {
            assertEquals("subclass", ex.getMessage());
        }
    }

    private static class IOException extends Exception {
        IOException(String message) {
            super(message);
        }
    }
}
