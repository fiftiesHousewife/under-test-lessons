package io.github.fiftieshousewife.undertest.techniques.jakartaee;

import jakarta.enterprise.context.ApplicationScoped;

/** VAT at 20%, the rate most goods and services pay. */
@ApplicationScoped
@Standard
public class StandardRate implements TaxRate {

    @Override
    public int percent() {
        return 20;
    }
}
