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
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

public class ExtFileTest {

    private File mTmpDir;
    private File mTmpZip;

    @Before
    public void setUp() throws IOException {
        mTmpDir = createTempDir();
        new File(mTmpDir, "test.txt").createNewFile();

        mTmpZip = createTestZip();
    }

    @After
    public void tearDown() {
        deleteRecursive(mTmpDir);
        if (mTmpZip != null) {
            mTmpZip.delete();
        }
    }

    @Test
    public void testConstructorWithFile() {
        ExtFile extFile = new ExtFile(mTmpDir);
        assertEquals(mTmpDir.getPath(), extFile.getPath());
    }

    @Test
    public void testConstructorWithString() {
        ExtFile extFile = new ExtFile(mTmpDir.getAbsolutePath());
        assertEquals(mTmpDir.getAbsolutePath(), extFile.getPath());
    }

    @Test
    public void testConstructorWithParentAndChild() {
        ExtFile extFile = new ExtFile(mTmpDir, "child");
        assertTrue(extFile.getPath().endsWith("child"));
    }

    @Test
    public void testConstructorWithStringParentAndChild() {
        ExtFile extFile = new ExtFile(mTmpDir.getAbsolutePath(), "child");
        assertTrue(extFile.getPath().endsWith("child"));
    }

    @Test
    public void testGetDirectoryForDirectory() throws DirectoryException, IOException {
        ExtFile extFile = new ExtFile(mTmpDir);
        Directory dir = extFile.getDirectory();
        assertNotNull(dir);
        assertTrue(dir instanceof FileDirectory);
        assertTrue(dir.containsFile("test.txt"));
        extFile.close();
    }

    @Test
    public void testGetDirectoryForZipFile() throws DirectoryException, IOException {
        ExtFile extFile = new ExtFile(mTmpZip);
        Directory dir = extFile.getDirectory();
        assertNotNull(dir);
        assertTrue(dir instanceof ZipRODirectory);
        assertTrue(dir.containsFile("entry.txt"));
        extFile.close();
    }

    @Test
    public void testGetDirectoryCached() throws DirectoryException, IOException {
        ExtFile extFile = new ExtFile(mTmpDir);
        Directory dir1 = extFile.getDirectory();
        Directory dir2 = extFile.getDirectory();
        assertSame(dir1, dir2);
        extFile.close();
    }

    @Test
    public void testCloseWithoutGetDirectory() throws IOException {
        ExtFile extFile = new ExtFile(mTmpDir);
        extFile.close();
    }

    private File createTempDir() throws IOException {
        File tmp = File.createTempFile("test", null);
        tmp.delete();
        tmp.mkdir();
        return tmp;
    }

    private File createTestZip() throws IOException {
        File zipFile = File.createTempFile("test", ".zip");
        ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile));
        ZipEntry entry = new ZipEntry("entry.txt");
        zos.putNextEntry(entry);
        zos.write("zip content".getBytes());
        zos.closeEntry();
        zos.close();
        return zipFile;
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
