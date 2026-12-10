package relieflink.model;

/**
 * Audit record capturing a system or administrative event timestamp and description.
 */
public record Audit(String time, String action) {}
