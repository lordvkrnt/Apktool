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

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.junit.Assert.*;

public class ExtDataInputTest {

    private ExtDataInput createInput(byte[] data) {
        return new ExtDataInput(new ByteArrayInputStream(data));
    }

    @Test
    public void testReadIntArray() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(12);
        buf.putInt(1);
        buf.putInt(2);
        buf.putInt(3);

        ExtDataInput input = createInput(buf.array());
        int[] result = input.readIntArray(3);

        assertEquals(3, result.length);
        assertEquals(1, result[0]);
        assertEquals(2, result[1]);
        assertEquals(3, result[2]);
    }

    @Test
    public void testReadIntArrayEmpty() throws IOException {
        ExtDataInput input = createInput(new byte[0]);
        int[] result = input.readIntArray(0);
        assertEquals(0, result.length);
    }

    @Test
    public void testSkipInt() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(8);
        buf.putInt(0xDEADBEEF);
        buf.putInt(42);

        ExtDataInput input = createInput(buf.array());
        input.skipInt();
        assertEquals(42, input.readInt());
    }

    @Test
    public void testSkipCheckIntValid() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(4);
        buf.putInt(0x0100);

        ExtDataInput input = createInput(buf.array());
        input.skipCheckInt(0x0100, 0x0200);
    }

    @Test
    public void testSkipCheckIntValidSecond() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(4);
        buf.putInt(0x0200);

        ExtDataInput input = createInput(buf.array());
        input.skipCheckInt(0x0100, 0x0200);
    }

    @Test(expected = IOException.class)
    public void testSkipCheckIntInvalid() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(4);
        buf.putInt(0x0300);

        ExtDataInput input = createInput(buf.array());
        input.skipCheckInt(0x0100, 0x0200);
    }

    @Test
    public void testSkipCheckShortValid() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(2);
        buf.putShort((short) 0x0100);

        ExtDataInput input = createInput(buf.array());
        input.skipCheckShort((short) 0x0100);
    }

    @Test(expected = IOException.class)
    public void testSkipCheckShortInvalid() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(2);
        buf.putShort((short) 0x0200);

        ExtDataInput input = createInput(buf.array());
        input.skipCheckShort((short) 0x0100);
    }

    @Test
    public void testSkipCheckByteValid() throws IOException {
        byte[] data = new byte[]{0x42};

        ExtDataInput input = createInput(data);
        input.skipCheckByte((byte) 0x42);
    }

    @Test(expected = IOException.class)
    public void testSkipCheckByteInvalid() throws IOException {
        byte[] data = new byte[]{0x42};

        ExtDataInput input = createInput(data);
        input.skipCheckByte((byte) 0x43);
    }

    @Test
    public void testSkipBytes() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(12);
        buf.putInt(111);
        buf.putInt(222);
        buf.putInt(333);

        ExtDataInput input = createInput(buf.array());
        int skipped = input.skipBytes(8);
        assertEquals(8, skipped);
        assertEquals(333, input.readInt());
    }

    @Test
    public void testReadNullEndedString() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.putShort((short) 'H');
        buf.putShort((short) 'i');
        buf.putShort((short) 0);
        buf.putShort((short) 'X');
        buf.putShort((short) 'X');

        ExtDataInput input = createInput(buf.array());
        String result = input.readNullEndedString(5, false);
        assertEquals("Hi", result);
    }

    @Test
    public void testReadNullEndedStringFixed() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.putShort((short) 'A');
        buf.putShort((short) 'B');
        buf.putShort((short) 0);
        buf.putShort((short) 'X');
        buf.putShort((short) 'X');

        ExtDataInput input = createInput(buf.array());
        String result = input.readNullEndedString(5, true);
        assertEquals("AB", result);
    }

    @Test
    public void testReadNullEndedStringNoNull() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(6);
        buf.putShort((short) 'A');
        buf.putShort((short) 'B');
        buf.putShort((short) 'C');

        ExtDataInput input = createInput(buf.array());
        String result = input.readNullEndedString(3, false);
        assertEquals("ABC", result);
    }

    @Test
    public void testConstructorWithDataInput() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(4);
        buf.putInt(123);

        DataInput delegate = new DataInputStream(new ByteArrayInputStream(buf.array()));
        ExtDataInput input = new ExtDataInput(delegate);
        assertEquals(123, input.readInt());
    }

    @Test
    public void testDelegateReadMethods() throws IOException {
        ByteBuffer buf = ByteBuffer.allocate(32);
        buf.putShort((short) 100);
        buf.putLong(999L);
        buf.putFloat(3.14f);
        buf.putDouble(2.718);
        buf.putChar('Z');
        buf.put((byte) 1);

        ExtDataInput input = createInput(buf.array());
        assertEquals(100, input.readShort());
        assertEquals(999L, input.readLong());
        assertEquals(3.14f, input.readFloat(), 0.001f);
        assertEquals(2.718, input.readDouble(), 0.001);
        assertEquals('Z', input.readChar());
        assertEquals((byte) 1, input.readByte());
    }

    @Test
    public void testReadFully() throws IOException {
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        ExtDataInput input = createInput(data);

        byte[] result = new byte[5];
        input.readFully(result);
        assertArrayEquals(data, result);
    }

    @Test
    public void testReadFullyWithOffset() throws IOException {
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        ExtDataInput input = createInput(data);

        byte[] result = new byte[5];
        input.readFully(result, 0, 3);
        assertEquals(1, result[0]);
        assertEquals(2, result[1]);
        assertEquals(3, result[2]);
    }
}
