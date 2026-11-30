package io.github.fiftieshousewife.undertest.techniques.verification;

/**
 * Finds a number in a sorted array of whole numbers, as an old shared library's binary search does: it looks at the
 * middle of the part still to search, and keeps only the half that can hold the number.
 */
public interface BinarySearch {

    /** Where {@code key} is in {@code sorted}, an array sorted from smallest to largest, or -1 if it isn't there. */
    int indexOf(int[] sorted, int key);

    /** The index halfway between {@code low} and {@code high}, where the search looks next. */
    int midpoint(int low, int high);
}
