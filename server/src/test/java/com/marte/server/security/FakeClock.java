package com.marte.server.security;

import java.time.*;

/** Relogio controlavel para testes. */
public class FakeClock extends Clock {
    private Instant now;
    public FakeClock(Instant start) { this.now = start; }
    public void advance(Duration d) { now = now.plus(d); }
    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return now; }
}
