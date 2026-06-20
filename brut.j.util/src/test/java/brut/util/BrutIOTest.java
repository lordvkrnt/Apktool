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

import brut.common.BrutException;
import brut.common.InvalidUnknownFileException;
import brut.common.RootUnknownFileException;
import brut.common.TraversalUnknownFileException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.util.zip.CRC32;

import static org.junit.Assert.*;

public class BrutIOTest {

    private File mTmpDir;

    @Before
    public void setUp() throws BrutException {
        mTmpDir = OS.createTempDirectory();
    }

    @After
    public void tearDown() throws BrutException {
        if (mTmpDir != null && mTmpDir.exists()) {
            OS.rmdir(mTmpDir);
        }
    }

    @Test
    public void testCopyAndClose() throws IOException {
        byte[] data = "Hello, World!".getBytes();
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        BrutIO.copyAndClose(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testCalculateCrc() throws IOException {
        byte[] data = "test data for crc".getBytes();
        ByteArrayInputStream in = new ByteArrayInputStream(data);

        CRC32 crc = BrutIO.calculateCrc(in);
        assertNotNull(crc);
        assertTrue(crc.getValue() > 0);
    }

    @Test
    public void testCalculateCrcConsistency() throws IOException {
        byte[] data = "consistent data".getBytes();

        CRC32 crc1 = BrutIO.calculateCrc(new ByteArrayInputStream(data));
        CRC32 crc2 = BrutIO.calculateCrc(new ByteArrayInputStream(data));
        assertEquals(crc1.getValue(), crc2.getValue());
    }

    @Test
    public void testCalculateCrcEmptyInput() throws IOException {
        byte[] data = new byte[0];
        ByteArrayInputStream in = new ByteArrayInputStream(data);

        CRC32 crc = BrutIO.calculateCrc(in);
        assertEquals(0, crc.getValue());
    }

    @Test
    public void testSanitizeUnknownFileValid() throws IOException, BrutException {
        File testFile = new File(mTmpDir, "valid.txt");
        testFile.createNewFile();

        String result = BrutIO.sanitizeUnknownFile(mTmpDir, "valid.txt");
        assertEquals("valid.txt", result);
    }

    @Test(expected = InvalidUnknownFileException.class)
    public void testSanitizeUnknownFileEmpty() throws IOException, BrutException {
        BrutIO.sanitizeUnknownFile(mTmpDir, "");
    }

    @Test(expected = RootUnknownFileException.class)
    public void testSanitizeUnknownFileAbsolute() throws IOException, BrutException {
        BrutIO.sanitizeUnknownFile(mTmpDir, "/etc/passwd");
    }

    @Test(expected = TraversalUnknownFileException.class)
    public void testSanitizeUnknownFileTraversal() throws IOException, BrutException {
        BrutIO.sanitizeUnknownFile(mTmpDir, "../etc/passwd");
    }

    @Test
    public void testSanitizeUnknownFileSubdirectory() throws IOException, BrutException {
        File subDir = new File(mTmpDir, "subdir");
        subDir.mkdir();
        File testFile = new File(subDir, "file.txt");
        testFile.createNewFile();

        String result = BrutIO.sanitizeUnknownFile(mTmpDir, "subdir" + File.separator + "file.txt");
        assertEquals("subdir" + File.separator + "file.txt", result);
    }

    @Test
    public void testNormalizePathUnix() {
        String result = BrutIO.normalizePath("path/to/file");
        assertEquals("path/to/file", result);
    }

    @Test
    public void testNormalizePathAlreadyNormalized() {
        String result = BrutIO.normalizePath("some/path/file.txt");
        assertEquals("some/path/file.txt", result);
    }

    @Test
    public void testRecursiveModifiedTimeSingleFile() throws IOException {
        File file = new File(mTmpDir, "test.txt");
        file.createNewFile();

        long modified = BrutIO.recursiveModifiedTime(file);
        assertTrue(modified > 0);
        assertEquals(file.lastModified(), modified);
    }

    @Test
    public void testRecursiveModifiedTimeDirectory() throws IOException, InterruptedException {
        File file1 = new File(mTmpDir, "first.txt");
        file1.createNewFile();

        Thread.sleep(100);

        File file2 = new File(mTmpDir, "second.txt");
        file2.createNewFile();

        long modified = BrutIO.recursiveModifiedTime(mTmpDir);
        assertTrue(modified >= file2.lastModified());
    }

    @Test
    public void testRecursiveModifiedTimeArray() throws IOException, InterruptedException {
        File file1 = new File(mTmpDir, "a.txt");
        file1.createNewFile();

        Thread.sleep(100);

        File file2 = new File(mTmpDir, "b.txt");
        file2.createNewFile();

        long modified = BrutIO.recursiveModifiedTime(new File[]{file1, file2});
        assertEquals(file2.lastModified(), modified);
    }
}
