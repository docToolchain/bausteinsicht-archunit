package com.acme.backend.svc;

import com.acme.backend.db.OrderRepository;

/** Service layer — depends on the data layer only. */
public class OrderService {
    private final OrderRepository repository = new OrderRepository();

    public String placeOrder(String id) {
        return repository.find(id);
    }
}
