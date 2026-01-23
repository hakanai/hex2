package garden.ephemeral.hex.testing.annotation

import java.lang.annotation.Inherited

// @Inherited is Java-only, but maybe it will work...
actual typealias Testable = org.junit.platform.commons.annotation.Testable
