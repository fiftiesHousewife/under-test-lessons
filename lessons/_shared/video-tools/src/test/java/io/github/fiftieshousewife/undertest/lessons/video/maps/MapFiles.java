package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.List;

/* A small map file for the tests: a caller, two classes, a database and a service, and two views. */
final class MapFiles {

    static final List<String> SHOP_LINES = List.of(
            "# a comment",
            "map The shop & its <orders>",
            "",
            "caller   customer  \"A customer\"",
            "code     handler   \"Handler\"  \"takes requests\"",
            "code     tables    \"Tables\"   \"saves orders\"",
            "store    database  \"Database\"",
            "external stock     \"Stock service\"",
            "file     report    \"Report\"",
            "clock    clock     \"Clock\"",
            "arrow customer -> handler",
            "arrow handler -> tables",
            "arrow tables -> database",
            "arrow handler -> stock",
            "arrow handler -> report",
            "arrow handler -> clock",
            "view The unit test",
            "caption Only the handler.",
            "stand-in test \"Test code\" for customer",
            "stand-in list \"A list\" \"keeps orders\" for tables database",
            "frame \"Unit test\" handler",
            "view The whole service",
            "caption Everything.",
            "stand-in fake \"Fake stock\" for stock",
            "frame \"Black-box test\" handler tables",
            "note tables \"never commits\"");

    private MapFiles() {
    }

    static TestMap shop() {
        return MapReader.read(SHOP_LINES);
    }
}
