package com.acme.backend.db;

/** Data layer — depends on nothing. */
public class OrderRepository {
    public String find(String id) {
        return "order-" + id;
    }
}
