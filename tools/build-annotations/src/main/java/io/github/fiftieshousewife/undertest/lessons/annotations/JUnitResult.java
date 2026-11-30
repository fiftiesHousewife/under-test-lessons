package io.github.fiftieshousewife.undertest.lessons.annotations;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/* One JUnit XML result file's failed tests: each <failure> and <error> in each <testcase>. */
final class JUnitResult {

    private static final int MESSAGE_LIMIT = 1000;

    private JUnitResult() {
    }

    /* Each failed test in the file, as "class > test: message", a missing class or name written as None. */
    static List<String> failures(final Path result) throws IOException {
        final Element root = parse(result);
        return elements(root.getOwnerDocument().getElementsByTagName("testcase")).stream()
                .flatMap(test -> Stream.concat(elements(test.getElementsByTagName("failure")).stream(),
                        elements(test.getElementsByTagName("error")).stream())
                        .map(failure -> attribute(test, "classname") + " > " + attribute(test, "name") + ": "
                                + message(failure)))
                .toList();
    }

    private static Element parse(final Path result) throws IOException {
        try {
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return factory.newDocumentBuilder().parse(result.toFile()).getDocumentElement();
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Can't read the test result " + result, e);
        }
    }

    private static List<Element> elements(final NodeList nodes) {
        return IntStream.range(0, nodes.getLength()).mapToObj(at -> (Element) nodes.item(at)).toList();
    }

    private static String attribute(final Element element, final String name) {
        return element.hasAttribute(name) ? element.getAttribute(name) : "None";
    }

    /* The failure's message, or else the first line of its text, at most a thousand characters. */
    private static String message(final Element failure) {
        final String message = failure.getAttribute("message");
        if (!message.isEmpty()) {
            return Text.first(message, MESSAGE_LIMIT);
        }
        final String text = Text.strip(leadingText(failure));
        final int lineEnd = text.indexOf('\n');
        return Text.first(lineEnd < 0 ? text : text.substring(0, lineEnd), MESSAGE_LIMIT);
    }

    /* The element's text before its first child element, comments left out. */
    private static String leadingText(final Element element) {
        final StringBuilder text = new StringBuilder();
        for (Node child = element.getFirstChild(); child != null && child.getNodeType() != Node.ELEMENT_NODE;
                child = child.getNextSibling()) {
            if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(child.getNodeValue());
            }
        }
        return text.toString();
    }
}
