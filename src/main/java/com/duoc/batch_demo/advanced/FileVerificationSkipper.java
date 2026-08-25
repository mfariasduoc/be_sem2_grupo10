package com.duoc.batch_demo.advanced;

import com.duoc.batch_demo.business.InvalidDataException;
import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.item.file.transform.FlatFileFormatException;
import org.springframework.stereotype.Component;

@Component
public class FileVerificationSkipper implements SkipPolicy {

    private static final int SKIP_LIMIT = 10;

    @Override
    public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
        if (skipCount >= SKIP_LIMIT) {
            return false;
        }

        if (t instanceof InvalidDataException || t instanceof FlatFileFormatException || t instanceof NumberFormatException) {
            return true;
        }

        return false;
    }
}