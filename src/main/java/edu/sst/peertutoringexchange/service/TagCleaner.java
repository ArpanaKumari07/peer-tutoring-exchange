package edu.sst.peertutoringexchange.service;

import java.util.ArrayList;
import java.util.List;

// Small helper used by both services
class TagCleaner {

    // removes extra spaces and repeated tags ("Java" and "java" are the same tag)
    static List<String> clean(List<String> tags) {
        List<String> result = new ArrayList<>();
        for (String tag : tags) {
            String trimmed = tag.trim();
            boolean alreadyAdded = false;
            for (String added : result) {
                if (added.equalsIgnoreCase(trimmed)) {
                    alreadyAdded = true;
                }
            }
            if (!alreadyAdded) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
