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
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class AaptManagerTest {

    @Test
    public void testGetAaptBinaryNameVersion1() {
        String name = AaptManager.getAaptBinaryName(1);
        assertEquals("aapt", name);
    }

    @Test
    public void testGetAaptBinaryNameVersion2() {
        String name = AaptManager.getAaptBinaryName(2);
        assertEquals("aapt2", name);
    }

    @Test
    public void testGetAppVersionFromStringAapt2Colon() throws BrutException {
        int version = AaptManager.getAppVersionFromString(
                "Android Asset Packaging Tool (aapt) 2:19 (build 123)");
        assertEquals(2, version);
    }

    @Test
    public void testGetAppVersionFromStringAapt2Dot() throws BrutException {
        int version = AaptManager.getAppVersionFromString(
                "Android Asset Packaging Tool (aapt) 2.19");
        assertEquals(2, version);
    }

    @Test
    public void testGetAppVersionFromStringAapt1() throws BrutException {
        int version = AaptManager.getAppVersionFromString(
                "Android Asset Packaging Tool, v0.2-4913185");
        assertEquals(1, version);
    }

    @Test(expected = BrutException.class)
    public void testGetAppVersionFromStringUnknown() throws BrutException {
        AaptManager.getAppVersionFromString("Unknown aapt version string");
    }

    @Test(expected = BrutException.class)
    public void testGetAaptExecutionCommandInvalidPath() throws BrutException {
        AaptManager.getAaptExecutionCommand("/nonexistent/path/aapt", new File("/tmp/aapt"));
    }

    @Test
    public void testGetAaptExecutionCommandEmptyPath() throws BrutException {
        File aaptFile = new File("/tmp/test-aapt");
        String result = AaptManager.getAaptExecutionCommand("", aaptFile);
        assertEquals(aaptFile.getAbsolutePath(), result);
    }

    @Test(expected = BrutException.class)
    public void testGetApptVersionNonFile() throws BrutException {
        AaptManager.getAaptVersion("/nonexistent/path/aapt");
    }
}
