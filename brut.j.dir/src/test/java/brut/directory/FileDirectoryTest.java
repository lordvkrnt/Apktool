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

import static org.junit.Assert.*;

public class FileDirectoryTest {

    private File mTmpDir;
    private FileDirectory mDir;

    @Before
    public void setUp() throws Exception {
        mTmpDir = createTempDir();
        new File(mTmpDir, "file1.txt").createNewFile();
        new File(mTmpDir, "file2.txt").createNewFile();
        File subDir = new File(mTmpDir, "subdir");
        subDir.mkdir();
        new File(subDir, "nested.txt").createNewFile();

        mDir = new FileDirectory(mTmpDir);
    }

    @After
    public void tearDown() {
        deleteRecursive(mTmpDir);
    }

    @Test
    public void testGetFiles() {
        Set<String> files = mDir.getFiles();
        assertTrue(files.contains("file1.txt"));
        assertTrue(files.contains("file2.txt"));
        assertFalse(files.contains("subdir"));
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
        assertEquals(1, dirs.size());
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
    public void testGetSize() throws DirectoryException {
        File file = new File(mTmpDir, "sized.txt");
        try {
            FileOutputStream fos = new FileOutputStream(file);
            fos.write("hello world".getBytes());
            fos.close();
        } catch (IOException e) {
            fail("Could not create test file");
        }

        FileDirectory dir = new FileDirectory(mTmpDir);
        long size = dir.getSize("sized.txt");
        assertEquals(11, size);
    }

    @Test
    public void testGetCompressedSizeEqualsSize() throws DirectoryException {
        File file = new File(mTmpDir, "compress.txt");
        try {
            FileOutputStream fos = new FileOutputStream(file);
            fos.write("data".getBytes());
            fos.close();
        } catch (IOException e) {
            fail("Could not create test file");
        }

        FileDirectory dir = new FileDirectory(mTmpDir);
        assertEquals(dir.getSize("compress.txt"), dir.getCompressedSize("compress.txt"));
    }

    @Test(expected = DirectoryException.class)
    public void testGetSizeNonFile() throws DirectoryException {
        mDir.getSize("subdir");
    }

    @Test
    public void testGetFileInput() throws DirectoryException, IOException {
        File file = new File(mTmpDir, "readable.txt");
        FileOutputStream fos = new FileOutputStream(file);
        fos.write("content".getBytes());
        fos.close();

        FileDirectory dir = new FileDirectory(mTmpDir);
        InputStream in = dir.getFileInput("readable.txt");
        byte[] data = new byte[7];
        in.read(data);
        in.close();
        assertEquals("content", new String(data));
    }

    @Test
    public void testGetFileOutput() throws DirectoryException, IOException {
        OutputStream out = mDir.getFileOutput("newfile.txt");
        out.write("written".getBytes());
        out.close();

        File written = new File(mTmpDir, "newfile.txt");
        assertTrue(written.exists());
    }

    @Test(expected = DirectoryException.class)
    public void testConstructorNonDirectory() throws DirectoryException {
        File file = new File(mTmpDir, "file1.txt");
        new FileDirectory(file);
    }

    @Test
    public void testConstructorWithString() throws DirectoryException, UnsupportedEncodingException {
        FileDirectory dir = new FileDirectory(mTmpDir.getAbsolutePath());
        assertNotNull(dir.getFiles());
    }

    @Test
    public void testRemoveFile() {
        assertTrue(mDir.containsFile("file1.txt"));
        assertTrue(mDir.removeFile("file1.txt"));
        assertFalse(new File(mTmpDir, "file1.txt").exists());
    }

    @Test
    public void testContainsFileInSubdir() {
        assertTrue(mDir.containsFile("subdir/nested.txt"));
    }

    @Test
    public void testGetDir() throws PathNotExist {
        Directory subDir = mDir.getDir("subdir");
        assertNotNull(subDir);
        assertTrue(subDir.containsFile("nested.txt"));
    }

    @Test(expected = PathNotExist.class)
    public void testGetDirNonExistent() throws PathNotExist {
        mDir.getDir("nonexistent");
    }

    @Test
    public void testCreateDir() throws DirectoryException {
        Directory newDir = mDir.createDir("newdir");
        assertNotNull(newDir);
        assertTrue(new File(mTmpDir, "newdir").exists());
    }

    @Test(expected = PathAlreadyExists.class)
    public void testCreateDirAlreadyExists() throws DirectoryException {
        mDir.createDir("subdir");
    }

    private File createTempDir() throws IOException {
        File tmp = File.createTempFile("test", null);
        tmp.delete();
        tmp.mkdir();
        return tmp;
    }

    private void deleteRecursive(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        file.delete();
    }
}
