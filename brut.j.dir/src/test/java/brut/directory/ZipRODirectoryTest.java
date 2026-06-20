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
package brut.directory;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class ZipRODirectoryTest {

    private File mZipFile;
    private ZipRODirectory mDir;

    @Before
    public void setUp() throws Exception {
        mZipFile = createTestZip();
        mDir = new ZipRODirectory(mZipFile);
    }

    @After
    public void tearDown() throws IOException {
        if (mDir != null) {
            mDir.close();
        }
        if (mZipFile != null) {
            mZipFile.delete();
        }
    }

    @Test
    public void testGetFiles() {
        Set<String> files = mDir.getFiles();
        assertTrue(files.contains("file1.txt"));
        assertTrue(files.contains("file2.txt"));
    }

    @Test
    public void testGetFilesRecursive() {
        Set<String> files = mDir.getFiles(true);
        assertTrue(files.contains("file1.txt"));
        assertTrue(files.contains("file2.txt"));
        assertTrue(files.contains("subdir/nested.txt"));
    }

    @Test
    public void testGetDirs() {
        Map<String, Directory> dirs = mDir.getDirs();
        assertTrue(dirs.containsKey("subdir"));
    }

    @Test
    public void testContainsFile() {
        assertTrue(mDir.containsFile("file1.txt"));
        assertFalse(mDir.containsFile("nonexistent.txt"));
    }

    @Test
    public void testContainsDir() {
        assertTrue(mDir.containsDir("subdir"));
        assertFalse(mDir.containsDir("nonexistent"));
    }

    @Test
    public void testGetFileInput() throws DirectoryException, IOException {
        InputStream in = mDir.getFileInput("file1.txt");
        assertNotNull(in);
        byte[] data = new byte[100];
        int read = in.read(data);
        in.close();
        String content = new String(data, 0, read);
        assertEquals("hello from file1", content);
    }

    @Test
    public void testGetSize() throws DirectoryException {
        long size = mDir.getSize("file1.txt");
        assertEquals("hello from file1".length(), size);
    }

    @Test
    public void testGetCompressedSize() throws DirectoryException {
        long compressedSize = mDir.getCompressedSize("file1.txt");
        assertTrue(compressedSize > 0);
    }

    @Test
    public void testGetCompressionLevel() throws DirectoryException {
        int method = mDir.getCompressionLevel("file1.txt");
        assertEquals(ZipEntry.DEFLATED, method);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testCreateDirUnsupported() throws DirectoryException {
        mDir.createDir("newdir");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveFileUnsupported() {
        mDir.removeFile("file1.txt");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetFileOutputUnsupported() throws DirectoryException {
        mDir.getFileOutput("file1.txt");
    }

    @Test
    public void testConstructorWithZipFile() throws IOException {
        ZipFile zipFile = new ZipFile(mZipFile);
        ZipRODirectory dir = new ZipRODirectory(zipFile);
        Set<String> files = dir.getFiles();
        assertTrue(files.contains("file1.txt"));
        dir.close();
    }

    @Test
    public void testConstructorWithString() throws DirectoryException, IOException {
        ZipRODirectory dir = new ZipRODirectory(mZipFile.getAbsolutePath());
        Set<String> files = dir.getFiles();
        assertTrue(files.contains("file1.txt"));
        dir.close();
    }

    @Test(expected = DirectoryException.class)
    public void testConstructorWithInvalidFile() throws DirectoryException {
        new ZipRODirectory(new File("/nonexistent/file.zip"));
    }

    @Test
    public void testGetSubdirFiles() throws PathNotExist {
        Directory subDir = mDir.getDir("subdir");
        Set<String> files = subDir.getFiles();
        assertTrue(files.contains("nested.txt"));
    }

    @Test(expected = PathNotExist.class)
    public void testGetSizeNonExistent() throws DirectoryException {
        mDir.getSize("nonexistent.txt");
    }

    private File createTestZip() throws IOException {
        File zipFile = File.createTempFile("test", ".zip");
        ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile));

        addZipEntry(zos, "file1.txt", "hello from file1");
        addZipEntry(zos, "file2.txt", "hello from file2");
        addZipEntry(zos, "subdir/nested.txt", "nested content");

        zos.close();
        return zipFile;
    }

    private void addZipEntry(ZipOutputStream zos, String name, String content) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        zos.putNextEntry(entry);
        zos.write(content.getBytes());
        zos.closeEntry();
    }
}
