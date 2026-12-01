package io.github.fiftieshousewife.undertest.techniques.fake;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

/*
 * BEFORE: a mock of the queue. The test checks that each call was made, which repeats the code line by line. It doesn't
 * check their order, so it passes though the fraud-check message is sent after the commit and never delivered.
 * Mockito's inOrder could check the order, but every such test would then repeat the queue's rule.
 */
class MockedQueueTest {

    private final MessageQueue queue = mock(MessageQueue.class);

    @Test
    void bigOrderSendsBothMessagesAndCommits() {
        Placements.using(queue).place("A-1", 15_000);

        verify(queue).send("orders", "A-1 15000");
        verify(queue).send("fraud-checks", "A-1 15000");
        verify(queue).commit();
    }
}
