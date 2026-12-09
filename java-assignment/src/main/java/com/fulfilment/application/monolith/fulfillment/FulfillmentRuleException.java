package com.fulfilment.application.monolith.fulfillment;

/** Thrown when an association would break one of the fulfillment constraints. */
public class FulfillmentRuleException extends RuntimeException {

  public FulfillmentRuleException(String message) {
    super(message);
  }
}
