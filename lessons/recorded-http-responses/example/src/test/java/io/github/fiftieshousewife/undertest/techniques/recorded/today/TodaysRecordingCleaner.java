package io.github.fiftieshousewife.undertest.techniques.recorded.today;

import io.github.fiftieshousewife.undertest.techniques.recorded.cleaning.RecordingCleaner;

/** TODAY: saves each recording exactly as recorded, personal data and passwords included. */
public final class TodaysRecordingCleaner implements RecordingCleaner {

    @Override
    public String mask(final String recording) {
        return recording;
    }
}
