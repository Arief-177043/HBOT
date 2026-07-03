package com.intellibed.util;

import com.intellibed.dto.BedDto;
import com.intellibed.entity.Bed;
import com.intellibed.mapper.BedMapper;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * LinkedHashMap-based LRU cache for recently viewed beds.
 */
@Component
public class BedLruCache {

    private static final int MAX_SIZE = 50;
    private final LinkedHashMap<UUID, BedDto> cache = new LinkedHashMap<>(MAX_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, BedDto> eldest) {
            return size() > MAX_SIZE;
        }
    };
    private final BedMapper bedMapper;

    public BedLruCache(BedMapper bedMapper) {
        this.bedMapper = bedMapper;
    }

    public synchronized BedDto get(UUID bedId) {
        return cache.get(bedId);
    }

    public synchronized void put(Bed bed) {
        cache.put(bed.getId(), bedMapper.toDto(bed));
    }

    public synchronized Map<UUID, BedDto> getRecentBeds() {
        return new LinkedHashMap<>(cache);
    }
}
