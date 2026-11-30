// The plugins of more than one project are loaded once, here, so every project shares their classes. Without this, a
// lesson that adds a plugin of its own (the load tests lesson's Gatling) loads the shared conventions again, apart from
// the other projects, and their shared services can't be passed between the two copies.
plugins {
    alias(libs.plugins.java.conventions) apply false
    alias(libs.plugins.gatling) apply false
}
