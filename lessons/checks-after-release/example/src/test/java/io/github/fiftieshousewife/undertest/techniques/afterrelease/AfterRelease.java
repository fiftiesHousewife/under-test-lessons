package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/** A check after release: run by afterReleaseCheck against a released service, and never by the build's tests. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag("after-release")
public @interface AfterRelease {
}
