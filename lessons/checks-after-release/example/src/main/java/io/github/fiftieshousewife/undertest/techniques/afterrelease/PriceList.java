package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * The shop's products and prices, read from a price list, one product a line: code;name;pence. A price list that
 * can't be found leaves the shop with no products, and a warning in the log.
 */
@Slf4j
public final class PriceList {

    private final Map<String, Product> products;

    private PriceList(final List<Product> products) {
        this.products = products.stream().collect(Collectors.toMap(Product::sku, Function.identity()));
    }

    /** The price list in the file named, on the class path. */
    public static PriceList read(final String file) {
        try (InputStream in = PriceList.class.getResourceAsStream("/" + file)) {
            if (in == null) {
                log.warn("No price list called {}: the shop has none", file.replace('\r', ' ').replace('\n', ' '));
                return new PriceList(List.of());
            }
            return new PriceList(new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(line -> !line.isBlank()).map(PriceList::product).toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Product product(final String line) {
        final String[] fields = line.split(";", -1);
        return new Product(fields[0], fields[1], Long.parseLong(fields[2].strip()));
    }

    public Optional<Product> find(final String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    /** Every product, by code. */
    public List<Product> all() {
        return products.values().stream().sorted(Comparator.comparing(Product::sku)).toList();
    }
}
