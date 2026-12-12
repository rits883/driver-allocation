package com.loginext.challenge.driverAllocation.kafka.recovery;

import com.loginext.challenge.driverAllocation.utils.PublicationFailureType;
import org.springframework.stereotype.Component;
import org.apache.kafka.common.errors.AuthenticationException;
import org.apache.kafka.common.errors.AuthorizationException;
import org.apache.kafka.common.errors.InvalidTopicException;
import org.apache.kafka.common.errors.RecordTooLargeException;
import org.apache.kafka.common.errors.RetriableException;
import org.apache.kafka.common.errors.SerializationException;
import java.util.concurrent.TimeoutException;

@Component
public class KafkaPublicationFailureClassifier {


    public PublicationFailureType classify(Throwable exception) {

        boolean retriable = false;
        boolean uncertain = false;

        Throwable current = exception;

        while (current != null) {

            if (current instanceof SerializationException
                    || current instanceof RecordTooLargeException
                    || current instanceof InvalidTopicException
                    || current instanceof AuthorizationException
                    || current instanceof AuthenticationException) {

                return PublicationFailureType.NON_RETRIABLE;
            }

            if (current instanceof TimeoutException
                    || current instanceof
                    org.apache.kafka.common.errors.TimeoutException) {

                uncertain = true;
            }

            if (current instanceof RetriableException) {

                retriable = true;
            }

            if (current.getCause() == current) {
                break;
            }

            current = current.getCause();
        }

        if (uncertain) {
            return PublicationFailureType.UNCERTAIN;
        }

        if (retriable) {
            return PublicationFailureType.RETRIABLE;
        }

        return PublicationFailureType.UNKNOWN;
    }
}
