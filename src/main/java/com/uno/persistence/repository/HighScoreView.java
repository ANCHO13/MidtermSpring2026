package com.uno.persistence.repository;

import java.time.Instant;

public record HighScoreView(String playerName, int points, Instant roundEndedAt) {
}
