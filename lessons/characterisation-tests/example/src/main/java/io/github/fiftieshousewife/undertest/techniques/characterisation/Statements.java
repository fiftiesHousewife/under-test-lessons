package io.github.fiftieshousewife.undertest.techniques.characterisation;

/** The statement printer under test: the legacy one, or today's rewrite (-Pcode=today). */
public final class Statements {

    private Statements() {
    }

    public static Statement underTest() {
        return "today".equals(System.getProperty("code")) ? new RefactoredStatement() : new LegacyStatement();
    }
}
