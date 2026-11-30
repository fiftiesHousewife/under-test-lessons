package io.github.fiftieshousewife.undertest.techniques.verification.today;

import io.github.fiftieshousewife.undertest.techniques.verification.BinarySearch;

/**
 * TODAY: the binary search as it has run for years, written as the JDK's own was until 2006. Its midpoint adds low
 * and high first, and the sum goes past the largest int once the two together pass about 2.1 billion.
 */
public final class TodaysBinarySearch implements BinarySearch {

    /*@ public normal_behavior
      @ requires sorted != null;
      @ requires (\forall int i, j; 0 <= i && i < j && j < sorted.length; sorted[i] <= sorted[j]);
      @ ensures \result == -1 || 0 <= \result && \result < sorted.length && sorted[\result] == key;
      @ ensures \result == -1 ==> (\forall int i; 0 <= i && i < sorted.length; sorted[i] != key);
      @ assignable \strictly_nothing;
      @*/
    @Override
    public int indexOf(final int[] sorted, final int key) {
        int low = 0;
        int high = sorted.length - 1;
        /*@ loop_invariant 0 <= low && low <= high + 1 && high < sorted.length;
          @ loop_invariant (\forall int i; 0 <= i && i < low; sorted[i] < key);
          @ loop_invariant (\forall int i; high < i && i < sorted.length; sorted[i] > key);
          @ decreases high - low + 1;
          @ assignable \strictly_nothing;
          @*/
        while (low <= high) {
            final int mid = midpoint(low, high);
            if (sorted[mid] < key) {
                low = mid + 1;
            } else if (sorted[mid] > key) {
                high = mid - 1;
            } else {
                return mid;
            }
        }
        return -1;
    }

    /*@ public normal_behavior
      @ requires 0 <= low && low <= high;
      @ ensures low <= \result && \result <= high;
      @ assignable \strictly_nothing;
      @*/
    @Override
    public int midpoint(final int low, final int high) {
        return (low + high) / 2;
    }
}
