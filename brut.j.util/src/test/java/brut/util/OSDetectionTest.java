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

public class OSDetectionTest {

    @Test
    public void testAtLeastOneOSDetected() {
        boolean isWindows = OSDetection.isWindows();
        boolean isMac = OSDetection.isMacOSX();
        boolean isUnix = OSDetection.isUnix();
        assertTrue(isWindows || isMac || isUnix);
    }

    @Test
    public void testReturnOSNotNull() {
        String os = OSDetection.returnOS();
        assertNotNull(os);
        assertFalse(os.isEmpty());
    }

    @Test
    public void testIs64BitReturnsBooleanConsistently() {
        boolean first = OSDetection.is64Bit();
        boolean second = OSDetection.is64Bit();
        assertEquals(first, second);
    }

    @Test
    public void testIsUnixOnLinux() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("nux")) {
            assertTrue(OSDetection.isUnix());
            assertFalse(OSDetection.isWindows());
            assertFalse(OSDetection.isMacOSX());
        }
    }
}
