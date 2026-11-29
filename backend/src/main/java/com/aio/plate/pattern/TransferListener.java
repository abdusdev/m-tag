package com.aio.plate.pattern;

import com.aio.plate.model.TransferRequest;

// Observer pattern: anything that wants to hear about transfer status changes.
public interface TransferListener {

    void statusChanged(TransferRequest request);
}
