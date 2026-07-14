package com.acme.backend.api;

import com.acme.backend.svc.OrderService;

/** API layer — depends on the service layer only (never the data layer directly). */
public class OrderController {
    private final OrderService service = new OrderService();

    public String handle(String id) {
        return service.placeOrder(id);
    }
}
