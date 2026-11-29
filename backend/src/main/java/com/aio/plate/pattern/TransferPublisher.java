package com.aio.plate.pattern;

import com.aio.plate.model.TransferRequest;
import java.util.List;
import org.springframework.stereotype.Component;

// Observer pattern: the subject. Services publish a change without knowing who listens.
@Component
public class TransferPublisher {

    private final List<TransferListener> listeners;

    public TransferPublisher(List<TransferListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    public void publish(TransferRequest request) {
        listeners.forEach(listener -> listener.statusChanged(request));
    }
}
