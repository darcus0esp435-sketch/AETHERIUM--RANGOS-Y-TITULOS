package com.aetherium.rangos;

import java.util.List;

public record RankDefinition(
        String id,
        String displayName,
        String epithet,
        int priority,
        String prefix,
        List<String> lore
) {}
