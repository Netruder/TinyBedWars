package net.syfr.tinybedwars.plugin.utils;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Pair<K, V> {

    K key;
    V value;

    public void clear() {
        this.key = null;
        this.value = null;
    }

}
