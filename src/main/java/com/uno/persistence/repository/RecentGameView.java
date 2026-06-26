package com.uno.persistence.repository;

import java.time.Instant;

public record RecentGameView(Long gameId, Instant startedAt, Instant endedAt, String winnerName, int roundCount) {
}
