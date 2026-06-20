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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class OSTest {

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
    public void testCreateTempDirectory() throws BrutException {
        File tmpDir = OS.createTempDirectory();
        assertTrue(tmpDir.exists());
        assertTrue(tmpDir.isDirectory());
        OS.rmdir(tmpDir);
        assertFalse(tmpDir.exists());
    }

    @Test
    public void testRmdirRemovesDirectory() throws BrutException, IOException {
        File subDir = new File(mTmpDir, "subdir");
        subDir.mkdir();
        File file = new File(subDir, "test.txt");
        file.createNewFile();

        assertTrue(subDir.exists());
        assertTrue(file.exists());

        OS.rmdir(subDir);
        assertFalse(subDir.exists());
    }

    @Test
    public void testRmdirNonExistentDirectory() throws BrutException {
        File nonExistent = new File(mTmpDir, "nonexistent");
        OS.rmdir(nonExistent);
    }

    @Test
    public void testRmdirString() throws BrutException, IOException {
        File subDir = new File(mTmpDir, "subdir2");
        subDir.mkdir();
        File file = new File(subDir, "test.txt");
        file.createNewFile();

        OS.rmdir(subDir.getAbsolutePath());
        assertFalse(subDir.exists());
    }

    @Test
    public void testRmfile() throws BrutException, IOException {
        File file = new File(mTmpDir, "testfile.txt");
        file.createNewFile();
        assertTrue(file.exists());

        OS.rmfile(file.getAbsolutePath());
        assertFalse(file.exists());
    }

    @Test
    public void testCpdir() throws BrutException, IOException {
        File srcDir = new File(mTmpDir, "src");
        srcDir.mkdir();
        File srcFile = new File(srcDir, "file.txt");
        FileOutputStream fos = new FileOutputStream(srcFile);
        fos.write("hello".getBytes());
        fos.close();

        File destDir = new File(mTmpDir, "dest");
        OS.cpdir(srcDir, destDir);

        assertTrue(destDir.exists());
        assertTrue(new File(destDir, "file.txt").exists());
    }

    @Test
    public void testCpdirString() throws BrutException, IOException {
        File srcDir = new File(mTmpDir, "src2");
        srcDir.mkdir();
        File srcFile = new File(srcDir, "file.txt");
        srcFile.createNewFile();

        File destDir = new File(mTmpDir, "dest2");
        OS.cpdir(srcDir.getAbsolutePath(), destDir.getAbsolutePath());

        assertTrue(destDir.exists());
        assertTrue(new File(destDir, "file.txt").exists());
    }

    @Test
    public void testCpdirWithSubdirectory() throws BrutException, IOException {
        File srcDir = new File(mTmpDir, "src3");
        srcDir.mkdir();
        File subDir = new File(srcDir, "sub");
        subDir.mkdir();
        File srcFile = new File(subDir, "nested.txt");
        srcFile.createNewFile();

        File destDir = new File(mTmpDir, "dest3");
        OS.cpdir(srcDir, destDir);

        assertTrue(new File(destDir, "sub").exists());
        assertTrue(new File(destDir, "sub/nested.txt").exists());
    }

    @Test
    public void testExecAndReturn() {
        String result = OS.execAndReturn(new String[]{"echo", "hello"});
        assertNotNull(result);
        assertTrue(result.trim().contains("hello"));
    }

    @Test
    public void testExecAndReturnInvalidCommand() {
        String result = OS.execAndReturn(new String[]{"/nonexistent/command"});
        assertNull(result);
    }

    @Test
    public void testExec() throws BrutException {
        OS.exec(new String[]{"echo", "test"});
    }

    @Test(expected = BrutException.class)
    public void testExecNonZeroExit() throws BrutException {
        OS.exec(new String[]{"false"});
    }

    @Test(expected = BrutException.class)
    public void testExecInvalidCommand() throws BrutException {
        OS.exec(new String[]{"/nonexistent/command/abc123"});
    }
}
