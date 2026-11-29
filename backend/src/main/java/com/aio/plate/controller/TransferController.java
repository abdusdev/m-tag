package com.aio.plate.controller;

import com.aio.plate.model.Owner;
import com.aio.plate.model.User;
import com.aio.plate.service.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transfers;

    public TransferController(TransferService transfers) {
        this.transfers = transfers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse request(Owner seller, @Valid @RequestBody NewTransfer body) {
        return TransferResponse.from(transfers.request(seller, body.vehicleId(), body.buyerCnic()));
    }

    @GetMapping
    public List<TransferResponse> list(User user) {
        return transfers.visibleTo(user).stream().map(TransferResponse::from).toList();
    }

    @PostMapping("/{id}/accept")
    public TransferResponse accept(@PathVariable Long id, Owner buyer) {
        return TransferResponse.from(transfers.accept(buyer, id));
    }

    public record NewTransfer(
            @NotNull(message = "Vehicle is required") Long vehicleId,
            @NotBlank(message = "Buyer CNIC is required") String buyerCnic) {}
}
