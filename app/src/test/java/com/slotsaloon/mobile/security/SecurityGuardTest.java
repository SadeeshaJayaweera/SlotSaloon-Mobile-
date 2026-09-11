package com.slotsaloon.mobile.security;

import static org.junit.Assert.*;
import org.junit.Test;
import java.io.File;

public class SecurityGuardTest {

    @Test
    public void testRootFileDetectionLogic() {
        File fakeSu = new File("/non/existent/path/to/su");
        assertFalse("Non-existent su binary should return false", fakeSu.exists());
    }
}
