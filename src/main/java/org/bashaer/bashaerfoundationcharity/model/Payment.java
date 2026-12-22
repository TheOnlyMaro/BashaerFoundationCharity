package org.bashaer.bashaerfoundationcharity.model;

public record Payment(String method, double amount, String reference, String status) {}
